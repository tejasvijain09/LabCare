package com.example.labcare.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.labcare.data.local.entity.BookingEntity
import com.example.labcare.data.local.entity.DiagnosticTestEntity
import com.example.labcare.data.local.entity.ReportEntity
import com.example.labcare.data.local.entity.UserEntity
import com.example.labcare.model.BookingStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUser(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE role = 'PATIENT' ORDER BY fullName ASC")
    fun getAllPatients(): Flow<List<UserEntity>>

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int
}

@Dao
interface DiagnosticTestDao {
    @Query("SELECT * FROM diagnostic_tests ORDER BY category ASC, name ASC")
    fun getAllTests(): Flow<List<DiagnosticTestEntity>>

    @Query("SELECT * FROM diagnostic_tests WHERE id = :id LIMIT 1")
    suspend fun getTestById(id: Long): DiagnosticTestEntity?

    @Query("SELECT * FROM diagnostic_tests WHERE name LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchTests(query: String): Flow<List<DiagnosticTestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tests: List<DiagnosticTestEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTest(test: DiagnosticTestEntity): Long

    @Delete
    suspend fun deleteTest(test: DiagnosticTestEntity)

    @Query("SELECT COUNT(*) FROM diagnostic_tests")
    suspend fun getTestCount(): Int
}

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings ORDER BY createdAt DESC")
    fun getAllBookings(): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE patientId = :patientId ORDER BY createdAt DESC")
    fun getBookingsForPatient(patientId: Long): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE id = :id LIMIT 1")
    suspend fun getBookingById(id: Long): BookingEntity?

    @Query("SELECT * FROM bookings WHERE id = :id LIMIT 1")
    fun getBookingFlowById(id: Long): Flow<BookingEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity): Long

    @Query("UPDATE bookings SET status = :status WHERE id = :bookingId")
    suspend fun updateBookingStatus(bookingId: Long, status: BookingStatus)

    @Update
    suspend fun updateBooking(booking: BookingEntity)

    @Query("SELECT COUNT(*) FROM bookings WHERE status = :status")
    fun countByStatus(status: BookingStatus): Flow<Int>

    @Query("SELECT COUNT(*) FROM bookings")
    fun countAll(): Flow<Int>
}

@Dao
interface ReportDao {
    @Query("SELECT * FROM reports WHERE patientId = :patientId ORDER BY createdAt DESC")
    fun getReportsForPatient(patientId: Long): Flow<List<ReportEntity>>

    @Query("SELECT * FROM reports WHERE bookingId = :bookingId LIMIT 1")
    suspend fun getReportByBookingId(bookingId: Long): ReportEntity?

    @Query("SELECT * FROM reports WHERE id = :id LIMIT 1")
    suspend fun getReportById(id: Long): ReportEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ReportEntity): Long

    @Query("SELECT * FROM reports ORDER BY createdAt DESC")
    fun getAllReports(): Flow<List<ReportEntity>>
}
