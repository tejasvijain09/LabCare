package com.example.labcare.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.labcare.model.UserRole
import com.example.labcare.ui.screens.auth.LoginScreen
import com.example.labcare.ui.screens.auth.RegisterScreen
import com.example.labcare.ui.screens.patient.BookTestScreen
import com.example.labcare.ui.screens.patient.PatientMainScreen
import com.example.labcare.ui.screens.staff.BookingDetailScreen
import com.example.labcare.ui.screens.staff.ManageBookingsScreen
import com.example.labcare.ui.screens.staff.StaffDashboardScreen
import com.example.labcare.ui.viewmodel.AuthViewModel
import com.example.labcare.ui.viewmodel.PatientViewModel
import com.example.labcare.ui.viewmodel.StaffViewModel

@Composable
fun LabCareNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    patientViewModel: PatientViewModel,
    staffViewModel: StaffViewModel
) {
    val currentUser by authViewModel.currentUser.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        // 1. Login Screen
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToPatient = {
                    navController.navigate(Screen.PatientMain.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToStaff = {
                    navController.navigate(Screen.StaffDashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        // 2. Patient Registration Screen
        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onRegistrationSuccess = {
                    navController.navigate(Screen.PatientMain.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        // 3. Patient Main Screen (Dashboard, Catalogue, My Bookings, Health Vault)
        composable(Screen.PatientMain.route) {
            if (currentUser != null && currentUser?.role == UserRole.STAFF) {
                // Safeguard: Prevent staff from viewing patient screens
                navController.navigate(Screen.StaffDashboard.route) {
                    popUpTo(Screen.PatientMain.route) { inclusive = true }
                }
            } else {
                PatientMainScreen(
                    authViewModel = authViewModel,
                    patientViewModel = patientViewModel,
                    onBookTestClick = { testId ->
                        navController.navigate(Screen.BookTest.createRoute(testId))
                    },
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }

        // 4. Book Test Screen
        composable(
            route = Screen.BookTest.route,
            arguments = listOf(navArgument("testId") { type = NavType.LongType })
        ) { backStackEntry ->
            val testId = backStackEntry.arguments?.getLong("testId") ?: 0L
            BookTestScreen(
                testId = testId,
                patientViewModel = patientViewModel,
                onNavigateBack = { navController.popBackStack() },
                onBookingConfirmed = {
                    navController.popBackStack()
                }
            )
        }

        // 5. Staff Dashboard Screen
        composable(Screen.StaffDashboard.route) {
            if (currentUser != null && currentUser?.role == UserRole.PATIENT) {
                // Safeguard: Prevent patients from accessing staff screens
                navController.navigate(Screen.PatientMain.route) {
                    popUpTo(Screen.StaffDashboard.route) { inclusive = true }
                }
            } else {
                StaffDashboardScreen(
                    authViewModel = authViewModel,
                    staffViewModel = staffViewModel,
                    onNavigateToManageBookings = { statusFilter ->
                        navController.navigate(Screen.ManageBookings.createRoute(statusFilter))
                    },
                    onOpenBookingDetail = { bookingId ->
                        navController.navigate(Screen.BookingDetail.createRoute(bookingId))
                    },
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }

        // 6. Manage Bookings Screen
        composable(
            route = Screen.ManageBookings.route,
            arguments = listOf(navArgument("status") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val status = backStackEntry.arguments?.getString("status")
            ManageBookingsScreen(
                initialStatusFilter = status,
                staffViewModel = staffViewModel,
                onNavigateBack = { navController.popBackStack() },
                onOpenBookingDetail = { bookingId ->
                    navController.navigate(Screen.BookingDetail.createRoute(bookingId))
                }
            )
        }

        // 7. Booking Details and Report Management Screen
        composable(
            route = Screen.BookingDetail.route,
            arguments = listOf(navArgument("bookingId") { type = NavType.LongType })
        ) { backStackEntry ->
            val bookingId = backStackEntry.arguments?.getLong("bookingId") ?: 0L
            BookingDetailScreen(
                bookingId = bookingId,
                staffViewModel = staffViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
