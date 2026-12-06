package com.example.labcare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.labcare.data.local.entity.BookingEntity
import com.example.labcare.data.local.entity.DiagnosticTestEntity
import com.example.labcare.data.local.entity.ReportEntity
import com.example.labcare.data.repository.AuthRepository
import com.example.labcare.data.repository.BookingRepository
import com.example.labcare.data.repository.DiagnosticTestRepository
import com.example.labcare.data.repository.ReportRepository
import com.example.labcare.model.BookingStatus
import com.example.labcare.model.CollectionMethod
import com.example.labcare.utils.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookingDraftState(
    val selectedTest: DiagnosticTestEntity? = null,
    val preferredDate: String = "",
    val preferredTime: String = "09:30 AM",
    val collectionMethod: CollectionMethod = CollectionMethod.LAB_VISIT,
    val address: String = "",
    val notes: String = "",
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val confirmedBookingId: Long? = null
)

class PatientViewModel(
    private val authRepository: AuthRepository,
    private val testRepository: DiagnosticTestRepository,
    private val bookingRepository: BookingRepository,
    private val reportRepository: ReportRepository
) : ViewModel() {

    val currentUser = authRepository.currentUser

    // Test Catalogue State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val allTests: StateFlow<List<DiagnosticTestEntity>> = testRepository.getAllTests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredTests: StateFlow<List<DiagnosticTestEntity>> = combine(
        allTests,
        _searchQuery,
        _selectedCategory
    ) { tests, query, category ->
        tests.filter { test ->
            val matchesQuery = query.isBlank() ||
                    test.name.contains(query, ignoreCase = true) ||
                    test.description.contains(query, ignoreCase = true) ||
                    test.category.contains(query, ignoreCase = true)
            val matchesCategory = category == "All" || test.category.equals(category, ignoreCase = true)
            matchesQuery && matchesCategory
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Bookings for Current Patient
    val patientBookings: StateFlow<List<BookingEntity>> = currentUser.flatMapLatest { user ->
        if (user != null) {
            bookingRepository.getBookingsForPatient(user.id)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Reports for Current Patient
    val patientReports: StateFlow<List<ReportEntity>> = currentUser.flatMapLatest { user ->
        if (user != null) {
            reportRepository.getReportsForPatient(user.id)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Booking Creation Draft State
    private val _bookingDraft = MutableStateFlow(
        BookingDraftState(preferredDate = DateUtils.getCurrentDateIso())
    )
    val bookingDraft: StateFlow<BookingDraftState> = _bookingDraft.asStateFlow()

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    fun initBookingForTest(testId: Long) {
        viewModelScope.launch {
            val test = testRepository.getTestById(testId)
            _bookingDraft.update {
                BookingDraftState(
                    selectedTest = test,
                    preferredDate = DateUtils.getCurrentDateIso(),
                    preferredTime = "09:30 AM",
                    collectionMethod = CollectionMethod.LAB_VISIT
                )
            }
        }
    }

    fun updateDraftDate(date: String) {
        _bookingDraft.update { it.copy(preferredDate = date, error = null) }
    }

    fun updateDraftTime(time: String) {
        _bookingDraft.update { it.copy(preferredTime = time, error = null) }
    }

    fun updateDraftCollectionMethod(method: CollectionMethod) {
        _bookingDraft.update { it.copy(collectionMethod = method, error = null) }
    }

    fun updateDraftAddress(address: String) {
        _bookingDraft.update { it.copy(address = address, error = null) }
    }

    fun updateDraftNotes(notes: String) {
        _bookingDraft.update { it.copy(notes = notes) }
    }

    fun submitBooking(onSuccess: (Long) -> Unit) {
        val user = currentUser.value
        val draft = _bookingDraft.value
        val test = draft.selectedTest

        if (user == null) {
            _bookingDraft.update { it.copy(error = "User session expired. Please log in again.") }
            return
        }

        if (test == null) {
            _bookingDraft.update { it.copy(error = "No diagnostic test selected.") }
            return
        }

        if (draft.preferredDate.isBlank()) {
            _bookingDraft.update { it.copy(error = "Please specify a preferred date.") }
            return
        }

        if (draft.collectionMethod == CollectionMethod.HOME_COLLECTION && draft.address.isBlank()) {
            _bookingDraft.update { it.copy(error = "Please provide your complete address for sample collection.") }
            return
        }

        viewModelScope.launch {
            _bookingDraft.update { it.copy(isSubmitting = true, error = null) }
            val newBooking = BookingEntity(
                patientId = user.id,
                patientName = user.fullName,
                patientPhone = user.phone,
                testId = test.id,
                testName = test.name,
                demoPrice = test.demoPrice,
                bookingDate = draft.preferredDate,
                bookingTime = draft.preferredTime,
                collectionMethod = draft.collectionMethod,
                status = BookingStatus.PENDING,
                address = draft.address,
                notes = draft.notes
            )
            val bookingId = bookingRepository.createBooking(newBooking)
            _bookingDraft.update { it.copy(isSubmitting = false, confirmedBookingId = bookingId) }
            onSuccess(bookingId)
        }
    }

    fun clearBookingConfirmation() {
        _bookingDraft.update { BookingDraftState(preferredDate = DateUtils.getCurrentDateIso()) }
    }
}

class PatientViewModelFactory(
    private val authRepository: AuthRepository,
    private val testRepository: DiagnosticTestRepository,
    private val bookingRepository: BookingRepository,
    private val reportRepository: ReportRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PatientViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PatientViewModel(authRepository, testRepository, bookingRepository, reportRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
