package com.example.dentarisk.data.local

import com.example.dentarisk.data.model.AssessmentResult
import com.example.dentarisk.data.model.CariesAssessmentCategory
import com.example.dentarisk.data.model.DentalImage
import com.example.dentarisk.data.model.ImageViewCategory
import com.example.dentarisk.data.model.ModelPerformanceMetrics
import com.example.dentarisk.data.model.Patient
import com.example.dentarisk.data.model.QuestionnaireResponse
import com.example.dentarisk.data.model.RiskCategory
import com.example.dentarisk.data.model.ToothAnnotation

object DemoDataProvider {

    val demoMetrics = ModelPerformanceMetrics()

    val samplePatients = listOf(
        Patient(
            id = "P001",
            ageGroup = "25–34 years",
            sex = "Female",
            registrationDate = "2025-02-10",
            notes = "Participating in research validation study. No systemic conditions.",
            riskCategory = RiskCategory.LOW,
            totalImagesCount = 2,
            totalAssessmentsCount = 1
        ),
        Patient(
            id = "P002",
            ageGroup = "35–44 years",
            sex = "Male",
            registrationDate = "2025-02-14",
            notes = "Reports occasional thermal sensitivity on lower right quadrant.",
            riskCategory = RiskCategory.MODERATE,
            totalImagesCount = 3,
            totalAssessmentsCount = 2
        ),
        Patient(
            id = "P003",
            ageGroup = "45 years and above",
            sex = "Female",
            registrationDate = "2025-02-18",
            notes = "Frequent refined carbohydrate intake. Dry mouth symptoms reported.",
            riskCategory = RiskCategory.HIGH,
            totalImagesCount = 4,
            totalAssessmentsCount = 2
        ),
        Patient(
            id = "P004",
            ageGroup = "18–24 years",
            sex = "Prefer not to say",
            registrationDate = "2025-02-20",
            notes = "Routine screening. Orthodontic retention wire present.",
            riskCategory = RiskCategory.LOW,
            totalImagesCount = 1,
            totalAssessmentsCount = 1
        ),
        Patient(
            id = "P005",
            ageGroup = "35–44 years",
            sex = "Female",
            registrationDate = "2025-02-22",
            notes = "Heavy tea drinker with added sugar. Irregular dental visits.",
            riskCategory = RiskCategory.HIGH,
            totalImagesCount = 3,
            totalAssessmentsCount = 1
        )
    )

    val sampleImages = listOf(
        DentalImage(
            id = "IMG_P001_1",
            patientId = "P001",
            imageUri = "sample_occlusal_p1.jpg",
            viewCategory = ImageViewCategory.OCCLUSAL,
            timestamp = System.currentTimeMillis() - 86400000L * 5,
            qualityChecked = true,
            annotations = listOf(
                ToothAnnotation(
                    toothNumber = "#16 (Upper Right 1st Molar)",
                    relativeX = 0.35f,
                    relativeY = 0.42f,
                    assessment = CariesAssessmentCategory.NO_VISIBLE_CARIES,
                    notes = "Intact fissure morphology, no staining."
                ),
                ToothAnnotation(
                    toothNumber = "#26 (Upper Left 1st Molar)",
                    relativeX = 0.68f,
                    relativeY = 0.45f,
                    assessment = CariesAssessmentCategory.NO_VISIBLE_CARIES,
                    notes = "Sound occlusal enamel."
                )
            )
        ),
        DentalImage(
            id = "IMG_P002_1",
            patientId = "P002",
            imageUri = "sample_posterior_p2.jpg",
            viewCategory = ImageViewCategory.POSTERIOR,
            timestamp = System.currentTimeMillis() - 86400000L * 3,
            qualityChecked = true,
            annotations = listOf(
                ToothAnnotation(
                    toothNumber = "#46 (Lower Right 1st Molar)",
                    relativeX = 0.48f,
                    relativeY = 0.52f,
                    assessment = CariesAssessmentCategory.MODERATE_CHANGES,
                    notes = "Distinct visual opacity with micro-breakdown in central pit."
                ),
                ToothAnnotation(
                    toothNumber = "#47 (Lower Right 2nd Molar)",
                    relativeX = 0.72f,
                    relativeY = 0.55f,
                    assessment = CariesAssessmentCategory.INITIAL_CHANGES,
                    notes = "First visual change in enamel after air drying."
                )
            )
        ),
        DentalImage(
            id = "IMG_P003_1",
            patientId = "P003",
            imageUri = "sample_anterior_p3.jpg",
            viewCategory = ImageViewCategory.ANTERIOR,
            timestamp = System.currentTimeMillis() - 86400000L * 2,
            qualityChecked = true,
            annotations = listOf(
                ToothAnnotation(
                    toothNumber = "#11 (Upper Right Central Incisor)",
                    relativeX = 0.40f,
                    relativeY = 0.38f,
                    assessment = CariesAssessmentCategory.ADVANCED_CHANGES,
                    notes = "Cavitated lesion extending to dentine on cervical third."
                ),
                ToothAnnotation(
                    toothNumber = "#21 (Upper Left Central Incisor)",
                    relativeX = 0.58f,
                    relativeY = 0.40f,
                    assessment = CariesAssessmentCategory.MODERATE_CHANGES,
                    notes = "Enamel breakdown along proximal margin."
                )
            )
        )
    )

