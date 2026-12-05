package com.example.dentarisk.data.model

import androidx.compose.ui.graphics.Color
import com.example.dentarisk.ui.theme.RiskHighRed
import com.example.dentarisk.ui.theme.RiskLowGreen
import com.example.dentarisk.ui.theme.RiskModerateAmber
import com.example.dentarisk.ui.theme.RiskUncertainGray
import java.util.UUID

enum class RiskCategory(val label: String, val color: Color, val icdasEquivalent: String) {
    LOW("Low Risk Profile", RiskLowGreen, "ICDAS 0-1"),
    MODERATE("Moderate Risk Profile", RiskModerateAmber, "ICDAS 2-3"),
    HIGH("High Risk Profile", RiskHighRed, "ICDAS 4-6"),
    UNCERTAIN("Uncertain / Not Assessable", RiskUncertainGray, "N/A")
}

enum class ImageViewCategory(val displayName: String) {
    ANTERIOR("Anterior View"),
    POSTERIOR("Posterior View"),
    OCCLUSAL("Occlusal View"),
    LATERAL("Lateral View"),
    FULL_ARCH("Full Arch View"),
    OTHER("Other / Unknown")
}

enum class CariesAssessmentCategory(
    val title: String,
    val icdasDescription: String,
    val color: Color
) {
    NO_VISIBLE_CARIES("No Visible Caries", "ICDAS 0: Sound enamel structure", RiskLowGreen),
    INITIAL_CHANGES("Initial Caries-Related Changes", "ICDAS 1-2: First visual/distinct opacity changes", RiskModerateAmber),
    MODERATE_CHANGES("Moderate Caries-Related Changes", "ICDAS 3-4: Localised enamel breakdown / shadow", RiskModerateAmber),
    ADVANCED_CHANGES("Advanced Caries-Related Changes", "ICDAS 5-6: Distinct cavitated lesion with visible dentine", RiskHighRed),
    UNCERTAIN("Uncertain / Not Assessable", "Cannot determine due to plaque, artifact or blur", RiskUncertainGray)
}

data class ToothAnnotation(
    val id: String = UUID.randomUUID().toString(),
    val toothNumber: String,
    val relativeX: Float,
    val relativeY: Float,
    val assessment: CariesAssessmentCategory,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class Patient(
    val id: String,
    val ageGroup: String,
    val sex: String,
    val registrationDate: String,
    val notes: String = "",
    val riskCategory: RiskCategory = RiskCategory.LOW,
    val totalImagesCount: Int = 0,
    val totalAssessmentsCount: Int = 0
)

data class DentalImage(
    val id: String = UUID.randomUUID().toString(),
    val patientId: String,
    val imageUri: String,
    val viewCategory: ImageViewCategory,
    val timestamp: Long = System.currentTimeMillis(),
    val qualityChecked: Boolean = true,
    val annotations: List<ToothAnnotation> = emptyList()
)

data class QuestionnaireResponse(
    val patientId: String = "",
    val consentAgreed: Boolean = true,
    // Section A: Background information
    val q1AgeGroup: String = "25–34 years",
    val q2Sex: String = "Female",
    // Section B: Sugar intake
    val q3SugarDailyFreq: String = "1 time per day",
    val q4SugarSnacksBetweenMeals: String = "Rarely (a few times a month)",
    val q5SugarAddedToBeverages: String = "No, I never add sugar",
    // Section C: Oral hygiene practices
    val q6BrushingFreq: String = "Twice a day",
    val q7CleaningTool: String = "Toothbrush and toothpaste",
    val q8FlossFreq: String = "Rarely (a few times a month)",
    val q9RinseAfterEating: String = "Usually",
    // Section D: Fluoride exposure
    val q10ToothpasteFluoride: String = "Yes",
    val q11ClinicFluoride: String = "Yes",
    // Section E: Dental visits
    val q12LastVisit: String = "Within the last 12 months",
    val q13VisitReason: String = "Routine check-up / cleaning",
    val q14NoVisitReason: String = "I only go when I have pain",
    // Section F: Self-reported oral health
    val q15Toothache6Months: String = "No",
    val q16ToldToothDecay: String = "No"
)

data class AssessmentResult(
    val id: String = UUID.randomUUID().toString(),
    val patientId: String,
    val date: String,
    val modelACluster: String,
    val modelAMembershipDegree: Float,
    val modelAAssignmentStrength: String,
    val modelBCluster: String,
    val modelBMembershipDegree: Float,
    val modelBAssignmentStrength: String,
    val behaviouralRiskFactors: List<String>,
    val dentistAnnotationCount: Int,
    val overallProfile: RiskCategory,
    val summaryText: String,
    val isDemo: Boolean = true
)

data class ModelPerformanceMetrics(
    val modelAName: String = "Model A: Intraoral Image Pattern Cluster (CNN + PCA + GMM)",
    val silhouetteScoreA: Double = 0.742,
    val daviesBouldinIndexA: Double = 0.581,
    val clusterCountA: Int = 3,
    val modelBName: String = "Model B: Oral Health Behaviour Cluster (GMM / K-Prototypes)",
    val silhouetteScoreB: Double = 0.698,
    val daviesBouldinIndexB: Double = 0.612,
    val clusterCountB: Int = 3,
    val sampleCohortSize: Int = 420,
    val validationNote: String = "Evaluation metrics derived from research validation dataset."
)
