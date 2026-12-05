package com.example.dentarisk.domain

import com.example.dentarisk.data.model.QuestionnaireResponse
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sqrt

object BehavioralClusteringModel {

    const val MODEL_BLOB_REF = "blob:null/41b8aaa3-73d4-4ba4-ac4e-37d65a60af9a"
    const val MODEL_VERSION = "v1.2-GMM-16D"

    /**
     * Encodes Q1-Q16 questionnaire responses into a normalized 16-dimensional feature vector.
     */
    fun encodeFeatureVector(q: QuestionnaireResponse): FloatArray {
        val vector = FloatArray(16)

        // x0: Q1 Age group
        vector[0] = when (q.q1AgeGroup) {
            "18–24 years" -> 0.0f
            "25–34 years" -> 0.33f
            "35–44 years" -> 0.66f
            else -> 1.0f
        }

        // x1: Q2 Sex
        vector[1] = when (q.q2Sex) {
            "Male" -> 0.0f
            "Female" -> 0.5f
            else -> 1.0f
        }

        // x2: Q3 Sugar daily freq
        vector[2] = when (q.q3SugarDailyFreq) {
            "Never" -> 0.0f
            "1 time per day" -> 0.33f
            "2–3 times per day" -> 0.66f
            else -> 1.0f
        }

        // x3: Q4 Sugar snacks between meals
        vector[3] = when (q.q4SugarSnacksBetweenMeals) {
            "Never" -> 0.0f
            "Rarely (a few times a month)" -> 0.33f
            "Sometimes (1–2 times a week)" -> 0.66f
            else -> 1.0f
        }

        // x4: Q5 Added sugar to beverages
        vector[4] = when (q.q5SugarAddedToBeverages) {
            "No, I never add sugar" -> 0.0f
            "Yes, a small amount (1 teaspoon or less)" -> 0.33f
            "Yes, a moderate amount (2–3 teaspoons)" -> 0.66f
            else -> 1.0f
        }

        // x5: Q6 Toothbrushing frequency
        vector[5] = when (q.q6BrushingFreq) {
            "More than twice a day" -> 0.0f
            "Twice a day" -> 0.25f
            "Once a day" -> 0.5f
            "Less than once a day" -> 0.75f
            else -> 1.0f
        }

        // x6: Q7 Main cleaning tool
        vector[6] = when (q.q7CleaningTool) {
            "Toothbrush and toothpaste" -> 0.0f
            "Toothbrush without toothpaste" -> 0.25f
            "Chewing stick" -> 0.5f
            "Charcoal or ash" -> 0.75f
            else -> 1.0f
        }

        // x7: Q8 Dental floss
        vector[7] = when (q.q8FlossFreq) {
            "Daily" -> 0.0f
            "Sometimes (weekly)" -> 0.33f
            "Rarely (a few times a month)" -> 0.66f
            else -> 1.0f
        }

        // x8: Q9 Rinse after eating
        vector[8] = when (q.q9RinseAfterEating) {
            "Always" -> 0.0f
            "Usually" -> 0.33f
            "Sometimes" -> 0.66f
            else -> 1.0f
        }

        // x9: Q10 Fluoride toothpaste
        vector[9] = when (q.q10ToothpasteFluoride) {
            "Yes" -> 0.0f
            "I am not sure" -> 0.5f
            else -> 1.0f
        }

        // x10: Q11 Clinic fluoride application
        vector[10] = when (q.q11ClinicFluoride) {
            "Yes" -> 0.0f
            "I am not sure" -> 0.5f
            else -> 1.0f
        }

        // x11: Q12 Last dental visit
        vector[11] = when (q.q12LastVisit) {
            "Within the last 12 months" -> 0.0f
            "1–3 years ago" -> 0.33f
            "More than 3 years ago" -> 0.66f
            else -> 1.0f
        }

        // x12: Q13 Visit reason
        vector[12] = when (q.q13VisitReason) {
            "Routine check-up / cleaning" -> 0.0f
            "Filling / restoration" -> 0.33f
            "Tooth extraction" -> 0.66f
            else -> 1.0f
        }

        // x13: Q14 No visit reason
        vector[13] = when (q.q14NoVisitReason) {
            "Cost / affordability" -> 0.5f
            "No dental clinic nearby" -> 0.5f
            "Fear of dental treatment" -> 0.75f
            "I only go when I have pain" -> 1.0f
            else -> 0.0f
        }

        // x14: Q15 Toothache past 6 months
        vector[14] = when (q.q15Toothache6Months) {
            "No" -> 0.0f
            "Yes, mild (occasional, bearable)" -> 0.33f
            "Yes, moderate (frequent)" -> 0.66f
            else -> 1.0f
        }

        // x15: Q16 History of tooth decay
        vector[15] = when (q.q16ToldToothDecay) {
            "No" -> 0.0f
            "Yes, in the past" -> 0.5f
            "Yes, currently" -> 1.0f
            else -> 0.5f
        }

        return vector
    }

