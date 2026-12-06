package com.example.labcare.ui.screens.staff

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.labcare.model.BookingStatus
import com.example.labcare.ui.components.EmptyStateView
import com.example.labcare.ui.components.LabCareTopBar
import com.example.labcare.ui.components.BookingItemCard
import com.example.labcare.ui.theme.TealPrimary
import com.example.labcare.ui.theme.TextMuted
import com.example.labcare.ui.viewmodel.StaffViewModel

@Composable
fun ManageBookingsScreen(
    initialStatusFilter: String?,
    staffViewModel: StaffViewModel,
    onNavigateBack: () -> Unit,
    onOpenBookingDetail: (Long) -> Unit
) {
    val searchQuery by staffViewModel.searchQuery.collectAsState()
    val statusFilter by staffViewModel.statusFilter.collectAsState()
    val filteredBookings by staffViewModel.filteredBookings.collectAsState()

    LaunchedEffect(initialStatusFilter) {
        if (initialStatusFilter != null) {
            val status = BookingStatus.fromString(initialStatusFilter)
            staffViewModel.onStatusFilterChanged(status)
        }
    }

    val filterOptions = listOf(
        null to "All Statuses",
        BookingStatus.PENDING to "Pending",
        BookingStatus.ACCEPTED to "Accepted",
        BookingStatus.IN_PROGRESS to "In Progress",
        BookingStatus.COMPLETED to "Completed",
        BookingStatus.REJECTED to "Rejected"
    )

    Scaffold(
        topBar = {
            LabCareTopBar(
                title = "Manage Bookings",
                subtitle = "${filteredBookings.size} bookings shown",
                onBackClick = onNavigateBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search and Status Filters Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { staffViewModel.onSearchQueryChanged(it) },
                    placeholder = { Text("Search patient, test, or barcode (BC-LC-...)...") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = TealPrimary)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { staffViewModel.onSearchQueryChanged("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextMuted)
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filterOptions.forEach { (statusKey, label) ->
                        val isSelected = statusFilter == statusKey
                        FilterChip(
                            selected = isSelected,
                            onClick = { staffViewModel.onStatusFilterChanged(statusKey) },
                            label = { Text(label, fontSize = 12.sp) },
                            shape = RoundedCornerShape(20.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TealPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            if (filteredBookings.isEmpty()) {
                EmptyStateView(
                    title = "No Matching Bookings",
                    message = "No booking records match your current search and filter settings.",
                    icon = Icons.Default.Search,
                    actionLabel = "Clear Filters",
                    onActionClick = {
                        staffViewModel.onSearchQueryChanged("")
                        staffViewModel.onStatusFilterChanged(null)
                    }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredBookings, key = { it.id }) { booking ->
                        BookingItemCard(
                            booking = booking,
                            onClick = { onOpenBookingDetail(booking.id) }
                        )
                    }
                }
            }
        }
    }
}
