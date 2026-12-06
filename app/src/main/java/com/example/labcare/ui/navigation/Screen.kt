package com.example.labcare.ui.navigation

sealed class Screen(val route: String) {
    // Auth Routes
    object Login : Screen("login")
    object Register : Screen("register")

    // Patient Routes
    object PatientMain : Screen("patient_main")
    object BookTest : Screen("book_test/{testId}") {
        fun createRoute(testId: Long): String = "book_test/$testId"
    }

    // Staff Routes
    object StaffDashboard : Screen("staff_dashboard")
    object ManageBookings : Screen("manage_bookings?status={status}") {
        fun createRoute(status: String? = null): String {
            return if (status != null) "manage_bookings?status=$status" else "manage_bookings"
        }
    }
    object BookingDetail : Screen("booking_detail/{bookingId}") {
        fun createRoute(bookingId: Long): String = "booking_detail/$bookingId"
    }
}

sealed class PatientBottomNavTab(
    val route: String,
    val title: String,
    val iconName: String
) {
    object Dashboard : PatientBottomNavTab("patient_dashboard", "Home", "Home")
    object Catalogue : PatientBottomNavTab("test_catalogue", "Tests", "Science")
    object MyBookings : PatientBottomNavTab("my_bookings", "Bookings", "CalendarToday")
    object HealthVault : PatientBottomNavTab("health_vault", "Reports", "FolderShared")
}
