package com.example.labcare.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.labcare.model.BookingStatus
import com.example.labcare.model.CollectionMethod
import com.example.labcare.model.UserRole

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fullName: String,
    val email: String,
    val phone: String,
    val password: String, // Demo MVP authentication
    val role: UserRole
)

@Entity(tableName = "diagnostic_tests")
data class DiagnosticTestEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val code: String,
    val category: String,
    val description: String,
    val demoPrice: Double,
    val turnaroundTimeHours: Int = 24,
    val fastingRequired: Boolean = false,
    val sampleType: String = "Blood"
)

@Entity(
    tableName = "bookings",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = DiagnosticTestEntity::class,
            parentColumns = ["id"],
            childColumns = ["testId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("patientId"),
        Index("testId")
    ]
)
data class BookingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val patientId: Long,
    val patientName: String,
    val patientPhone: String,
    val testId: Long,
    val testName: String,
    val demoPrice: Double,
    val bookingDate: String, // Format: YYYY-MM-DD
    val bookingTime: String, // e.g. 09:30 AM
    val collectionMethod: CollectionMethod,
    val status: BookingStatus = BookingStatus.PENDING,
    val address: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "reports",
    foreignKeys = [
        ForeignKey(
            entity = BookingEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookingId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("bookingId", unique = true),
        Index("patientId")
    ]
)
data class ReportEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val bookingId: Long,
    val patientId: Long,
    val patientName: String,
    val testName: String,
    val reportDate: String,
    val pdfFilePath: String,
    val summaryNotes: String,
    val testFindings: String = "All observed parameters within clinical reference intervals.",
    val createdAt: Long = System.currentTimeMillis()
)
