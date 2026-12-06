package com.example.labcare.model

enum class UserRole {
    PATIENT,
    STAFF
}

enum class BookingStatus(val displayName: String) {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    REJECTED("Rejected"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed");

    companion object {
        fun fromString(value: String): BookingStatus {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: PENDING
        }
    }
}

enum class CollectionMethod(val displayName: String) {
    LAB_VISIT("Lab Visit"),
    HOME_COLLECTION("Home Collection")
}

data class SessionUser(
    val id: Long,
    val fullName: String,
    val email: String,
    val phone: String,
    val role: UserRole
)
