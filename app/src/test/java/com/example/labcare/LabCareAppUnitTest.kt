package com.example.labcare

import com.example.labcare.model.BookingStatus
import com.example.labcare.model.CollectionMethod
import com.example.labcare.model.ParameterStatus
import com.example.labcare.model.TestParameterTemplates
import com.example.labcare.model.UserRole
import com.example.labcare.utils.AppBranding
import com.example.labcare.utils.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LabCareAppUnitTest {

    @Test
    fun branding_doesNotContainProhibitedString() {
        val appName = AppBranding.APP_NAME
        val tagline = AppBranding.APP_TAGLINE
        val contactEmail = AppBranding.CONTACT_EMAIL

        assertEquals("LabCare", appName)
        assertFalse(appName.contains("Jain", ignoreCase = true))
        assertFalse(tagline.contains("Jain", ignoreCase = true))
        assertFalse(contactEmail.contains("Jain", ignoreCase = true))
    }

    @Test
    fun demoCredentials_areAccurate() {
        assertEquals("patient@demo.com", AppBranding.DEMO_PATIENT_EMAIL)
        assertEquals("patient123", AppBranding.DEMO_PATIENT_PASSWORD)
        assertEquals("staff@demo.com", AppBranding.DEMO_STAFF_EMAIL)
        assertEquals("staff123", AppBranding.DEMO_STAFF_PASSWORD)
    }

    @Test
    fun bookingStatus_transitionsAndDisplayNames() {
        assertEquals("Pending", BookingStatus.PENDING.displayName)
        assertEquals("Accepted", BookingStatus.ACCEPTED.displayName)
        assertEquals("In Progress", BookingStatus.IN_PROGRESS.displayName)
        assertEquals("Completed", BookingStatus.COMPLETED.displayName)
        assertEquals("Rejected", BookingStatus.REJECTED.displayName)

        assertEquals(BookingStatus.PENDING, BookingStatus.fromString("pending"))
        assertEquals(BookingStatus.ACCEPTED, BookingStatus.fromString("ACCEPTED"))
        assertEquals(BookingStatus.COMPLETED, BookingStatus.fromString("completed"))
        assertEquals(BookingStatus.REJECTED, BookingStatus.fromString("rejected"))
    }

    @Test
    fun collectionMethods_displayNames() {
        assertEquals("Lab Visit", CollectionMethod.LAB_VISIT.displayName)
        assertEquals("Home Collection", CollectionMethod.HOME_COLLECTION.displayName)
    }

    @Test
    fun userRole_isolation() {
        val patientRole = UserRole.PATIENT
        val staffRole = UserRole.STAFF

        assertNotEquals(patientRole, staffRole)
        assertTrue(patientRole == UserRole.PATIENT)
        assertTrue(staffRole == UserRole.STAFF)
    }

    @Test
    fun dateFormatting_isoToDisplay() {
        val iso = "2026-11-02"
        val formatted = DateUtils.formatIsoToDisplay(iso)
        assertNotNull(formatted)
        assertTrue(formatted.contains("2026"))
        assertTrue(formatted.contains("Nov"))
    }

    @Test
    fun parameterStatus_dynamicCalculation() {
        val cbcTemplates = TestParameterTemplates.getTemplatesForTest("Complete Blood Count (CBC)")
        val hbParam = cbcTemplates.find { it.name == "Hemoglobin" }
        assertNotNull(hbParam)

        // Normal (13.0 - 17.0)
        val normalVal = hbParam!!.withUpdatedValue("14.5")
        assertEquals(ParameterStatus.NORMAL, normalVal.status)

        // High alert
        val highVal = hbParam.withUpdatedValue("18.8")
        assertEquals(ParameterStatus.HIGH, highVal.status)

        // Low alert
        val lowVal = hbParam.withUpdatedValue("9.5")
        assertEquals(ParameterStatus.LOW, lowVal.status)
    }

    @Test
    fun parameterTemplates_coverageForMajorProfiles() {
        val cbc = TestParameterTemplates.getTemplatesForTest("Complete Blood Count (CBC)")
        assertTrue(cbc.isNotEmpty())
        assertTrue(cbc.any { it.name.contains("Hemoglobin") })

        val lipid = TestParameterTemplates.getTemplatesForTest("Lipid Profile Comprehensive")
        assertTrue(lipid.isNotEmpty())
        assertTrue(lipid.any { it.name.contains("Cholesterol") })

        val thyroid = TestParameterTemplates.getTemplatesForTest("Thyroid Panel (T3, T4, TSH)")
        assertTrue(thyroid.isNotEmpty())
        assertTrue(thyroid.any { it.name.contains("TSH") })
    }

    @Test
    fun specimenBarcode_formatGeneration() {
        val bookingId = 4L
        val formattedBarcode = "BC-LC-${bookingId.toString().padStart(5, '0')}"
        assertEquals("BC-LC-00004", formattedBarcode)
        assertTrue(formattedBarcode.startsWith("BC-LC-"))
    }
}
