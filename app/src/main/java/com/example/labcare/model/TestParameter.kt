package com.example.labcare.model

import androidx.compose.ui.graphics.Color

enum class ParameterStatus(val displayName: String, val badgeColor: Color, val textColor: Color) {
    NORMAL("Normal", Color(0xFFDCFCE7), Color(0xFF166534)),
    HIGH("High ▲", Color(0xFFFEE2E2), Color(0xFF991B1B)),
    LOW("Low ▼", Color(0xFFFEF3C7), Color(0xFF92400E))
}

data class TestParameterValue(
    val id: String,
    val name: String,
    val value: String,
    val unit: String,
    val referenceRange: String,
    val minVal: Double? = null,
    val maxVal: Double? = null,
    val status: ParameterStatus = ParameterStatus.NORMAL
) {
    fun withUpdatedValue(newValue: String): TestParameterValue {
        val numVal = newValue.trim().toDoubleOrNull()
        val calculatedStatus = when {
            numVal == null -> ParameterStatus.NORMAL
            minVal != null && numVal < minVal -> ParameterStatus.LOW
            maxVal != null && numVal > maxVal -> ParameterStatus.HIGH
            else -> ParameterStatus.NORMAL
        }
        return copy(value = newValue, status = calculatedStatus)
    }
}

object TestParameterTemplates {

    fun getTemplatesForTest(testName: String): List<TestParameterValue> {
        val lower = testName.lowercase()
        return when {
            lower.contains("blood") || lower.contains("cbc") || lower.contains("hemogram") -> listOf(
                TestParameterValue("p1", "Hemoglobin", "14.2", "g/dL", "13.0 - 17.0", 13.0, 17.0),
                TestParameterValue("p2", "RBC Count", "4.8", "mil/mcL", "4.5 - 5.9", 4.5, 5.9),
                TestParameterValue("p3", "Total Leucocytes (WBC)", "6800", "/mcL", "4000 - 11000", 4000.0, 11000.0),
                TestParameterValue("p4", "Platelet Count", "250000", "/mcL", "150000 - 450000", 150000.0, 450000.0),
                TestParameterValue("p5", "Packed Cell Volume (PCV)", "44.0", "%", "40.0 - 50.0", 40.0, 50.0)
            )
            lower.contains("lipid") || lower.contains("cholesterol") -> listOf(
                TestParameterValue("p1", "Total Cholesterol", "182", "mg/dL", "125 - 200", 125.0, 200.0),
                TestParameterValue("p2", "Triglycerides", "130", "mg/dL", "60 - 150", 60.0, 150.0),
                TestParameterValue("p3", "HDL Cholesterol (Good)", "48", "mg/dL", "40 - 60", 40.0, 60.0),
                TestParameterValue("p4", "LDL Cholesterol (Bad)", "98", "mg/dL", "60 - 100", 60.0, 100.0),
                TestParameterValue("p5", "VLDL Cholesterol", "24", "mg/dL", "10 - 30", 10.0, 30.0)
            )
            lower.contains("thyroid") || lower.contains("t3") || lower.contains("tsh") -> listOf(
                TestParameterValue("p1", "Total Triiodothyronine (T3)", "1.20", "ng/mL", "0.80 - 2.00", 0.80, 2.00),
                TestParameterValue("p2", "Total Thyroxine (T4)", "8.40", "ug/dL", "5.10 - 14.10", 5.10, 14.10),
                TestParameterValue("p3", "Thyroid Stimulating Hormone (TSH)", "2.45", "uIU/mL", "0.40 - 4.50", 0.40, 4.50)
            )
            lower.contains("glucose") || lower.contains("sugar") || lower.contains("diabetes") || lower.contains("hba1c") -> listOf(
                TestParameterValue("p1", "Fasting Blood Glucose", "88", "mg/dL", "70 - 99", 70.0, 99.0),
                TestParameterValue("p2", "HbA1c (Glycated Hemoglobin)", "5.4", "%", "4.0 - 5.6", 4.0, 5.6),
                TestParameterValue("p3", "Estimated Average Glucose", "108", "mg/dL", "80 - 120", 80.0, 120.0)
            )
            lower.contains("liver") || lower.contains("lft") -> listOf(
                TestParameterValue("p1", "Bilirubin Total", "0.8", "mg/dL", "0.2 - 1.2", 0.2, 1.2),
                TestParameterValue("p2", "SGOT / AST", "28", "U/L", "10 - 40", 10.0, 40.0),
                TestParameterValue("p3", "SGPT / ALT", "32", "U/L", "7 - 56", 7.0, 56.0),
                TestParameterValue("p4", "Alkaline Phosphatase (ALP)", "85", "U/L", "44 - 147", 44.0, 147.0)
            )
            lower.contains("kidney") || lower.contains("renal") || lower.contains("kft") -> listOf(
                TestParameterValue("p1", "Blood Urea", "24", "mg/dL", "15 - 40", 15.0, 40.0),
                TestParameterValue("p2", "Serum Creatinine", "0.9", "mg/dL", "0.6 - 1.2", 0.6, 1.2),
                TestParameterValue("p3", "Uric Acid", "4.8", "mg/dL", "3.5 - 7.2", 3.5, 7.2)
            )
            else -> listOf(
                TestParameterValue("p1", "Observed Primary Index", "1.0", "Index", "0.8 - 1.2", 0.8, 1.2),
                TestParameterValue("p2", "Secondary Diagnostic Index", "15", "mg/dL", "10 - 30", 10.0, 30.0),
                TestParameterValue("p3", "Biochemical Calibration Marker", "Pass", "Status", "Pass - Normal")
            )
        }
    }

    fun getBorderlineAlertPreset(testName: String): List<TestParameterValue> {
        val base = getTemplatesForTest(testName)
        return when {
            testName.lowercase().contains("cbc") -> base.map {
                when (it.name) {
                    "Hemoglobin" -> it.withUpdatedValue("9.8") // Low alert
                    "Packed Cell Volume (PCV)" -> it.withUpdatedValue("31.0") // Low alert
                    else -> it
                }
            }
            testName.lowercase().contains("lipid") -> base.map {
                when (it.name) {
                    "Total Cholesterol" -> it.withUpdatedValue("245") // High alert
                    "Triglycerides" -> it.withUpdatedValue("195") // High alert
                    else -> it
                }
            }
            testName.lowercase().contains("thyroid") -> base.map {
                when (it.name) {
                    "Thyroid Stimulating Hormone (TSH)" -> it.withUpdatedValue("7.20") // High alert
                    else -> it
                }
            }
            testName.lowercase().contains("glucose") || testName.lowercase().contains("sugar") -> base.map {
                when (it.name) {
                    "Fasting Blood Glucose" -> it.withUpdatedValue("142") // High alert
                    "HbA1c (Glycated Hemoglobin)" -> it.withUpdatedValue("7.1") // High alert
                    else -> it
                }
            }
            else -> base.mapIndexed { idx, item ->
                if (idx == 0 && item.maxVal != null) item.withUpdatedValue((item.maxVal + 15.0).toString()) else item
            }
        }
    }
}
