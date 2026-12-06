package com.example.labcare.data.repository

import com.example.labcare.data.local.dao.UserDao
import com.example.labcare.data.local.entity.UserEntity
import com.example.labcare.model.SessionUser
import com.example.labcare.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthRepository(private val userDao: UserDao) {

    private val _currentUser = MutableStateFlow<SessionUser?>(null)
    val currentUser: StateFlow<SessionUser?> = _currentUser.asStateFlow()

    suspend fun login(email: String, password: String): Result<SessionUser> {
        val trimmedEmail = email.trim()
        val user = userDao.getUserByEmail(trimmedEmail)
            ?: return Result.failure(Exception("No account registered with this email address."))

        if (user.password != password) {
            return Result.failure(Exception("Invalid password. Please check your demo credentials."))
        }

        val sessionUser = SessionUser(
            id = user.id,
            fullName = user.fullName,
            email = user.email,
            phone = user.phone,
            role = user.role
        )
        _currentUser.value = sessionUser
        return Result.success(sessionUser)
    }

    suspend fun registerPatient(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ): Result<SessionUser> {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isEmpty() || password.isEmpty() || fullName.isEmpty()) {
            return Result.failure(Exception("All fields are required for registration."))
        }

        val existingUser = userDao.getUserByEmail(trimmedEmail)
        if (existingUser != null) {
            return Result.failure(Exception("An account with this email already exists."))
        }

        val newEntity = UserEntity(
            fullName = fullName.trim(),
            email = trimmedEmail,
            phone = phone.trim(),
            password = password,
            role = UserRole.PATIENT // Registration is strictly for patients
        )

        val newId = userDao.insertUser(newEntity)
        val sessionUser = SessionUser(
            id = newId,
            fullName = newEntity.fullName,
            email = newEntity.email,
            phone = newEntity.phone,
            role = UserRole.PATIENT
        )
        _currentUser.value = sessionUser
        return Result.success(sessionUser)
    }

    fun logout() {
        _currentUser.value = null
    }

    fun setDirectSession(user: SessionUser) {
        _currentUser.value = user
    }

    fun getAllPatients(): kotlinx.coroutines.flow.Flow<List<UserEntity>> = userDao.getAllPatients()

    suspend fun getUserById(id: Long): UserEntity? = userDao.getUserById(id)
}
