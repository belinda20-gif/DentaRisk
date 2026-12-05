package com.example.dentarisk.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.dentarisk.data.model.AssessmentResult
import com.example.dentarisk.data.model.DentalImage
import com.example.dentarisk.data.model.Patient
import com.example.dentarisk.data.model.QuestionnaireResponse
import java.io.File
import java.io.FileOutputStream

object PdfReportGenerator {

    fun generatePdfReport(
        context: Context,
        patient: Patient,
        assessment: AssessmentResult,
        images: List<DentalImage>,
        questionnaire: QuestionnaireResponse
    ): File? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 page dimensions
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val paint = Paint()
        val titlePaint = Paint()

        // 1. Header background bar
        paint.color = Color.parseColor("#0F172A") // Medical Navy Dark
        canvas.drawRect(0f, 0f, 595f, 90f, paint)

        // Accent line below header
        paint.color = Color.parseColor("#06B6D4") // Teal accent
        canvas.drawRect(0f, 87f, 595f, 90f, paint)

        // Title: DentaRisk
        titlePaint.color = Color.WHITE
        titlePaint.textSize = 24f
        titlePaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("DentaRisk Medical AI Report", 30f, 42f, titlePaint)

        // Subtitle
        titlePaint.textSize = 12f
        titlePaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        titlePaint.color = Color.parseColor("#94A3B8")
        canvas.drawText("Smarter Insights. Healthier Smiles. • Research Decision-Support System", 30f, 65f, titlePaint)

        var y = 120f

        // 2. Patient Demographics & Assessment Overview Box
        paint.color = Color.parseColor("#F1F5F9")
        canvas.drawRoundRect(30f, y, 565f, y + 80f, 8f, 8f, paint)

        val textPaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val subTextPaint = Paint().apply {
            color = Color.parseColor("#475569")
            textSize = 11f
        }

        canvas.drawText("Patient Identifier: ${patient.id}", 45f, y + 25f, textPaint)
        canvas.drawText("Age Group: ${patient.ageGroup} | Sex: ${patient.sex}", 45f, y + 45f, subTextPaint)
        canvas.drawText("Assessment Date: ${assessment.date}", 45f, y + 65f, subTextPaint)

        val riskColor = when (assessment.overallProfile.name) {
            "HIGH" -> Color.parseColor("#EF4444")
            "MODERATE" -> Color.parseColor("#F59E0B")
            else -> Color.parseColor("#10B981")
        }
        val badgePaint = Paint().apply {
            color = riskColor
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(370f, y + 15f, 550f, y + 55f, 6f, 6f, badgePaint)

        val badgeTextPaint = Paint().apply {
            color = Color.WHITE
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(assessment.overallProfile.label, 380f, y + 38f, badgeTextPaint)

        y += 105f

        // 3. Model A: Image Analysis Section
        textPaint.textSize = 14f
        canvas.drawText("1. Model A: Intraoral Image Analysis (CNN + PCA + GMM)", 30f, y, textPaint)
        y += 18f

        paint.color = Color.parseColor("#CBD5E1")
        canvas.drawLine(30f, y, 565f, y, paint)
        y += 20f

        subTextPaint.color = Color.parseColor("#0F172A")
        subTextPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Assigned Cluster: ", 30f, y, subTextPaint)
        subTextPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText(assessment.modelACluster, 150f, y, subTextPaint)
        y += 18f

        subTextPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Cluster Membership: ", 30f, y, subTextPaint)
        subTextPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("${(assessment.modelAMembershipDegree * 100).toInt()}% (${assessment.modelAAssignmentStrength} Assignment Strength)", 160f, y, subTextPaint)
        y += 18f

        subTextPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Total Images Analyzed: ", 30f, y, subTextPaint)
        subTextPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("${images.size} image(s) with ${assessment.dentistAnnotationCount} dentist region annotation(s).", 165f, y, subTextPaint)
        y += 30f

        // 4. Model B: Behavioural Questionnaire Findings
        textPaint.textSize = 14f
        canvas.drawText("2. Model B: Behavioural Risk Profile Analysis", 30f, y, textPaint)
        y += 18f

        canvas.drawLine(30f, y, 565f, y, paint)
        y += 20f

        subTextPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Assigned Cluster: ", 30f, y, subTextPaint)
        subTextPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText(assessment.modelBCluster, 150f, y, subTextPaint)
        y += 18f

        subTextPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Cluster Membership: ", 30f, y, subTextPaint)
        subTextPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("${(assessment.modelBMembershipDegree * 100).toInt()}% (${assessment.modelBAssignmentStrength} Assignment Strength)", 160f, y, subTextPaint)
        y += 22f

        subTextPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Key Behavioural Drivers & Risk Factors:", 30f, y, subTextPaint)
        y += 18f

        subTextPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        for (factor in assessment.behaviouralRiskFactors) {
            canvas.drawText("• $factor", 45f, y, subTextPaint)
            y += 16f
        }
        y += 15f

        // 5. Integrated Summary & Preventive Guidance
        textPaint.textSize = 14f
        canvas.drawText("3. Integrated Assessment Profile & Clinical Synthesis", 30f, y, textPaint)
        y += 18f

        canvas.drawLine(30f, y, 565f, y, paint)
        y += 20f

        subTextPaint.color = Color.parseColor("#334155")
        canvas.drawText("Summary Findings:", 30f, y, textPaint.apply { textSize = 11f })
        y += 18f

        val words = assessment.summaryText.split(" ")
        var line = ""
        for (word in words) {
            if (line.length + word.length > 80) {
                canvas.drawText(line, 30f, y, subTextPaint)
                y += 15f
                line = ""
            }
            line += "$word "
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line, 30f, y, subTextPaint)
            y += 25f
        }

        // 6. Disclaimer Footer
        paint.color = Color.parseColor("#FEF2F2") // Light red alert box
        canvas.drawRoundRect(30f, 760f, 565f, 810f, 6f, 6f, paint)

        val discPaint = Paint().apply {
            color = Color.parseColor("#991B1B")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("RESEARCH PROTOTYPE DISCLAIMER:", 40f, 778f, discPaint)
        discPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        discPaint.textSize = 9f
        canvas.drawText("DentaRisk is a research decision-support prototype developed for academic evaluation.", 40f, 792f, discPaint)
        canvas.drawText("Unsupervised cluster assignments do not constitute clinical diagnostic statements.", 40f, 804f, discPaint)

        pdfDocument.finishPage(page)

        return try {
            val file = File(context.cacheDir, "DentaRisk_Report_${patient.id}.pdf")
            val outputStream = FileOutputStream(file)
            pdfDocument.writeTo(outputStream)
            outputStream.close()
            pdfDocument.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
            null
        }
    }

    fun sharePdf(context: Context, file: File) {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share DentaRisk PDF Report"))
    }
}
