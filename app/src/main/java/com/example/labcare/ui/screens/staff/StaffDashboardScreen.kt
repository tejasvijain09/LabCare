package com.example.labcare.ui.screens.staff

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.labcare.model.BookingStatus
import com.example.labcare.ui.components.BookingItemCard
import com.example.labcare.ui.components.LabCareTopBar
import com.example.labcare.ui.components.SectionHeader
import com.example.labcare.ui.components.StatMetricCard
import com.example.labcare.ui.theme.StatusAcceptedBg
import com.example.labcare.ui.theme.StatusAcceptedText
import com.example.labcare.ui.theme.StatusCompletedBg
import com.example.labcare.ui.theme.StatusCompletedText
import com.example.labcare.ui.theme.StatusInProgressBg
import com.example.labcare.ui.theme.StatusInProgressText
import com.example.labcare.ui.theme.StatusPendingBg
import com.example.labcare.ui.theme.StatusPendingText
import com.example.labcare.ui.theme.TealContainer
import com.example.labcare.ui.theme.TealPrimary
import com.example.labcare.ui.theme.TextMuted
import com.example.labcare.ui.theme.TextPrimary
import com.example.labcare.ui.theme.TextSecondary
import com.example.labcare.ui.viewmodel.AuthViewModel
import com.example.labcare.ui.viewmodel.StaffViewModel
import com.example.labcare.utils.AppBranding

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffDashboardScreen(
    authViewModel: AuthViewModel,
    staffViewModel: StaffViewModel,
    onNavigateToManageBookings: (String?) -> Unit,
    onOpenBookingDetail: (Long) -> Unit,
    onLogout: () -> Unit
) {
    val staffUser by staffViewModel.currentUser.collectAsState()
    val totalCount by staffViewModel.totalBookingsCount.collectAsState()
    val pendingCount by staffViewModel.pendingCount.collectAsState()
    val acceptedCount by staffViewModel.acceptedCount.collectAsState()
    val completedCount by staffViewModel.completedCount.collectAsState()
    val allBookings by staffViewModel.filteredBookings.collectAsState()
    val allTests by staffViewModel.allTests.collectAsState()
    val allPatients by staffViewModel.allPatients.collectAsState()

    val pendingBookings = allBookings.filter { it.status == BookingStatus.PENDING }

    // Dialog States
    var showBarcodeScannerDialog by remember { mutableStateOf(false) }
    var showAddTestDialog by remember { mutableStateOf(false) }
    var showWalkInDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            LabCareTopBar(
                title = AppBranding.APP_NAME,
                subtitle = "Laboratory Staff Portal • ${staffUser?.fullName ?: "Staff"}",
                onLogoutClick = {
                    authViewModel.logout(onLogout)
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Welcome Header Card & Automation Quick-Action Bar
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Lab Operations Console",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Automate specimen intake, scan vial barcodes, generate signed letterhead reports, and add diagnostic tests.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Fast Automation Action Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showBarcodeScannerDialog = true },
                                modifier = Modifier.weight(1.2f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Scan Barcode", fontSize = 12.sp)
                            }

                            OutlinedButton(
                                onClick = { showAddTestDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("+ Add Test", fontSize = 12.sp)
                            }

                            OutlinedButton(
                                onClick = { showWalkInDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Walk-in", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Metrics 2x2 Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatMetricCard(
                            title = "Total Bookings",
                            count = totalCount,
                            icon = Icons.AutoMirrored.Filled.Assignment,
                            containerColor = TealContainer,
                            contentColor = TealPrimary,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigateToManageBookings(null) }
                        )

                        StatMetricCard(
                            title = "Pending Review",
                            count = pendingCount,
                            icon = Icons.Default.PendingActions,
                            containerColor = StatusPendingBg,
                            contentColor = StatusPendingText,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigateToManageBookings(BookingStatus.PENDING.name) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatMetricCard(
                            title = "Accepted / Active",
                            count = acceptedCount,
                            icon = Icons.Default.ThumbUp,
                            containerColor = StatusAcceptedBg,
                            contentColor = StatusAcceptedText,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigateToManageBookings(BookingStatus.ACCEPTED.name) }
                        )

                        StatMetricCard(
                            title = "Completed",
                            count = completedCount,
                            icon = Icons.Default.CheckCircle,
                            containerColor = StatusCompletedBg,
                            contentColor = StatusCompletedText,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigateToManageBookings(BookingStatus.COMPLETED.name) }
                        )
                    }
                }
            }

            // Pending Queue Section
            item {
                SectionHeader(
                    title = "Pending Action Required (${pendingBookings.size})",
                    actionText = "View All",
                    onActionClick = { onNavigateToManageBookings(BookingStatus.PENDING.name) }
                )
            }

            if (pendingBookings.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF166534),
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "All Clear!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "No pending diagnostic appointments require review.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                items(pendingBookings.take(4)) { booking ->
                    BookingItemCard(
                        booking = booking,
                        onClick = { onOpenBookingDetail(booking.id) }
                    )
                }
            }
        }
    }

    // 1. BARCODE SPECIMEN SCANNER MODAL
    if (showBarcodeScannerDialog) {
        var manualBarcode by remember { mutableStateOf("") }
        var scanError by remember { mutableStateOf<String?>(null) }

        val infiniteTransition = rememberInfiniteTransition(label = "laser")
        val laserPosition by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 90f,
            animationSpec = infiniteRepeatable(
                animation = tween(1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "laser_y"
        )

        AlertDialog(
            onDismissRequest = { showBarcodeScannerDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = TealPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Specimen Barcode Scanner", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Point camera at vial barcode, or pick an active specimen below:",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Simulated Laser Camera Scanner Viewport
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .background(Color(0xFF0F172A), shape = RoundedCornerShape(12.dp))
                            .border(2.dp, TealPrimary, shape = RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        // Barcode placeholder graphic
                        Text(
                            text = "|||| ||| |||||| ||| ||||| ||||",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = Color.White.copy(alpha = 0.35f),
                            letterSpacing = 2.sp
                        )

                        // Animated Laser Line
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .offset(y = (laserPosition - 45).dp)
                                .background(Color(0xFFEF4444))
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Quick-Scan Active Samples Carousel
                    Text(
                        text = "Active Laboratory Specimens (1-Tap Scan):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(allBookings.take(5)) { b ->
                            val bCode = "BC-LC-${b.id.toString().padStart(5, '0')}"
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = TealContainer.copy(alpha = 0.6f),
                                modifier = Modifier.clickable {
                                    showBarcodeScannerDialog = false
                                    onOpenBookingDetail(b.id)
                                }
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                    Text(text = bCode, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = TealPrimary)
                                    Text(text = b.patientName, fontSize = 9.sp, color = TextPrimary)
                                    Text(text = b.testName, fontSize = 8.sp, color = TextSecondary)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Manual Barcode Input
                    OutlinedTextField(
                        value = manualBarcode,
                        onValueChange = {
                            manualBarcode = it
                            scanError = null
                        },
                        label = { Text("Or Type Barcode / Booking ID") },
                        placeholder = { Text("e.g. BC-LC-00004 or 4") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    if (scanError != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = scanError!!, color = Color.Red, fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val matchedId = staffViewModel.resolveBarcodeToBookingId(manualBarcode)
                        if (matchedId != null) {
                            showBarcodeScannerDialog = false
                            onOpenBookingDetail(matchedId)
                        } else {
                            scanError = "No sample found matching '$manualBarcode'"
                        }
                    }
                ) {
                    Text("Lookup Sample")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBarcodeScannerDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 2. ADD DIAGNOSTIC TEST MODAL (Admin Feature)
    if (showAddTestDialog) {
        var testName by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Hematology") }
        var price by remember { mutableStateOf("450") }
        var sampleType by remember { mutableStateOf("Whole Blood (EDTA)") }
        var tatHours by remember { mutableStateOf("12") }
        var fastingRequired by remember { mutableStateOf(false) }
        var description by remember { mutableStateOf("Comprehensive diagnostic profile with automated reference calibration.") }
        var addError by remember { mutableStateOf<String?>(null) }

        val categoryOptions = listOf("Hematology", "Biochemistry", "Thyroid & Hormones", "Diabetes", "Immunology", "Urine & Renal")
        var categoryExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddTestDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MedicalServices, contentDescription = null, tint = TealPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Diagnostic Test", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = testName,
                        onValueChange = { testName = it },
                        label = { Text("Test Name") },
                        placeholder = { Text("e.g. Liver Function Test (LFT)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    // Category Dropdown
                    ExposedDropdownMenuBox(
                        expanded = categoryExpanded,
                        onExpandedChange = { categoryExpanded = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = category,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                            shape = RoundedCornerShape(10.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = categoryExpanded,
                            onDismissRequest = { categoryExpanded = false }
                        ) {
                            categoryOptions.forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt) },
                                    onClick = {
                                        category = opt
                                        categoryExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = price,
                            onValueChange = { price = it },
                            label = { Text("Price (₹)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )

                        OutlinedTextField(
                            value = tatHours,
                            onValueChange = { tatHours = it },
                            label = { Text("TAT (Hrs)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    OutlinedTextField(
                        value = sampleType,
                        onValueChange = { sampleType = it },
                        label = { Text("Sample / Tube Type") },
                        placeholder = { Text("e.g. Serum / EDTA Blood") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Fasting Required (10-12 Hrs):", fontSize = 12.sp, color = TextPrimary)
                        Switch(
                            checked = fastingRequired,
                            onCheckedChange = { fastingRequired = it }
                        )
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Clinical Description") },
                        singleLine = false,
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    if (addError != null) {
                        Text(text = addError!!, color = Color.Red, fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val numPrice = price.toDoubleOrNull()
                        val numTat = tatHours.toIntOrNull() ?: 24
                        if (testName.isBlank()) {
                            addError = "Please enter test name."
                        } else if (numPrice == null || numPrice <= 0) {
                            addError = "Please enter a valid price."
                        } else {
                            staffViewModel.addNewTest(
                                name = testName,
                                category = category,
                                description = description,
                                price = numPrice,
                                sampleType = sampleType,
                                turnaroundHours = numTat,
                                fastingRequired = fastingRequired,
                                onSuccess = {
                                    showAddTestDialog = false
                                }
                            )
                        }
                    }
                ) {
                    Text("Save to Catalogue")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTestDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 3. WALK-IN INTAKE MODAL (Fast Registration)
    if (showWalkInDialog) {
        var selectedPatient by remember { mutableStateOf(allPatients.firstOrNull()) }
        var selectedTest by remember { mutableStateOf(allTests.firstOrNull()) }
        var patientExpanded by remember { mutableStateOf(false) }
        var testExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showWalkInDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null, tint = TealPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Walk-in Patient Intake", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Instantly register a walk-in sample and jump directly into observation value entry.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    // Patient Dropdown
                    ExposedDropdownMenuBox(
                        expanded = patientExpanded,
                        onExpandedChange = { patientExpanded = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedPatient?.fullName ?: "Select Patient",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Patient") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = patientExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                            shape = RoundedCornerShape(10.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = patientExpanded,
                            onDismissRequest = { patientExpanded = false }
                        ) {
                            allPatients.forEach { pat ->
                                DropdownMenuItem(
                                    text = { Text("${pat.fullName} (${pat.phone})") },
                                    onClick = {
                                        selectedPatient = pat
                                        patientExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Test Dropdown
                    ExposedDropdownMenuBox(
                        expanded = testExpanded,
                        onExpandedChange = { testExpanded = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedTest?.let { "${it.name} - ₹${it.demoPrice.toInt()}" } ?: "Select Test",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Diagnostic Test") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = testExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                            shape = RoundedCornerShape(10.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = testExpanded,
                            onDismissRequest = { testExpanded = false }
                        ) {
                            allTests.forEach { t ->
                                DropdownMenuItem(
                                    text = { Text("${t.name} (₹${t.demoPrice.toInt()})") },
                                    onClick = {
                                        selectedTest = t
                                        testExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val pat = selectedPatient
                        val tst = selectedTest
                        if (pat != null && tst != null) {
                            staffViewModel.createWalkInBooking(
                                patientId = pat.id,
                                patientName = pat.fullName,
                                patientPhone = pat.phone,
                                testId = tst.id,
                                testName = tst.name,
                                price = tst.demoPrice,
                                onCreated = { newBookingId ->
                                    showWalkInDialog = false
                                    onOpenBookingDetail(newBookingId)
                                }
                            )
                        }
                    }
                ) {
                    Text("Create & Open Intake")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWalkInDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
