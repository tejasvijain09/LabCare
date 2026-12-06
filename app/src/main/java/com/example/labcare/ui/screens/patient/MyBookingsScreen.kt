package com.example.labcare.ui.screens.patient

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.labcare.data.local.entity.BookingEntity
import com.example.labcare.model.BookingStatus
import com.example.labcare.ui.components.BookingItemCard
import com.example.labcare.ui.components.DetailItemRow
import com.example.labcare.ui.components.EmptyStateView
import com.example.labcare.ui.components.StatusBadge
import com.example.labcare.ui.theme.TealPrimary
import com.example.labcare.ui.theme.TextMuted
import com.example.labcare.ui.theme.TextPrimary
import com.example.labcare.ui.theme.TextSecondary
import com.example.labcare.ui.viewmodel.PatientViewModel
import com.example.labcare.utils.DateUtils

@Composable
fun MyBookingsScreen(
    patientViewModel: PatientViewModel,
    onNavigateToCatalogue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bookings by patientViewModel.patientBookings.collectAsState()
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var selectedBookingForDetails by remember { mutableStateOf<BookingEntity?>(null) }

    val filterTabs = listOf("All", "Pending", "Accepted", "In Progress", "Completed")

    val displayedBookings = remember(bookings, selectedTabIndex) {
        when (selectedTabIndex) {
            1 -> bookings.filter { it.status == BookingStatus.PENDING }
            2 -> bookings.filter { it.status == BookingStatus.ACCEPTED }
            3 -> bookings.filter { it.status == BookingStatus.IN_PROGRESS }
            4 -> bookings.filter { it.status == BookingStatus.COMPLETED }
            else -> bookings
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = Color.White,
            contentColor = TealPrimary
        ) {
            filterTabs.forEachIndexed { index, tabTitle ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = {
                        Text(
                            text = tabTitle,
                            fontSize = 12.sp,
                            fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        if (displayedBookings.isEmpty()) {
            EmptyStateView(
                title = "No Bookings Found",
                message = if (selectedTabIndex == 0) "You haven't requested any diagnostic tests yet."
                else "No bookings found with status '${filterTabs[selectedTabIndex]}'.",
                icon = Icons.Default.CalendarMonth,
                actionLabel = if (selectedTabIndex == 0) "Browse Diagnostic Tests" else null,
                onActionClick = if (selectedTabIndex == 0) onNavigateToCatalogue else null
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(displayedBookings, key = { it.id }) { booking ->
                    BookingItemCard(
                        booking = booking,
                        onClick = { selectedBookingForDetails = booking }
                    )
                }
            }
        }
    }

    // Booking Details Dialog
    selectedBookingForDetails?.let { booking ->
        AlertDialog(
            onDismissRequest = { selectedBookingForDetails = null },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Booking Details",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    StatusBadge(status = booking.status)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = booking.testName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TealPrimary
                    )
                    Text(
                        text = "Booking Reference: #LC-${booking.id}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(12.dp))

                    DetailItemRow(label = "Date & Time", value = "${DateUtils.formatIsoToDisplay(booking.bookingDate)} at ${booking.bookingTime}")
                    DetailItemRow(label = "Collection Type", value = booking.collectionMethod.displayName)
                    if (booking.address.isNotBlank()) {
                        DetailItemRow(label = "Collection Address", value = booking.address)
                    }
                    DetailItemRow(label = "Demo Fee", value = "₹${booking.demoPrice.toInt()} (Demo Price)")
                    DetailItemRow(label = "Patient Contact", value = booking.patientPhone)
                    if (booking.notes.isNotBlank()) {
                        DetailItemRow(label = "Patient Notes", value = booking.notes)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when (booking.status) {
                            BookingStatus.PENDING -> "Status Note: Your booking is awaiting laboratory technician review and approval."
                            BookingStatus.ACCEPTED -> "Status Note: Your booking is confirmed. Please adhere to sample instructions."
                            BookingStatus.IN_PROGRESS -> "Status Note: Sample received by lab. Diagnostic analysis in progress."
                            BookingStatus.COMPLETED -> "Status Note: Analysis complete! Your digital report is available in the Health Vault."
                            BookingStatus.REJECTED -> "Status Note: Booking could not be accommodated. Please re-schedule."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedBookingForDetails = null },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Close")
                }
            }
        )
    }
}



