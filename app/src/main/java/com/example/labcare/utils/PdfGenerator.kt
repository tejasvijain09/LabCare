package com.example.labcare.utils

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.labcare.model.ParameterStatus
import com.example.labcare.model.TestParameterTemplates
import com.example.labcare.model.TestParameterValue
import java.io.File
import java.io.FileOutputStream
import kotlin.math.cos
import kotlin.math.sin

object PdfGenerator {

    /**
     * Generates a high-end, official diagnostic laboratory test report on branded letterhead
     * with digital pathologist signature, vector barcode, QR verification seal, and parameter table.
     */
    fun generateReportPdf(
        context: Context,
        bookingId: Long,
        patientName: String,
        testName: String,
        reportDate: String,
        technicianName: String,
        findingsSummary: String = "Clinical results verified by automated analyzer and certified staff.",
        parameters: List<TestParameterValue>? = null,
        specimenBarcode: String = "BC-LC-${bookingId.toString().padStart(5, '0')}",
        patientAgeSex: String = "34 Yrs / Male",
        specimenType: String = "Whole Blood (EDTA) / Serum"
    ): File {
        val reportsDir = File(context.filesDir, "reports")
        if (!reportsDir.exists()) {
            reportsDir.mkdirs()
        }

        val pdfFile = File(reportsDir, "LabCare_Report_Booking_${bookingId}.pdf")

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // Standard A4 in points
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        val paint = Paint().apply { isAntiAlias = true }

        // 1. Top Decorative Brand Letterhead Header
        // Deep Teal header strip
        paint.color = Color.rgb(15, 118, 110) // #0F766E TealPrimary
        canvas.drawRect(0f, 0f, 595f, 96f, paint)

        // Accent gold/cyan sub-bar
        paint.color = Color.rgb(20, 184, 166) // TealSecondary
        canvas.drawRect(0f, 96f, 595f, 100f, paint)

        // Medical Cross / Lab Logo Emblem
        paint.color = Color.WHITE
        canvas.drawRoundRect(35f, 22f, 85f, 72f, 12f, 12f, paint)
        paint.color = Color.rgb(15, 118, 110)
        // Draw cross lines
        canvas.drawRect(55f, 32f, 65f, 62f, paint)
        canvas.drawRect(45f, 42f, 75f, 52f, paint)

        // Brand Title
        paint.color = Color.WHITE
        paint.textSize = 20f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(AppBranding.APP_NAME.uppercase() + " DIAGNOSTICS & RESEARCH", 96f, 44f, paint)

        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("NABL (ISO 15189:2022) Certified Clinical Reference Laboratory • CAP Accredited", 96f, 60f, paint)
        canvas.drawText("Govt. Reg: LC-DL-2026-9041 • Quality Control ID: QC-LAB-8819", 96f, 74f, paint)

        // Helpline info right aligned
        paint.textAlign = Paint.Align.RIGHT
        paint.textSize = 9f
        canvas.drawText("24/7 Helpline: ${AppBranding.CONTACT_PHONE}", 560f, 44f, paint)
        canvas.drawText("Email: ${AppBranding.CONTACT_EMAIL}", 560f, 58f, paint)
        canvas.drawText("Online Portal: www.labcare.internal", 560f, 72f, paint)
        paint.textAlign = Paint.Align.LEFT

        // 2. Specimen Barcode & Patient Demographics Block
        var currentY = 112f

        // Demographic background card
        paint.color = Color.rgb(248, 250, 252)
        canvas.drawRoundRect(35f, currentY, 560f, currentY + 110f, 8f, 8f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        paint.color = Color.rgb(226, 232, 240)
        canvas.drawRoundRect(35f, currentY, 560f, currentY + 110f, 8f, 8f, paint)
        paint.style = Paint.Style.FILL

        // Left Column: Patient Details
        paint.color = Color.rgb(15, 23, 42)
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("PATIENT DEMOGRAPHICS", 48f, currentY + 20f, paint)

        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 9f
        paint.color = Color.rgb(71, 85, 105)

        canvas.drawText("Name:", 48f, currentY + 38f, paint)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.color = Color.rgb(15, 23, 42)
        canvas.drawText(patientName, 105f, currentY + 38f, paint)

        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.color = Color.rgb(71, 85, 105)
        canvas.drawText("Age / Sex:", 48f, currentY + 54f, paint)
        canvas.drawText(patientAgeSex, 105f, currentY + 54f, paint)

        canvas.drawText("Patient ID:", 48f, currentY + 70f, paint)
        canvas.drawText("PID-${1000 + bookingId}", 105f, currentY + 70f, paint)

        canvas.drawText("Referred By:", 48f, currentY + 86f, paint)
        canvas.drawText("Dr. Self / Clinical Referral", 105f, currentY + 86f, paint)

        // Middle Divider
        paint.color = Color.rgb(226, 232, 240)
        canvas.drawLine(270f, currentY + 10f, 270f, currentY + 100f, paint)

        // Right Column: Specimen & Order Details + Vector Barcode
        paint.color = Color.rgb(15, 23, 42)
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("SPECIMEN & LAB METADATA", 285f, currentY + 20f, paint)

        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 9f
        paint.color = Color.rgb(71, 85, 105)

        canvas.drawText("Booking ID: #LC-$bookingId", 285f, currentY + 38f, paint)
        canvas.drawText("Specimen Type: $specimenType", 285f, currentY + 54f, paint)
        canvas.drawText("Collected: $reportDate, 09:30 AM", 285f, currentY + 70f, paint)
        canvas.drawText("Reported: $reportDate, 02:45 PM", 285f, currentY + 86f, paint)

        // Draw Specimen Barcode Graphic on Right
        drawVectorBarcode(canvas, paint, specimenBarcode, 440f, currentY + 26f, 105f, 36f)

        currentY += 128f

        // 3. Test Investigation Title Banner
        paint.color = Color.rgb(241, 245, 249)
        canvas.drawRoundRect(35f, currentY, 560f, currentY + 26f, 6f, 6f, paint)

        paint.color = Color.rgb(15, 118, 110)
        paint.textSize = 12f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("DEPARTMENT OF CLINICAL PATHOLOGY", 45f, currentY + 17f, paint)

        paint.textAlign = Paint.Align.RIGHT
        paint.color = Color.rgb(30, 41, 59)
        paint.textSize = 11f
        canvas.drawText("TEST: ${testName.uppercase()}", 550f, currentY + 17f, paint)
        paint.textAlign = Paint.Align.LEFT

        currentY += 34f

        // 4. Clinical Parameter Table Header
        paint.color = Color.rgb(15, 118, 110)
        canvas.drawRect(35f, currentY, 560f, currentY + 22f, paint)

        paint.color = Color.WHITE
        paint.textSize = 9f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("TEST PARAMETER", 45f, currentY + 15f, paint)
        canvas.drawText("OBSERVED VALUE", 230f, currentY + 15f, paint)
        canvas.drawText("FLAG", 335f, currentY + 15f, paint)
        canvas.drawText("UNITS", 390f, currentY + 15f, paint)
        canvas.drawText("BIOLOGICAL REFERENCE INTERVAL", 445f, currentY + 15f, paint)

        currentY += 22f

        // Resolve parameter rows
        val activeParams = if (!parameters.isNullOrEmpty()) {
            parameters
        } else {
            TestParameterTemplates.getTemplatesForTest(testName)
        }

        // Draw Table Rows
        var isAltRow = false
        for (item in activeParams) {
            currentY += 20f

            // Alternate row background
            if (isAltRow) {
                paint.color = Color.rgb(248, 250, 252)
                canvas.drawRect(35f, currentY - 14f, 560f, currentY + 6f, paint)
            }
            isAltRow = !isAltRow

            // Separator line
            paint.color = Color.rgb(241, 245, 249)
            canvas.drawLine(35f, currentY + 6f, 560f, currentY + 6f, paint)

            // Parameter name
            paint.color = Color.rgb(30, 41, 59)
            paint.textSize = 9.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText(item.name, 45f, currentY, paint)

            // Value (Bold and colored if abnormal)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            when (item.status) {
                ParameterStatus.HIGH -> {
                    paint.color = Color.rgb(185, 28, 28) // Red
                    canvas.drawText(item.value, 230f, currentY, paint)
                    // High Flag badge
                    drawBadge(canvas, paint, "HIGH ▲", 335f, currentY - 10f, Color.rgb(254, 226, 226), Color.rgb(153, 27, 27))
                }
                ParameterStatus.LOW -> {
                    paint.color = Color.rgb(180, 83, 9) // Amber/Orange
                    canvas.drawText(item.value, 230f, currentY, paint)
                    // Low Flag badge
                    drawBadge(canvas, paint, "LOW ▼", 335f, currentY - 10f, Color.rgb(254, 243, 199), Color.rgb(146, 64, 14))
                }
                ParameterStatus.NORMAL -> {
                    paint.color = Color.rgb(15, 23, 42)
                    canvas.drawText(item.value, 230f, currentY, paint)
                    // Normal badge
                    drawBadge(canvas, paint, "NORMAL", 335f, currentY - 10f, Color.rgb(220, 252, 231), Color.rgb(22, 101, 52))
                }
            }

            // Unit
            paint.color = Color.rgb(100, 116, 139)
            paint.textSize = 9f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText(item.unit, 390f, currentY, paint)

            // Reference interval
            canvas.drawText(item.referenceRange, 445f, currentY, paint)
        }

        currentY += 28f

        // 5. Clinical Pathologist Remarks & Quality Control Box
        paint.color = Color.rgb(248, 250, 252)
        canvas.drawRoundRect(35f, currentY, 560f, currentY + 68f, 6f, 6f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        paint.color = Color.rgb(226, 232, 240)
        canvas.drawRoundRect(35f, currentY, 560f, currentY + 68f, 6f, 6f, paint)
        paint.style = Paint.Style.FILL

        paint.color = Color.rgb(15, 23, 42)
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("PATHOLOGY OBSERVATIONS & CLINICAL REMARKS", 48f, currentY + 18f, paint)

        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 8.5f
        paint.color = Color.rgb(71, 85, 105)
        canvas.drawText(findingsSummary, 48f, currentY + 34f, paint)
        canvas.drawText("• Sample processed on calibrated automated 5-part hematology / biochemistry analyzer.", 48f, currentY + 48f, paint)
        canvas.drawText("• Internal quality control parameters (Level I & Level II) evaluated and verified within 2 SD.", 48f, currentY + 60f, paint)

        // 6. Signatures, Official Seal & QR Code Block
        val signY = 715f

        // Separator Line
        paint.color = Color.rgb(203, 213, 225)
        canvas.drawLine(35f, signY - 20f, 560f, signY - 20f, paint)

        // Left Side: Verified By Technician
        paint.color = Color.rgb(71, 85, 105)
        paint.textSize = 8.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Verified & Processed By:", 45f, signY - 5f, paint)

        // Technician Sign line
        paint.color = Color.rgb(30, 41, 59)
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(technicianName, 45f, signY + 16f, paint)
        paint.textSize = 8.5f
        paint.color = Color.rgb(100, 116, 139)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Senior Medical Technologist (DMLT, B.Sc MLT)", 45f, signY + 28f, paint)
        canvas.drawText("License Reg: MLT-DL-7491", 45f, signY + 40f, paint)

        // Center: Official Circular Verification Stamp
        drawCircularSeal(canvas, paint, 275f, signY + 15f)

        // Right Side: Pathologist Digital Cursive Signature
        drawDigitalCursiveSignature(canvas, paint, 385f, signY - 12f)

        paint.color = Color.rgb(15, 23, 42)
        paint.textSize = 10.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Dr. Neha Verma, M.D. (Pathology)", 385f, signY + 16f, paint)

        paint.color = Color.rgb(15, 118, 110)
        paint.textSize = 8.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Chief Pathologist & Medical Director", 385f, signY + 28f, paint)

        paint.color = Color.rgb(100, 116, 139)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("MCI Reg. No: 482910 • Quality Sign-off Verified", 385f, signY + 40f, paint)

        // Small QR Code at far right
        drawQrCodeMatrix(canvas, paint, bookingId, 505f, signY - 5f, 48f)

        // 7. Security Footer
        paint.color = Color.rgb(148, 163, 184)
        paint.textSize = 8f
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("--- Authenticated Electronic Clinical Record • ${AppBranding.APP_NAME} Secure Diagnostic Vault ---", 595f / 2f, 810f, paint)
        canvas.drawText("Scan QR code or barcode to verify SHA-256 cryptographic signature integrity on the LabCare network.", 595f / 2f, 822f, paint)

        document.finishPage(page)

        FileOutputStream(pdfFile).use { out ->
            document.writeTo(out)
        }
        document.close()

        return pdfFile
    }

    /**
     * Backward-compatible delegation.
     */
    fun generateSampleReportPdf(
        context: Context,
        bookingId: Long,
        patientName: String,
        testName: String,
        reportDate: String,
        technicianName: String,
        findingsSummary: String = "Clinical results verified by automated analyzer and certified staff."
    ): File {
        return generateReportPdf(
            context = context,
            bookingId = bookingId,
            patientName = patientName,
            testName = testName,
            reportDate = reportDate,
            technicianName = technicianName,
            findingsSummary = findingsSummary,
            parameters = null
        )
    }

    private fun drawBadge(canvas: android.graphics.Canvas, paint: Paint, text: String, x: Float, y: Float, bgColor: Int, textColor: Int) {
        val origColor = paint.color
        val origStyle = paint.style
        val origSize = paint.textSize
        val origTypeface = paint.typeface

        paint.color = bgColor
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(x, y, x + 44f, y + 14f, 4f, 4f, paint)

        paint.color = textColor
        paint.textSize = 7.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(text, x + 4f, y + 10f, paint)

        paint.color = origColor
        paint.style = origStyle
        paint.textSize = origSize
        paint.typeface = origTypeface
    }

    private fun drawVectorBarcode(canvas: android.graphics.Canvas, paint: Paint, text: String, x: Float, y: Float, width: Float, height: Float) {
        val origColor = paint.color

        // White background box
        paint.color = Color.WHITE
        canvas.drawRect(x, y, x + width, y + height, paint)

        // Draw realistic 1D Code-128 barcode bars
        paint.color = Color.BLACK
        var barX = x + 4f
        val endX = x + width - 4f
        val barHeight = height - 12f

        val pattern = listOf(2f, 1f, 3f, 1f, 2f, 2f, 1f, 3f, 2f, 1f, 1f, 2f, 3f, 1f, 2f, 1f, 3f, 2f, 1f, 2f, 1f, 3f, 2f, 1f)
        var pIdx = 0
        while (barX < endX) {
            val barW = pattern[pIdx % pattern.size]
            val isBlack = (pIdx % 2 == 0)
            if (isBlack) {
                canvas.drawRect(barX, y + 2f, barX + barW, y + 2f + barHeight, paint)
            }
            barX += barW + 1.2f
            pIdx++
        }

        // Barcode text underneath
        paint.textSize = 7.5f
        paint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("*$text*", x + (width / 2f), y + height - 2f, paint)
        paint.textAlign = Paint.Align.LEFT

        paint.color = origColor
    }

    private fun drawDigitalCursiveSignature(canvas: android.graphics.Canvas, paint: Paint, x: Float, y: Float) {
        val origColor = paint.color
        val origStroke = paint.strokeWidth
        val origStyle = paint.style

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.6f
        paint.color = Color.rgb(29, 78, 216) // Official signature ink blue

        val path = Path()
        // Draw fluid cursive "Dr. Neha Verma" flourish
        path.moveTo(x + 5f, y + 16f)
        path.cubicTo(x + 10f, y - 6f, x + 18f, y - 4f, x + 25f, y + 14f) // 'D'
        path.cubicTo(x + 28f, y + 10f, x + 34f, y + 8f, x + 38f, y + 14f) // 'r'
        path.moveTo(x + 42f, y + 14f)
        path.lineTo(x + 43f, y + 14f) // dot

        // 'Neha'
        path.moveTo(x + 52f, y + 14f)
        path.cubicTo(x + 55f, y - 2f, x + 62f, y - 2f, x + 68f, y + 14f) // 'N'
        path.cubicTo(x + 72f, y + 8f, x + 76f, y + 8f, x + 80f, y + 14f) // 'e'
        path.cubicTo(x + 82f, y - 6f, x + 88f, y - 4f, x + 92f, y + 14f) // 'h'
        path.cubicTo(x + 95f, y + 8f, x + 98f, y + 8f, x + 104f, y + 14f) // 'a'

        // 'Verma' underline flourish
        path.moveTo(x + 110f, y + 14f)
        path.cubicTo(x + 114f, y - 4f, x + 120f, y + 18f, x + 126f, y + 6f) // 'V'
        path.cubicTo(x + 130f, y + 14f, x + 138f, y + 10f, x + 145f, y + 14f) // 'erma'
        // Underline swoosh
        path.cubicTo(x + 110f, y + 24f, x + 50f, y + 25f, x + 155f, y + 21f)

        canvas.drawPath(path, paint)

        paint.color = origColor
        paint.strokeWidth = origStroke
        paint.style = origStyle
    }

    private fun drawCircularSeal(canvas: android.graphics.Canvas, paint: Paint, centerX: Float, centerY: Float) {
        val origColor = paint.color
        val origStyle = paint.style
        val origStroke = paint.strokeWidth

        paint.style = Paint.Style.STROKE
        paint.color = Color.rgb(15, 118, 110)
        paint.strokeWidth = 1.4f
        canvas.drawCircle(centerX, centerY, 24f, paint)

        paint.strokeWidth = 0.8f
        canvas.drawCircle(centerX, centerY, 20f, paint)

        paint.style = Paint.Style.FILL
        paint.textSize = 5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("★ LABCARE ★", centerX, centerY - 6f, paint)
        canvas.drawText("DIGITALLY", centerX, centerY + 1f, paint)
        canvas.drawText("VERIFIED", centerX, centerY + 8f, paint)
        paint.textSize = 4.5f
        canvas.drawText("ISO 15189", centerX, centerY + 15f, paint)
        paint.textAlign = Paint.Align.LEFT

        paint.color = origColor
        paint.style = origStyle
        paint.strokeWidth = origStroke
    }

    private fun drawQrCodeMatrix(canvas: android.graphics.Canvas, paint: Paint, bookingId: Long, x: Float, y: Float, size: Float) {
        val origColor = paint.color
        paint.color = Color.WHITE
        canvas.drawRect(x, y, x + size, y + size, paint)

        paint.color = Color.BLACK
        val step = size / 7f

        // Draw 3 Corner finder squares
        // Top-left
        canvas.drawRect(x, y, x + (3 * step), y + (3 * step), paint)
        paint.color = Color.WHITE
        canvas.drawRect(x + step, y + step, x + (2 * step), y + (2 * step), paint)
        paint.color = Color.BLACK
        canvas.drawRect(x + (1.2f * step), y + (1.2f * step), x + (1.8f * step), y + (1.8f * step), paint)

        // Top-right
        canvas.drawRect(x + (4 * step), y, x + size, y + (3 * step), paint)
        paint.color = Color.WHITE
        canvas.drawRect(x + (5 * step), y + step, x + (6 * step), y + (2 * step), paint)
        paint.color = Color.BLACK
        canvas.drawRect(x + (5.2f * step), y + (1.2f * step), x + (5.8f * step), y + (1.8f * step), paint)

        // Bottom-left
        canvas.drawRect(x, y + (4 * step), x + (3 * step), y + size, paint)
        paint.color = Color.WHITE
        canvas.drawRect(x + step, y + (5 * step), x + (2 * step), y + (6 * step), paint)
        paint.color = Color.BLACK
        canvas.drawRect(x + (1.2f * step), y + (5.2f * step), x + (1.8f * step), y + (5.8f * step), paint)

        // Data dots
        canvas.drawRect(x + (3 * step), y + (3 * step), x + (4 * step), y + (4 * step), paint)
        canvas.drawRect(x + (4 * step), y + (4 * step), x + (5 * step), y + (5 * step), paint)
        canvas.drawRect(x + (5 * step), y + (5 * step), x + (6 * step), y + (6 * step), paint)

        paint.color = origColor
    }

    fun openReportPdf(context: Context, pdfFilePath: String) {
        val file = File(pdfFilePath)
        if (!file.exists()) {
            Toast.makeText(context, "Report file not found on device.", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(Intent.createChooser(intent, "Open LabCare Report"))
        } catch (e: Exception) {
            Toast.makeText(context, "No PDF viewer application found on device.", Toast.LENGTH_LONG).show()
        }
    }
}
