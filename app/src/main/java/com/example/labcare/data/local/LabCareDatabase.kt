package com.example.labcare.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.labcare.data.local.dao.BookingDao
import com.example.labcare.data.local.dao.DiagnosticTestDao
import com.example.labcare.data.local.dao.ReportDao
import com.example.labcare.data.local.dao.UserDao
import com.example.labcare.data.local.entity.BookingEntity
import com.example.labcare.data.local.entity.DiagnosticTestEntity
import com.example.labcare.data.local.entity.ReportEntity
import com.example.labcare.data.local.entity.UserEntity
import com.example.labcare.model.BookingStatus
import com.example.labcare.model.CollectionMethod
import com.example.labcare.model.UserRole
import com.example.labcare.utils.AppBranding
import com.example.labcare.utils.PdfGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Database(
    entities = [
        UserEntity::class,
        DiagnosticTestEntity::class,
        BookingEntity::class,
        ReportEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class LabCareDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun diagnosticTestDao(): DiagnosticTestDao
    abstract fun bookingDao(): BookingDao
    abstract fun reportDao(): ReportDao

    companion object {
        @Volatile
        private var INSTANCE: LabCareDatabase? = null
        private val seedMutex = Mutex()

        fun getDatabase(context: Context, scope: CoroutineScope): LabCareDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LabCareDatabase::class.java,
                    "labcare_mvp_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun populateInitialDemoData(context: Context, db: LabCareDatabase) {
            seedMutex.withLock {
                val userDao = db.userDao()
                val testDao = db.diagnosticTestDao()
                val bookingDao = db.bookingDao()
                val reportDao = db.reportDao()

                var patientUser = userDao.getUserByEmail(AppBranding.DEMO_PATIENT_EMAIL)
                val patientId = if (patientUser == null) {
                    val newPatient = UserEntity(
                        fullName = AppBranding.DEMO_PATIENT_NAME,
                        email = AppBranding.DEMO_PATIENT_EMAIL,
                        phone = AppBranding.DEMO_PATIENT_PHONE,
                        password = AppBranding.DEMO_PATIENT_PASSWORD,
                        role = UserRole.PATIENT
                    )
                    userDao.insertUser(newPatient)
                } else {
                    patientUser.id
                }

                if (userDao.getUserByEmail(AppBranding.DEMO_STAFF_EMAIL) == null) {
                    val staffUser = UserEntity(
                        fullName = AppBranding.DEMO_STAFF_NAME,
                        email = AppBranding.DEMO_STAFF_EMAIL,
                        phone = AppBranding.DEMO_STAFF_PHONE,
                        password = AppBranding.DEMO_STAFF_PASSWORD,
                        role = UserRole.STAFF
                    )
                    userDao.insertUser(staffUser)
                }

                if (testDao.getTestCount() == 0) {
                    // 2. Seed Diagnostic Tests
                    val demoTests = listOf(
                    DiagnosticTestEntity(
                        name = "Complete Blood Count (CBC)",
                        code = "CBC-001",
                        category = "Blood Tests",
                        description = "Evaluates overall health and detects a wide range of disorders, including anemia and infection.",
                        demoPrice = 350.0,
                        turnaroundTimeHours = 12,
                        fastingRequired = false,
                        sampleType = "Whole Blood EDTA"
                    ),
                    DiagnosticTestEntity(
                        name = "Lipid Profile Comprehensive",
                        code = "LIPID-002",
                        category = "Heart Health",
                        description = "Measures cholesterol levels (HDL, LDL, VLDL) and triglycerides for cardiovascular risk assessment.",
                        demoPrice = 650.0,
                        turnaroundTimeHours = 24,
                        fastingRequired = true,
                        sampleType = "Serum"
                    ),
                    DiagnosticTestEntity(
                        name = "Thyroid Panel (T3, T4, TSH)",
                        code = "THY-003",
                        category = "Hormones",
                        description = "Assesses thyroid gland function and screens for hyperthyroidism and hypothyroidism.",
                        demoPrice = 520.0,
                        turnaroundTimeHours = 24,
                        fastingRequired = false,
                        sampleType = "Serum"
                    ),
                    DiagnosticTestEntity(
                        name = "Liver Function Test (LFT)",
                        code = "LFT-004",
                        category = "Organ Function",
                        description = "Evaluates proteins, liver enzymes, and bilirubin to determine hepatic health.",
                        demoPrice = 550.0,
                        turnaroundTimeHours = 18,
                        fastingRequired = false,
                        sampleType = "Serum"
                    ),
                    DiagnosticTestEntity(
                        name = "Renal Function Test (KFT / RFT)",
                        code = "KFT-005",
                        category = "Organ Function",
                        description = "Evaluates kidney function by measuring blood urea nitrogen (BUN), serum creatinine, and electrolytes.",
                        demoPrice = 500.0,
                        turnaroundTimeHours = 18,
                        fastingRequired = false,
                        sampleType = "Serum"
                    ),
                    DiagnosticTestEntity(
                        name = "Fasting Blood Sugar (FBS)",
                        code = "GLU-006",
                        category = "Diabetes",
                        description = "Tests glucose concentration in plasma after an overnight fast (8-10 hours).",
                        demoPrice = 120.0,
                        turnaroundTimeHours = 6,
                        fastingRequired = true,
                        sampleType = "Fluoride Plasma"
                    ),
                    DiagnosticTestEntity(
                        name = "HbA1c Glycated Hemoglobin",
                        code = "HBA1C-007",
                        category = "Diabetes",
                        description = "Provides an average measure of blood sugar levels over the past 2-3 months.",
                        demoPrice = 450.0,
                        turnaroundTimeHours = 12,
                        fastingRequired = false,
                        sampleType = "Whole Blood EDTA"
                    ),
                    DiagnosticTestEntity(
                        name = "Vitamin D (25-OH) & B12 Combo",
                        code = "VIT-008",
                        category = "Wellness & Nutrition",
                        description = "Screening for micronutrient deficiencies affecting energy, immune function, and bone density.",
                        demoPrice = 1100.0,
                        turnaroundTimeHours = 24,
                        fastingRequired = false,
                        sampleType = "Serum"
                    ),
                    DiagnosticTestEntity(
                        name = "Urine Routine & Microscopic",
                        code = "URI-009",
                        category = "Routine Screening",
                        description = "Physical, chemical, and microscopic examination of urine for metabolic and renal conditions.",
                        demoPrice = 180.0,
                        turnaroundTimeHours = 8,
                        fastingRequired = false,
                        sampleType = "Midstream Urine"
                    ),
                    DiagnosticTestEntity(
                        name = "Dengue NS1 Antigen & Ab",
                        code = "DEN-010",
                        category = "Infectious Diseases",
                        description = "Rapid qualitative detection of dengue virus NS1 antigen and IgG/IgM antibodies.",
                        demoPrice = 850.0,
                        turnaroundTimeHours = 6,
                        fastingRequired = false,
                        sampleType = "Serum"
                    )
                )
                testDao.insertAll(demoTests)

                // 3. Seed Sample Bookings
                // Booking 1: Completed with a sample generated PDF report
                val booking1 = BookingEntity(
                    patientId = patientId,
                    patientName = AppBranding.DEMO_PATIENT_NAME,
                    patientPhone = AppBranding.DEMO_PATIENT_PHONE,
                    testId = 1,
                    testName = "Complete Blood Count (CBC)",
                    demoPrice = 350.0,
                    bookingDate = "2026-10-28",
                    bookingTime = "09:00 AM",
                    collectionMethod = CollectionMethod.LAB_VISIT,
                    status = BookingStatus.COMPLETED,
                    notes = "Annual health checkup request.",
                    createdAt = System.currentTimeMillis() - 86400000L * 5
                )
                val bookingId1 = bookingDao.insertBooking(booking1)

                // Generate a sample PDF file for this completed report
                val pdfFile1 = PdfGenerator.generateSampleReportPdf(
                    context = context,
                    bookingId = bookingId1,
                    patientName = AppBranding.DEMO_PATIENT_NAME,
                    testName = "Complete Blood Count (CBC)",
                    reportDate = "2026-10-28",
                    technicianName = AppBranding.DEMO_STAFF_NAME
                )

                val report1 = ReportEntity(
                    bookingId = bookingId1,
                    patientId = patientId,
                    patientName = AppBranding.DEMO_PATIENT_NAME,
                    testName = "Complete Blood Count (CBC)",
                    reportDate = "2026-10-28",
                    pdfFilePath = pdfFile1.absolutePath,
                    summaryNotes = "Hemoglobin 14.2 g/dL (Normal). Platelet count 250,000 /mcL (Normal). White blood cell count within reference range.",
                    testFindings = "Normal Complete Blood Count report. No abnormalities detected."
                )
                reportDao.insertReport(report1)

                // Booking 2: Accepted / In Progress
                val booking2 = BookingEntity(
                    patientId = patientId,
                    patientName = AppBranding.DEMO_PATIENT_NAME,
                    patientPhone = AppBranding.DEMO_PATIENT_PHONE,
                    testId = 2,
                    testName = "Lipid Profile Comprehensive",
                    demoPrice = 650.0,
                    bookingDate = "2026-11-04",
                    bookingTime = "08:30 AM",
                    collectionMethod = CollectionMethod.HOME_COLLECTION,
                    status = BookingStatus.ACCEPTED,
                    address = "Flat 402, Green Meadows Apartments, Demo Road",
                    notes = "Phlebotomist assigned for morning home visit.",
                    createdAt = System.currentTimeMillis() - 86400000L * 1
                )
                bookingDao.insertBooking(booking2)

                // Booking 3: Pending request for staff management queue
                val booking3 = BookingEntity(
                    patientId = patientId,
                    patientName = AppBranding.DEMO_PATIENT_NAME,
                    patientPhone = AppBranding.DEMO_PATIENT_PHONE,
                    testId = 3,
                    testName = "Thyroid Panel (T3, T4, TSH)",
                    demoPrice = 520.0,
                    bookingDate = "2026-11-06",
                    bookingTime = "10:15 AM",
                    collectionMethod = CollectionMethod.LAB_VISIT,
                    status = BookingStatus.PENDING,
                    notes = "Patient requested morning appointment.",
                    createdAt = System.currentTimeMillis() - 3600000L * 3
                )
                bookingDao.insertBooking(booking3)
            }
        }
    }
}
}
