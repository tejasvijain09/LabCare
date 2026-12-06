package com.example.labcare.data.local

import androidx.room.TypeConverter
import com.example.labcare.model.BookingStatus
import com.example.labcare.model.CollectionMethod
import com.example.labcare.model.UserRole

class Converters {
    @TypeConverter
    fun fromUserRole(value: UserRole): String = value.name

    @TypeConverter
    fun toUserRole(value: String): UserRole = runCatching { UserRole.valueOf(value) }.getOrDefault(UserRole.PATIENT)

    @TypeConverter
    fun fromBookingStatus(value: BookingStatus): String = value.name

    @TypeConverter
    fun toBookingStatus(value: String): BookingStatus = runCatching { BookingStatus.valueOf(value) }.getOrDefault(BookingStatus.PENDING)

    @TypeConverter
    fun fromCollectionMethod(value: CollectionMethod): String = value.name

    @TypeConverter
    fun toCollectionMethod(value: String): CollectionMethod = runCatching { CollectionMethod.valueOf(value) }.getOrDefault(CollectionMethod.LAB_VISIT)
}
