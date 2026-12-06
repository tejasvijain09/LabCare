package com.example.labcare.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.labcare.data.local.entity.BookingEntity
import com.example.labcare.data.local.entity.DiagnosticTestEntity
import com.example.labcare.data.local.entity.ReportEntity
import com.example.labcare.data.local.entity.UserEntity
import com.example.labcare.data.repository.AuthRepository
import com.example.labcare.data.repository.BookingRepository
import com.example.labcare.data.repository.DiagnosticTestRepository
import com.example.labcare.data.repository.ReportRepository
import com.example.labcare.model.BookingStatus
import com.example.labcare.model.CollectionMethod
import com.example.labcare.model.TestParameterValue
import com.example.labcare.utils.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookingDetailUiState(
    val booking: BookingEntity? = null,
    val existingReport: ReportEntity? = null,
    val isActionLoading: Boolean = false,
    val actionSuccessMessage: String? = null,
    val errorMessage: String? = null
)

class StaffViewModel(
    private val authRepository: AuthRepository,
    private val bookingRepository: BookingRepository,
    private val reportRepository: ReportRepository,
    private val testRepository: DiagnosticTestRepository
) : ViewModel() {

    val currentUser = authRepository.currentUser

    // All available diagnostic tests
    val allTests: StateFlow<List<DiagnosticTestEntity>> = testRepository.getAllTests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All registered patients
    val allPatients: StateFlow<List<UserEntity>> = authRepository.getAllPatients()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Counts for Dashboard
    val totalBookingsCount = bookingRepository.countTotal()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val pendingCount = bookingRepository.countByStatus(BookingStatus.PENDING)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val acceptedCount = bookingRepository.countByStatus(BookingStatus.ACCEPTED)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val inProgressCount = bookingRepository.countByStatus(BookingStatus.IN_PROGRESS)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val completedCount = bookingRepository.countByStatus(BookingStatus.COMPLETED)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Manage Bookings Filter & Search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _statusFilter = MutableStateFlow<BookingStatus?>(null)
    val statusFilter: StateFlow<BookingStatus?> = _statusFilter.asStateFlow()

    private val _allBookings = bookingRepository.getAllBookings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredBookings: StateFlow<List<BookingEntity>> = combine(
        _allBookings,
        _searchQuery,
        _statusFilter
    ) { bookings, query, filter ->
        bookings.filter { item ->
            val barcode = "BC-LC-${item.id.toString().padStart(5, '0')}"
            val matchesSearch = query.isBlank() ||
                    item.patientName.contains(query, ignoreCase = true) ||
                    item.id.toString().contains(query) ||
                    item.testName.contains(query, ignoreCase = true) ||
                    item.patientPhone.contains(query) ||
                    barcode.contains(query, ignoreCase = true)
            val matchesFilter = filter == null || item.status == filter
            matchesSearch && matchesFilter
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Detail Screen State
    private val _detailState = MutableStateFlow(BookingDetailUiState())
    val detailState: StateFlow<BookingDetailUiState> = _detailState.asStateFlow()

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onStatusFilterChanged(status: BookingStatus?) {
        _statusFilter.value = status
    }

    fun loadBookingDetails(bookingId: Long) {
        viewModelScope.launch {
            _detailState.update { it.copy(isActionLoading = true, actionSuccessMessage = null, errorMessage = null) }
            val booking = bookingRepository.getBookingById(bookingId)
            val report = if (booking != null) reportRepository.getReportByBookingId(bookingId) else null
            _detailState.update {
                it.copy(
                    booking = booking,
                    existingReport = report,
                    isActionLoading = false
                )
            }
        }
    }

    fun updateStatus(bookingId: Long, newStatus: BookingStatus) {
        viewModelScope.launch {
            _detailState.update { it.copy(isActionLoading = true) }
            bookingRepository.updateBookingStatus(bookingId, newStatus)
            loadBookingDetails(bookingId)
            _detailState.update {
                it.copy(
                    isActionLoading = false,
                    actionSuccessMessage = "Booking status successfully updated to ${newStatus.displayName}."
                )
            }
        }
    }

    fun completeBookingWithReport(
        context: Context,
        bookingId: Long,
        summaryNotes: String,
        findings: String,
        parameters: List<TestParameterValue>? = null,
        customPdfPath: String? = null
    ) {
        val currentBooking = _detailState.value.booking ?: return
        val staffUser = currentUser.value

        viewModelScope.launch {
            _detailState.update { it.copy(isActionLoading = true, errorMessage = null) }
            try {
                // 1. Generate and attach the diagnostic report PDF on letterhead
                val generatedReport = reportRepository.createAndAttachReport(
                    context = context,
                    bookingId = bookingId,
                    patientId = currentBooking.patientId,
                    patientName = currentBooking.patientName,
                    testName = currentBooking.testName,
                    summaryNotes = summaryNotes.ifBlank { "All standard clinical diagnostic indices verified." },
                    findings = findings.ifBlank { "Diagnostic results verified by laboratory staff." },
                    technicianName = staffUser?.fullName ?: "Chief Lab Technician",
                    parameters = parameters,
                    customPdfPath = customPdfPath
                )

                // 2. Mark booking as COMPLETED
                bookingRepository.updateBookingStatus(bookingId, BookingStatus.COMPLETED)

                // 3. Reload state
                loadBookingDetails(bookingId)
                _detailState.update {
                    it.copy(
                        isActionLoading = false,
                        existingReport = generatedReport,
                        actionSuccessMessage = "Report published to patient Health Vault! Order marked as Completed."
                    )
                }
            } catch (e: Exception) {
                _detailState.update {
                    it.copy(
                        isActionLoading = false,
                        errorMessage = "Failed to create report: ${e.message}"
                    )
                }
            }
        }
    }

    /**
     * Admin Feature: Add a new diagnostic test to the catalogue.
     */
    fun addNewTest(
        name: String,
        category: String,
        description: String,
        price: Double,
        sampleType: String = "Blood",
        turnaroundHours: Int = 24,
        fastingRequired: Boolean = false,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val code = name.take(3).uppercase() + "-" + (100..999).random()
            val newTest = DiagnosticTestEntity(
                name = name.trim(),
                code = code,
                category = category.trim().ifBlank { "Routine Diagnostics" },
                description = description.trim().ifBlank { "Comprehensive diagnostic profile." },
                demoPrice = price,
                turnaroundTimeHours = turnaroundHours,
                fastingRequired = fastingRequired,
                sampleType = sampleType
            )
            testRepository.addTest(newTest)
            onSuccess()
        }
    }

    /**
     * Direct Walk-in / Instant Patient Intake: creates booking and immediately opens it.
     */
    fun createWalkInBooking(
        patientId: Long,
        patientName: String,
        patientPhone: String,
        testId: Long,
        testName: String,
        price: Double,
        onCreated: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val today = DateUtils.getCurrentDateIso()
            val newBooking = BookingEntity(
                patientId = patientId,
                patientName = patientName,
                patientPhone = patientPhone,
                testId = testId,
                testName = testName,
                demoPrice = price,
                bookingDate = today,
                bookingTime = "Walk-in Intake",
                collectionMethod = CollectionMethod.LAB_VISIT,
                status = BookingStatus.IN_PROGRESS,
                notes = "Direct walk-in sample intake at lab reception."
            )
            val newId = bookingRepository.createBooking(newBooking)
            onCreated(newId)
        }
    }

    /**
     * Resolves a specimen barcode (e.g., BC-LC-00004, LC-4, 4) to its booking ID.
     */
    fun resolveBarcodeToBookingId(barcode: String): Long? {
        val clean = barcode.trim()
        val bookings = _allBookings.value

        // Try exact match on generated barcode
        val matchByBarcode = bookings.find {
            val b = "BC-LC-${it.id.toString().padStart(5, '0')}"
            b.equals(clean, ignoreCase = true)
        }
        if (matchByBarcode != null) return matchByBarcode.id

        // Try match by ID number
        val digits = clean.filter { it.isDigit() }.toLongOrNull()
        if (digits != null) {
            val matchById = bookings.find { it.id == digits }
            if (matchById != null) return matchById.id
        }

        return null
    }

    fun clearActionMessage() {
        _detailState.update { it.copy(actionSuccessMessage = null, errorMessage = null) }
    }
}

class StaffViewModelFactory(
    private val authRepository: AuthRepository,
    private val bookingRepository: BookingRepository,
    private val reportRepository: ReportRepository,
    private val testRepository: DiagnosticTestRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StaffViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StaffViewModel(authRepository, bookingRepository, reportRepository, testRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
