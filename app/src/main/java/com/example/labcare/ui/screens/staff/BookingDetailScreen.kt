package com.example.labcare.ui.screens.staff

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.labcare.model.BookingStatus
import com.example.labcare.model.ParameterStatus
import com.example.labcare.model.TestParameterTemplates
import com.example.labcare.model.TestParameterValue
import com.example.labcare.ui.components.DetailItemRow
import com.example.labcare.ui.components.LabCareTopBar
import com.example.labcare.ui.components.StatusBadge
import com.example.labcare.ui.theme.TealContainer
import com.example.labcare.ui.theme.TealPrimary
import com.example.labcare.ui.theme.TextMuted
import com.example.labcare.ui.theme.TextPrimary
import com.example.labcare.ui.theme.TextSecondary
import com.example.labcare.ui.viewmodel.StaffViewModel
import com.example.labcare.utils.DateUtils
import com.example.labcare.utils.PdfGenerator
import java.io.File
import java.io.FileOutputStream

@Composable
fun BookingDetailScreen(
    bookingId: Long,
    staffViewModel: StaffViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    val detailState by staffViewModel.detailState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var summaryNotesInput by remember {
        mutableStateOf("All observed clinical parameters within normal reference intervals.")
    }
    var findingsInput by remember {
        mutableStateOf("Automated sample analysis completed with verified internal calibration.")
    }

    var showTubeLabelDialog by remember { mutableStateOf(false) }

    // Dynamic Parameter Values
    var parameterList by remember { mutableStateOf<List<TestParameterValue>>(emptyList()) }

    LaunchedEffect(bookingId) {
        staffViewModel.loadBookingDetails(bookingId)
    }

    val booking = detailState.booking
    LaunchedEffect(booking?.testName) {
        if (booking != null && parameterList.isEmpty()) {
            parameterList = TestParameterTemplates.getTemplatesForTest(booking.testName)
        }
    }

    // External PDF Picker
    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null && booking != null) {
            try {
                val reportsDir = File(context.filesDir, "reports")
                if (!reportsDir.exists()) reportsDir.mkdirs()
                val destFile = File(reportsDir, "LabCare_Uploaded_Booking_${booking.id}.pdf")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                }
                staffViewModel.completeBookingWithReport(
                    context = context,
                    bookingId = booking.id,
                    summaryNotes = "External Laboratory Instrument PDF Attached.",
                    findings = "Verified diagnostic analyzer printout attached.",
                    parameters = parameterList,
                    customPdfPath = destFile.absolutePath
                )
            } catch (e: Exception) {
                // handle error via message
            }
        }
    }

    LaunchedEffect(detailState.actionSuccessMessage) {
        detailState.actionSuccessMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            staffViewModel.clearActionMessage()
        }
    }

    LaunchedEffect(detailState.errorMessage) {
        detailState.errorMessage?.let { err ->
            snackbarHostState.showSnackbar(err)
            staffViewModel.clearActionMessage()
        }
    }

    Scaffold(
        topBar = {
            LabCareTopBar(
                title = "Booking Details",
                subtitle = "Booking #LC-$bookingId",
                onBackClick = onNavigateBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (detailState.isActionLoading && detailState.booking == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = TealPrimary)
            }
        } else if (booking == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Booking not found or removed.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
            }
        } else {
            val existingReport = detailState.existingReport
            val specimenBarcode = "BC-LC-${booking.id.toString().padStart(5, '0')}"

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Status Card with Barcode Badge
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Booking #LC-${booking.id}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TealPrimary
                            )
                            StatusBadge(status = booking.status)
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = booking.testName,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Barcode Strip
                        Surface(
                            color = TealContainer.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.QrCode,
                                        contentDescription = null,
                                        tint = TealPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Specimen Barcode",
                                            fontSize = 10.sp,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = specimenBarcode,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = TextPrimary
                                        )
                                    }
                                }

                                TextButton(onClick = { showTubeLabelDialog = true }) {
                                    Text("View Vial Tag", fontSize = 12.sp, color = TealPrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Patient Details Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Patient & Order Details",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                        DetailItemRow("Patient Name", booking.patientName)
                        DetailItemRow("Patient Phone", booking.patientPhone)
                        DetailItemRow("Patient ID", "PID-${booking.patientId}")
                        DetailItemRow("Scheduled Date", DateUtils.formatIsoToDisplay(booking.bookingDate))
                        DetailItemRow("Scheduled Time", booking.bookingTime)
                        DetailItemRow("Sample Collection", booking.collectionMethod.displayName)
                        DetailItemRow("Demo Fee", "₹${booking.demoPrice.toInt()} (Demo Price)")

                        if (booking.address.isNotBlank()) {
                            DetailItemRow("Collection Address", booking.address)
                        }
                        if (booking.notes.isNotBlank()) {
                            DetailItemRow("Patient Notes", booking.notes)
                        }
                    }
                }

                // Action Section 1: Accept / Reject (When Pending)
                if (booking.status == BookingStatus.PENDING) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Review Booking Request",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Validate technician availability and test slot schedule.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { staffViewModel.updateStatus(booking.id, BookingStatus.REJECTED) },
                                    enabled = !detailState.isActionLoading,
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Reject")
                                }

                                Button(
                                    onClick = { staffViewModel.updateStatus(booking.id, BookingStatus.ACCEPTED) },
                                    enabled = !detailState.isActionLoading,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Accept Request")
                                }
                            }
                        }
                    }
                }

                // Action Section 2: Update Progress Status (When Accepted)
                if (booking.status == BookingStatus.ACCEPTED) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Sample Intake & Phlebotomy",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Once the physical blood or biological specimen is collected, transition to 'In Progress'.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = { staffViewModel.updateStatus(booking.id, BookingStatus.IN_PROGRESS) },
                                enabled = !detailState.isActionLoading,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.PendingActions, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Mark as Sample Received (In Progress)")
                            }
                        }
                    }
                }

                // Action Section 3: Diagnostic Report & Value Filling Automation
                if (booking.status == BookingStatus.IN_PROGRESS || booking.status == BookingStatus.ACCEPTED || booking.status == BookingStatus.COMPLETED) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Automatic Report Generator",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            if (existingReport != null) {
                                Surface(
                                    color = Color(0xFFDCFCE7),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "✓ Diagnostic PDF Report Attached & Published",
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF166534),
                                            fontSize = 13.sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Report Date: ${DateUtils.formatIsoToDisplay(existingReport.reportDate)} • Generated on Official Letterhead with Digital Doctor Sign.",
                                            color = Color(0xFF166534),
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedButton(
                                    onClick = { PdfGenerator.openReportPdf(context, existingReport.pdfFilePath) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Open / View Letterhead Report PDF")
                                }
                            } else {
                                Text(
                                    text = "Fill laboratory observed values below. The system automatically computes reference flags (Normal, High, Low) and generates a signed official letterhead report.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Automation Fast Presets
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            parameterList = TestParameterTemplates.getTemplatesForTest(booking.testName)
                                            summaryNotesInput = "All observed clinical parameters within normal reference intervals."
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp), tint = TealPrimary)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Auto Normal", fontSize = 11.sp, color = TealPrimary)
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            parameterList = TestParameterTemplates.getBorderlineAlertPreset(booking.testName)
                                            summaryNotesInput = "Clinical alert: Observed parameters exceed normal biological reference interval."
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFFB45309))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Auto Alert", fontSize = 11.sp, color = Color(0xFFB45309))
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Parameter Values List
                                Text(
                                    text = "Observation Values (${parameterList.size} Parameters):",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))

                                parameterList.forEachIndexed { index, param ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.background,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1.5f)) {
                                                Text(
                                                    text = param.name,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 12.sp,
                                                    color = TextPrimary
                                                )
                                                Text(
                                                    text = "Ref: ${param.referenceRange} ${param.unit}",
                                                    fontSize = 10.sp,
                                                    color = TextMuted
                                                )
                                            }

                                            // Status pill
                                            Surface(
                                                color = param.status.badgeColor,
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text(
                                                    text = param.status.displayName,
                                                    color = param.status.textColor,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(8.dp))

                                            // Interactive value entry
                                            OutlinedTextField(
                                                value = param.value,
                                                onValueChange = { newVal ->
                                                    parameterList = parameterList.toMutableList().also {
                                                        it[index] = param.withUpdatedValue(newVal)
                                                    }
                                                },
                                                modifier = Modifier.width(90.dp),
                                                singleLine = true,
                                                textStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                OutlinedTextField(
                                    value = summaryNotesInput,
                                    onValueChange = { summaryNotesInput = it },
                                    label = { Text("Pathologist Clinical Summary") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = findingsInput,
                                    onValueChange = { findingsInput = it },
                                    label = { Text("Quality Remarks & Instrument Notes") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                // Generate on Letterhead with Sign Button
                                Button(
                                    onClick = {
                                        focusManager.clearFocus()
                                        staffViewModel.completeBookingWithReport(
                                            context = context,
                                            bookingId = booking.id,
                                            summaryNotes = summaryNotesInput,
                                            findings = findingsInput,
                                            parameters = parameterList
                                        )
                                    },
                                    enabled = !detailState.isActionLoading,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    if (detailState.isActionLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Generate Signed Letterhead Report & Complete")
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Or upload external PDF file
                                OutlinedButton(
                                    onClick = { pdfPickerLauncher.launch("application/pdf") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Attach External Analyzer PDF from Device", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Specimen Tube Label Dialog
    if (showTubeLabelDialog && booking != null) {
        val tubeBarcode = "BC-LC-${booking.id.toString().padStart(5, '0')}"
        val tubeCapColor = when {
            booking.testName.contains("cbc", ignoreCase = true) || booking.testName.contains("blood", ignoreCase = true) -> "Lavender (K2 EDTA)"
            booking.testName.contains("glucose", ignoreCase = true) || booking.testName.contains("sugar", ignoreCase = true) -> "Grey (Sodium Fluoride)"
            booking.testName.contains("lipid", ignoreCase = true) || booking.testName.contains("thyroid", ignoreCase = true) -> "Gold / Red (SST Serum)"
            else -> "Light Blue (Sodium Citrate)"
        }

        AlertDialog(
            onDismissRequest = { showTubeLabelDialog = false },
            title = {
                Text(text = "Specimen Tube Tag", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8FAFC), shape = RoundedCornerShape(10.dp))
                        .border(1.dp, Color(0xFFCBD5E1), shape = RoundedCornerShape(10.dp))
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "LABCARE SPECIMEN VIAL", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TealPrimary)
                    Spacer(modifier = Modifier.height(6.dp))

                    // Simulated 1D Barcode
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .background(Color.White, shape = RoundedCornerShape(4.dp))
                            .border(1.dp, Color(0xFFE2E8F0), shape = RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "||||| ||| |||| || ||||| || |||||| |||",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            letterSpacing = 2.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "*$tubeBarcode*",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = Color(0xFFE2E8F0))
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Patient: ${booking.patientName} (PID-${booking.patientId})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("Test: ${booking.testName}", fontSize = 11.sp, color = TextSecondary)
                        Text("Vial Cap: $tubeCapColor", fontSize = 11.sp, color = TealPrimary, fontWeight = FontWeight.Bold)
                        Text("Intake Date: ${DateUtils.formatIsoToDisplay(booking.bookingDate)}", fontSize = 10.sp, color = TextMuted)
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showTubeLabelDialog = false }) {
                    Text("Close Tag")
                }
            }
        )
    }
}
