package com.example.labcare.ui.screens.patient

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.labcare.ui.components.LabCareTopBar
import com.example.labcare.ui.theme.TealContainer
import com.example.labcare.ui.theme.TealPrimary
import com.example.labcare.ui.theme.TextMuted
import com.example.labcare.ui.viewmodel.AuthViewModel
import com.example.labcare.ui.viewmodel.PatientViewModel
import com.example.labcare.utils.AppBranding

@Composable
fun PatientMainScreen(
    authViewModel: AuthViewModel,
    patientViewModel: PatientViewModel,
    onBookTestClick: (Long) -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val currentUser by patientViewModel.currentUser.collectAsState()

    val tabs = listOf(
        Triple("Dashboard", Icons.Default.Home, "Overview"),
        Triple("Catalogue", Icons.Default.Science, "All Tests"),
        Triple("My Bookings", Icons.Default.CalendarMonth, "Track"),
        Triple("Health Vault", Icons.Default.FolderShared, "Reports")
    )

    Scaffold(
        topBar = {
            LabCareTopBar(
                title = AppBranding.APP_NAME,
                subtitle = "Patient Portal • ${currentUser?.fullName ?: ""}",
                onLogoutClick = {
                    authViewModel.logout(onLogout)
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 6.dp
            ) {
                tabs.forEachIndexed { index, (title, icon, _) ->
                    val isSelected = selectedTab == index
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = title
                            )
                        },
                        label = {
                            Text(
                                text = title,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = TealPrimary,
                            selectedTextColor = TealPrimary,
                            indicatorColor = TealContainer,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted
                        )
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> PatientDashboardScreen(
                    patientViewModel = patientViewModel,
                    onNavigateToCatalogue = { selectedTab = 1 },
                    onNavigateToMyBookings = { selectedTab = 2 },
                    onNavigateToHealthVault = { selectedTab = 3 }
                )
                1 -> TestCatalogueScreen(
                    patientViewModel = patientViewModel,
                    onBookTest = onBookTestClick
                )
                2 -> MyBookingsScreen(
                    patientViewModel = patientViewModel,
                    onNavigateToCatalogue = { selectedTab = 1 }
                )
                3 -> HealthVaultScreen(
                    patientViewModel = patientViewModel,
                    onNavigateToCatalogue = { selectedTab = 1 }
                )
            }
        }
    }
}
