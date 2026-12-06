package com.example.labcare.data.repository

import com.example.labcare.data.local.dao.BookingDao
import com.example.labcare.data.local.entity.BookingEntity
import com.example.labcare.model.BookingStatus
import kotlinx.coroutines.flow.Flow

class BookingRepository(private val bookingDao: BookingDao) {

    fun getAllBookings(): Flow<List<BookingEntity>> = bookingDao.getAllBookings()

    fun getBookingsForPatient(patientId: Long): Flow<List<BookingEntity>> =
        bookingDao.getBookingsForPatient(patientId)

    suspend fun getBookingById(id: Long): BookingEntity? = bookingDao.getBookingById(id)

    fun getBookingFlowById(id: Long): Flow<BookingEntity?> = bookingDao.getBookingFlowById(id)

    suspend fun createBooking(booking: BookingEntity): Long = bookingDao.insertBooking(booking)

    suspend fun updateBookingStatus(bookingId: Long, status: BookingStatus) {
        bookingDao.updateBookingStatus(bookingId, status)
    }

    suspend fun updateBooking(booking: BookingEntity) {
        bookingDao.updateBooking(booking)
    }

    fun countByStatus(status: BookingStatus): Flow<Int> = bookingDao.countByStatus(status)

    fun countTotal(): Flow<Int> = bookingDao.countAll()
}
