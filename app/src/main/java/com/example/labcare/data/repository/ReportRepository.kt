package com.example.labcare.data.repository

import android.content.Context
import com.example.labcare.data.local.dao.ReportDao
import com.example.labcare.data.local.entity.ReportEntity
import com.example.labcare.model.TestParameterValue
import com.example.labcare.utils.DateUtils
import com.example.labcare.utils.PdfGenerator
import kotlinx.coroutines.flow.Flow

class ReportRepository(private val reportDao: ReportDao) {

    fun getReportsForPatient(patientId: Long): Flow<List<ReportEntity>> =
        reportDao.getReportsForPatient(patientId)

    suspend fun getReportByBookingId(bookingId: Long): ReportEntity? =
        reportDao.getReportByBookingId(bookingId)

    suspend fun getReportById(id: Long): ReportEntity? =
        reportDao.getReportById(id)

    fun getAllReports(): Flow<List<ReportEntity>> = reportDao.getAllReports()

    suspend fun createAndAttachReport(
        context: Context,
        bookingId: Long,
        patientId: Long,
        patientName: String,
        testName: String,
        summaryNotes: String,
        findings: String,
        technicianName: String,
        parameters: List<TestParameterValue>? = null,
        customPdfPath: String? = null
    ): ReportEntity {
        val todayIso = DateUtils.getCurrentDateIso()

        val finalPdfPath = if (!customPdfPath.isNullOrBlank()) {
            customPdfPath
        } else {
            val pdfFile = PdfGenerator.generateReportPdf(
                context = context,
                bookingId = bookingId,
                patientName = patientName,
                testName = testName,
                reportDate = todayIso,
                technicianName = technicianName,
                findingsSummary = findings.ifBlank { summaryNotes },
                parameters = parameters
            )
            pdfFile.absolutePath
        }

        val reportEntity = ReportEntity(
            bookingId = bookingId,
            patientId = patientId,
            patientName = patientName,
            testName = testName,
            reportDate = todayIso,
            pdfFilePath = finalPdfPath,
            summaryNotes = summaryNotes,
            testFindings = findings
        )

        val newId = reportDao.insertReport(reportEntity)
        return reportEntity.copy(id = newId)
    }
}
