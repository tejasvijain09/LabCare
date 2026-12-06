package com.example.labcare.data.repository

import com.example.labcare.data.local.dao.DiagnosticTestDao
import com.example.labcare.data.local.entity.DiagnosticTestEntity
import kotlinx.coroutines.flow.Flow

class DiagnosticTestRepository(private val testDao: DiagnosticTestDao) {

    fun getAllTests(): Flow<List<DiagnosticTestEntity>> = testDao.getAllTests()

    fun searchTests(query: String): Flow<List<DiagnosticTestEntity>> {
        val trimmed = query.trim()
        return if (trimmed.isEmpty()) {
            testDao.getAllTests()
        } else {
            testDao.searchTests(trimmed)
        }
    }

    suspend fun getTestById(id: Long): DiagnosticTestEntity? = testDao.getTestById(id)

    suspend fun addTest(test: DiagnosticTestEntity): Long = testDao.insertTest(test)

    suspend fun deleteTest(test: DiagnosticTestEntity) = testDao.deleteTest(test)
}
