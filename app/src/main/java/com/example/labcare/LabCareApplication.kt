package com.example.labcare

import android.app.Application
import com.example.labcare.data.local.LabCareDatabase
import com.example.labcare.data.repository.AuthRepository
import com.example.labcare.data.repository.BookingRepository
import com.example.labcare.data.repository.DiagnosticTestRepository
import com.example.labcare.data.repository.ReportRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class LabCareApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val database by lazy {
        LabCareDatabase.getDatabase(this, applicationScope)
    }

    val authRepository by lazy {
        AuthRepository(database.userDao())
    }

    val testRepository by lazy {
        DiagnosticTestRepository(database.diagnosticTestDao())
    }

    val bookingRepository by lazy {
        BookingRepository(database.bookingDao())
    }

    val reportRepository by lazy {
        ReportRepository(database.reportDao())
    }

    override fun onCreate() {
        super.onCreate()
        // Ensure database demo data is populated on app startup
        applicationScope.launch(Dispatchers.IO) {
            LabCareDatabase.populateInitialDemoData(this@LabCareApplication, database)
        }
    }
}