    val sampleQuestionnaires = mapOf(
        "P001" to QuestionnaireResponse(
            patientId = "P001",
            q1AgeGroup = "25–34 years",
            q2Sex = "Female",
            q3SugarDailyFreq = "1 time per day",
            q4SugarSnacksBetweenMeals = "Never",
            q5SugarAddedToBeverages = "No, I never add sugar",
            q6BrushingFreq = "Twice a day",
            q7CleaningTool = "Toothbrush and toothpaste",
            q8FlossFreq = "Daily",
            q9RinseAfterEating = "Always",
            q10ToothpasteFluoride = "Yes",
            q11ClinicFluoride = "Yes",
            q12LastVisit = "Within the last 12 months",
            q13VisitReason = "Routine check-up / cleaning",
            q14NoVisitReason = "I only go when I have pain",
            q15Toothache6Months = "No",
            q16ToldToothDecay = "No"
        ),
        "P002" to QuestionnaireResponse(
            patientId = "P002",
            q1AgeGroup = "35–44 years",
            q2Sex = "Male",
            q3SugarDailyFreq = "2–3 times per day",
            q4SugarSnacksBetweenMeals = "Sometimes (1–2 times a week)",
            q5SugarAddedToBeverages = "Yes, a small amount (1 teaspoon or less)",
            q6BrushingFreq = "Once a day",
            q7CleaningTool = "Toothbrush and toothpaste",
            q8FlossFreq = "Rarely (a few times a month)",
            q9RinseAfterEating = "Sometimes",
            q10ToothpasteFluoride = "Yes",
            q11ClinicFluoride = "No",
            q12LastVisit = "1–3 years ago",
            q13VisitReason = "Routine check-up / cleaning",
            q14NoVisitReason = "Cost / affordability",
            q15Toothache6Months = "Yes, mild (occasional, bearable)",
            q16ToldToothDecay = "Yes, in the past"
        ),
        "P003" to QuestionnaireResponse(
            patientId = "P003",
            q1AgeGroup = "45 years and above",
            q2Sex = "Female",
            q3SugarDailyFreq = "4 or more times per day",
            q4SugarSnacksBetweenMeals = "Often (most days)",
            q5SugarAddedToBeverages = "Yes, a large amount (more than 3 teaspoons)",
            q6BrushingFreq = "Once a day",
            q7CleaningTool = "Toothbrush without toothpaste",
            q8FlossFreq = "Never",
            q9RinseAfterEating = "Never",
            q10ToothpasteFluoride = "No",
            q11ClinicFluoride = "No",
            q12LastVisit = "More than 3 years ago",
            q13VisitReason = "Pain or toothache",
            q14NoVisitReason = "Fear of dental treatment",
            q15Toothache6Months = "Yes, severe (persistent or affecting eating/sleep)",
            q16ToldToothDecay = "Yes, currently"
        )
    )

    val sampleAssessments = listOf(
        AssessmentResult(
            patientId = "P001",
            date = "2025-02-12 10:30",
            modelACluster = "Cluster 1: Intact / Low Structural Alteration",
            modelAMembershipDegree = 0.92f,
            modelAAssignmentStrength = "High",
            modelBCluster = "Cluster 1: Low Cariogenic & Optimal Oral Hygiene Profile",
            modelBMembershipDegree = 0.94f,
            modelBAssignmentStrength = "High",
            behaviouralRiskFactors = listOf("Optimal oral hygiene routine and balanced dietary habits"),
            dentistAnnotationCount = 2,
            overallProfile = RiskCategory.LOW,
            summaryText = "Low caries risk synthesis. Intact enamel structures observed with low cariogenic behavioural indicators.",
            isDemo = true
        ),
        AssessmentResult(
            patientId = "P002",
            date = "2025-02-15 14:15",
            modelACluster = "Cluster 2: Surface Demineralisation & Opacity Pattern",
            modelAMembershipDegree = 0.84f,
            modelAAssignmentStrength = "High",
            modelBCluster = "Cluster 2: Moderate Risk & Irregular Preventive Attendance",
            modelBMembershipDegree = 0.81f,
            modelBAssignmentStrength = "High",
            behaviouralRiskFactors = listOf(
                "Q3: Daily sugar consumption (2–3 times/day)",
                "Q6: Sub-optimal toothbrushing frequency (Once a day)",
                "Q15: Symptomatic toothache/sensitivity (Yes, mild)"
            ),
            dentistAnnotationCount = 2,
            overallProfile = RiskCategory.MODERATE,
            summaryText = "Moderate caries risk profile. Early visual enamel changes noted on lower right molars. Dietary sugar modification recommended.",
            isDemo = true
        ),
        AssessmentResult(
            patientId = "P003",
            date = "2025-02-19 11:00",
            modelACluster = "Cluster 3: Cavitated Structural Lesion Pattern",
            modelAMembershipDegree = 0.89f,
            modelAAssignmentStrength = "High",
            modelBCluster = "Cluster 3: High Cariogenic & Sub-optimal Fluoride Exposure",
            modelBMembershipDegree = 0.88f,
            modelBAssignmentStrength = "High",
            behaviouralRiskFactors = listOf(
                "Q3: Frequent daily sugar intake (4+ times/day)",
                "Q4: Between-meal sugary snacking (Often)",
                "Q10: Lack of confirmed fluoride toothpaste usage",
                "Q12: Irregular dental clinic attendance (More than 3 years ago)",
                "Q15: Symptomatic toothache/sensitivity (Severe)"
            ),
            dentistAnnotationCount = 2,
            overallProfile = RiskCategory.HIGH,
            summaryText = "High caries risk synthesis. Advanced cavitated lesions observed on anterior teeth alongside multiple high cariogenic risk factors.",
            isDemo = true
        )
    )
}