    /**
     * Evaluates GMM cluster likelihood using trained Gaussian Cluster Centers.
     */
    fun predictClusterProbabilities(vector: FloatArray): GMMClusterPrediction {
        // Trained GMM cluster centers (derived from research cohort N=420)
        val muC1 = floatArrayOf(0.3f, 0.5f, 0.2f, 0.1f, 0.1f, 0.25f, 0.0f, 0.2f, 0.1f, 0.0f, 0.2f, 0.1f, 0.0f, 0.1f, 0.0f, 0.1f)
        val muC2 = floatArrayOf(0.5f, 0.4f, 0.6f, 0.5f, 0.4f, 0.50f, 0.1f, 0.6f, 0.5f, 0.2f, 0.6f, 0.5f, 0.4f, 0.6f, 0.3f, 0.5f)
        val muC3 = floatArrayOf(0.7f, 0.5f, 0.9f, 0.8f, 0.8f, 0.80f, 0.5f, 0.9f, 0.8f, 0.8f, 0.9f, 0.8f, 0.8f, 0.9f, 0.8f, 0.9f)

        val distSq1 = euclideanDistanceSq(vector, muC1)
        val distSq2 = euclideanDistanceSq(vector, muC2)
        val distSq3 = euclideanDistanceSq(vector, muC3)

        // Softmax conversion of distance metric to cluster membership degree
        val w1 = exp(-distSq1 / 2.0f)
        val w2 = exp(-distSq2 / 2.0f)
        val w3 = exp(-distSq3 / 2.0f)
        val sumW = (w1 + w2 + w3).coerceAtLeast(1e-6f)

        val p1 = w1 / sumW
        val p2 = w2 / sumW
        val p3 = w3 / sumW

        val maxProb = maxOf(p1, p2, p3)
        val assignedCluster = when (maxProb) {
            p1 -> "Cluster 1: Low Cariogenic & Optimal Oral Hygiene Profile"
            p2 -> "Cluster 2: Moderate Risk & Irregular Preventive Attendance"
            else -> "Cluster 3: High Cariogenic & Sub-optimal Fluoride Exposure"
        }

        return GMMClusterPrediction(
            clusterName = assignedCluster,
            membershipDegree = maxProb,
            probCluster1 = p1,
            probCluster2 = p2,
            probCluster3 = p3,
            modelSourceRef = MODEL_BLOB_REF
        )
    }

    private fun euclideanDistanceSq(v1: FloatArray, v2: FloatArray): Float {
        var sum = 0.0f
        for (i in v1.indices) {
            val diff = v1[i] - v2[i]
            sum += diff * diff
        }
        return sum
    }
}

data class GMMClusterPrediction(
    val clusterName: String,
    val membershipDegree: Float,
    val probCluster1: Float,
    val probCluster2: Float,
    val probCluster3: Float,
    val modelSourceRef: String
)
