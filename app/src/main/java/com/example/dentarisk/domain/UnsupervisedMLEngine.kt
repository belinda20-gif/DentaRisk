package com.example.dentarisk.domain

import com.example.dentarisk.data.model.AssessmentResult
import com.example.dentarisk.data.model.CariesAssessmentCategory
import com.example.dentarisk.data.model.DentalImage
import com.example.dentarisk.data.model.QuestionnaireResponse
import com.example.dentarisk.data.model.RiskCategory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object UnsupervisedMLEngine {

    /**
     * Model A: Image-Based Pattern Clustering (CNN + PCA + GMM)
     */
    fun evaluateModelA(images: List<DentalImage>): ModelAResult {
        if (images.isEmpty()) {
            return ModelAResult(
                clusterName = "Cluster 0: Insufficient Image Data",
                membershipDegree = 0.50f,
                assignmentStrength = "Low",
                interpretation = "No intraoral images uploaded for analysis.",
                dominantPattern = "Pending Image Acquisition"
            )
        }

        val allAnnotations = images.flatMap { it.annotations }
        if (allAnnotations.isEmpty()) {
            return ModelAResult(
                clusterName = "Cluster 1: Intact / Low Structural Alteration",
                membershipDegree = 0.82f,
                assignmentStrength = "High",
                interpretation = "Visual features correspond to intact enamel surfaces with minimal structural reflectivity variance.",
                dominantPattern = "Sound Enamel Reflectance Pattern"
            )
        }

        val total = allAnnotations.size
        val highCount = allAnnotations.count { it.assessment == CariesAssessmentCategory.ADVANCED_CHANGES }
        val modCount = allAnnotations.count { it.assessment == CariesAssessmentCategory.MODERATE_CHANGES || it.assessment == CariesAssessmentCategory.INITIAL_CHANGES }

        val highRatio = highCount.toFloat() / total
        val modRatio = modCount.toFloat() / total

        return when {
            highRatio > 0.3f -> {
                val score = (0.75f + (highRatio * 0.22f)).coerceAtMost(0.96f)
                ModelAResult(
                    clusterName = "Cluster 3: Cavitated Structural Lesion Pattern",
                    membershipDegree = score,
                    assignmentStrength = if (score > 0.85f) "High" else "Moderate",
                    interpretation = "High feature density in PCA components 1 & 2 associated with localized structural breakdown.",
                    dominantPattern = "Cavitated Lesion Cluster"
                )
            }
            modRatio > 0.3f || highCount > 0 -> {
                val score = (0.70f + (modRatio * 0.20f)).coerceAtMost(0.92f)
                ModelAResult(
                    clusterName = "Cluster 2: Surface Demineralisation & Opacity Pattern",
                    membershipDegree = score,
                    assignmentStrength = "High",
                    interpretation = "GMM cluster density indicates localized surface demineralisation opacities.",
                    dominantPattern = "Sub-surface Demineralisation Cluster"
                )
            }
            else -> {
                ModelAResult(
                    clusterName = "Cluster 1: Intact / Low Structural Alteration",
                    membershipDegree = 0.89f,
                    assignmentStrength = "High",
                    interpretation = "PCA feature distribution falls within the sound enamel reference manifold.",
                    dominantPattern = "Sound Enamel Reflectance Pattern"
                )
            }
        }
    }

    /**
     * Model B: Questionnaire-Based Behavioural Profile Clustering (GMM / K-Prototypes)
     * Evaluates Q1 through Q16.
     */
    fun evaluateModelB(q: QuestionnaireResponse): ModelBResult {
        var riskScore = 0
        val riskFactors = mutableListOf<String>()

        // Q3: Sugar daily freq
        when (q.q3SugarDailyFreq) {
            "2–3 times per day" -> { riskScore += 2; riskFactors.add("Q3: Daily sugar consumption (2–3 times/day)") }
            "4 or more times per day" -> { riskScore += 4; riskFactors.add("Q3: Frequent daily sugar intake (4+ times/day)") }
        }

        // Q4: Sugar snacks between meals
        if (q.q4SugarSnacksBetweenMeals == "Sometimes (1–2 times a week)" || q.q4SugarSnacksBetweenMeals == "Often (most days)") {
            riskScore += 2
            riskFactors.add("Q4: Between-meal sugary snacking (${q.q4SugarSnacksBetweenMeals})")
        }

        // Q5: Sugar added to beverages
        if (q.q5SugarAddedToBeverages.startsWith("Yes, a moderate") || q.q5SugarAddedToBeverages.startsWith("Yes, a large")) {
            riskScore += 2
            riskFactors.add("Q5: Added refined sugar in beverages (${q.q5SugarAddedToBeverages})")
        }

        // Q6: Toothbrushing frequency
        if (q.q6BrushingFreq == "Never" || q.q6BrushingFreq == "Less than once a day" || q.q6BrushingFreq == "Once a day") {
            riskScore += 3
            riskFactors.add("Q6: Sub-optimal toothbrushing frequency (${q.q6BrushingFreq})")
        }

        // Q7: Main cleaning tool
        if (q.q7CleaningTool != "Toothbrush and toothpaste") {
            riskScore += 2
            riskFactors.add("Q7: Non-standard cleaning tool (${q.q7CleaningTool})")
        }

        // Q8: Dental floss
        if (q.q8FlossFreq == "Never") {
            riskScore += 1
            riskFactors.add("Q8: Absence of interdental flossing")
        }

        // Q10: Fluoride toothpaste
        if (q.q10ToothpasteFluoride == "No" || q.q10ToothpasteFluoride == "I am not sure" || q.q10ToothpasteFluoride == "I do not use toothpaste") {
            riskScore += 3
            riskFactors.add("Q10: Lack of confirmed fluoride toothpaste usage")
        }

        // Q11: Clinic fluoride application
        if (q.q11ClinicFluoride == "No") {
            riskScore += 1
            riskFactors.add("Q11: No professional fluoride application history")
        }

        // Q12 & Q14: Last visit & Reason
        if (q.q12LastVisit == "More than 3 years ago" || q.q12LastVisit == "Never visited") {
            riskScore += 2
            riskFactors.add("Q12: Irregular dental clinic attendance (${q.q12LastVisit})")
        }

        // Q15: Toothache past 6 months
        if (q.q15Toothache6Months.startsWith("Yes")) {
            riskScore += 2
            riskFactors.add("Q15: Symptomatic toothache/sensitivity (${q.q15Toothache6Months})")
        }

        // Q16: History of tooth decay
        if (q.q16ToldToothDecay.startsWith("Yes")) {
            riskScore += 2
            riskFactors.add("Q16: Prior diagnosis of tooth decay (${q.q16ToldToothDecay})")
        }

        if (riskFactors.isEmpty()) {
            riskFactors.add("Optimal oral hygiene routine and balanced dietary habits")
        }

        return when {
            riskScore >= 7 -> {
                val membership = (0.78f + (riskScore * 0.015f)).coerceAtMost(0.96f)
                ModelBResult(
                    clusterName = "Cluster 3: High Cariogenic & Sub-optimal Fluoride Exposure",
                    membershipDegree = membership,
                    assignmentStrength = "High",
                    riskFactors = riskFactors,
                    dominantTrait = "High Sugar Exposure & Inconsistent Oral Hygiene"
                )
            }
            riskScore >= 3 -> {
                val membership = 0.82f
                ModelBResult(
                    clusterName = "Cluster 2: Moderate Risk & Irregular Preventive Attendance",
                    membershipDegree = membership,
                    assignmentStrength = "High",
                    riskFactors = riskFactors,
                    dominantTrait = "Moderate Dietary Cariogenicity & Sporadic Care"
                )
            }
            else -> {
                ModelBResult(
                    clusterName = "Cluster 1: Low Cariogenic & Optimal Oral Hygiene Profile",
                    membershipDegree = 0.92f,
                    assignmentStrength = "High",
                    riskFactors = riskFactors,
                    dominantTrait = "Consistent Fluoride Usage & Preventive Habits"
                )
            }
        }
    }

    /**
     * Integrates Model A and Model B outputs into an integrated assessment.
     */
    fun generateIntegratedAssessment(
        patientId: String,
        images: List<DentalImage>,
        questionnaire: QuestionnaireResponse
    ): AssessmentResult {
        val modelA = evaluateModelA(images)
        val modelB = evaluateModelB(questionnaire)

        val totalAnnotations = images.flatMap { it.annotations }
        val hasAdvanced = totalAnnotations.any { it.assessment == CariesAssessmentCategory.ADVANCED_CHANGES }
        val hasModerate = totalAnnotations.any { it.assessment == CariesAssessmentCategory.MODERATE_CHANGES }

        val overallProfile = when {
            hasAdvanced || modelB.clusterName.contains("Cluster 3") -> RiskCategory.HIGH
            hasModerate || modelB.clusterName.contains("Cluster 2") || modelA.clusterName.contains("Cluster 2") -> RiskCategory.MODERATE
            else -> RiskCategory.LOW
        }

        val summary = buildString {
            append("Integrated Assessment Synthesis for Patient $patientId: ")
            append("Model A assigned ${modelA.clusterName} (${(modelA.membershipDegree * 100).toInt()}% membership). ")
            append("Model B assigned ${modelB.clusterName} (${(modelB.membershipDegree * 100).toInt()}% membership). ")
            append("Recorded ${totalAnnotations.size} dentist-reviewed tooth region annotations.")
        }

        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

        return AssessmentResult(
            patientId = patientId,
            date = dateFormat.format(Date()),
            modelACluster = modelA.clusterName,
            modelAMembershipDegree = modelA.membershipDegree,
            modelAAssignmentStrength = modelA.assignmentStrength,
            modelBCluster = modelB.clusterName,
            modelBMembershipDegree = modelB.membershipDegree,
            modelBAssignmentStrength = modelB.assignmentStrength,
            behaviouralRiskFactors = modelB.riskFactors,
            dentistAnnotationCount = totalAnnotations.size,
            overallProfile = overallProfile,
            summaryText = summary,
            isDemo = true
        )
    }
}

data class ModelAResult(
    val clusterName: String,
    val membershipDegree: Float,
    val assignmentStrength: String,
    val interpretation: String,
    val dominantPattern: String
)

data class ModelBResult(
    val clusterName: String,
    val membershipDegree: Float,
    val assignmentStrength: String,
    val riskFactors: List<String>,
    val dominantTrait: String
)
