package com.example.dentarisk.data.local

import com.example.dentarisk.data.model.AssessmentResult
import com.example.dentarisk.data.model.DentalImage
import com.example.dentarisk.data.model.Patient
import com.example.dentarisk.data.model.QuestionnaireResponse
import com.example.dentarisk.data.model.RiskCategory
import com.example.dentarisk.data.model.ToothAnnotation
import com.example.dentarisk.domain.UnsupervisedMLEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PatientRepository {

    private val _patients = MutableStateFlow<List<Patient>>(DemoDataProvider.samplePatients)
    val patients: StateFlow<List<Patient>> = _patients.asStateFlow()

    private val _images = MutableStateFlow<List<DentalImage>>(DemoDataProvider.sampleImages)
    val images: StateFlow<List<DentalImage>> = _images.asStateFlow()

    private val _assessments = MutableStateFlow<List<AssessmentResult>>(DemoDataProvider.sampleAssessments)
    val assessments: StateFlow<List<AssessmentResult>> = _assessments.asStateFlow()

    private val _questionnaires = MutableStateFlow<Map<String, QuestionnaireResponse>>(DemoDataProvider.sampleQuestionnaires)
    val questionnaires: StateFlow<Map<String, QuestionnaireResponse>> = _questionnaires.asStateFlow()

    private val _isDemoMode = MutableStateFlow(true)
    val isDemoMode: StateFlow<Boolean> = _isDemoMode.asStateFlow()

    fun toggleDemoMode(enabled: Boolean) {
        _isDemoMode.value = enabled
    }

    fun addPatient(ageGroup: String, sex: String, notes: String): Patient {
        val nextIdNumber = _patients.value.size + 1
        val newId = String.format(Locale.US, "P%03d", nextIdNumber)
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        val newPatient = Patient(
            id = newId,
            ageGroup = ageGroup,
            sex = sex,
            registrationDate = dateStr,
            notes = notes,
            riskCategory = RiskCategory.UNCERTAIN,
            totalImagesCount = 0,
            totalAssessmentsCount = 0
        )

        _patients.value = listOf(newPatient) + _patients.value
        return newPatient
    }

    fun addDentalImage(image: DentalImage) {
        _images.value = listOf(image) + _images.value
        // Update patient image count
        _patients.value = _patients.value.map { p ->
            if (p.id == image.patientId) {
                p.copy(totalImagesCount = p.totalImagesCount + 1)
            } else p
        }
    }

    fun updateImageAnnotations(imageId: String, annotations: List<ToothAnnotation>) {
        _images.value = _images.value.map { img ->
            if (img.id == imageId) {
                img.copy(annotations = annotations)
            } else img
        }
    }

    fun saveQuestionnaire(response: QuestionnaireResponse) {
        val currentMap = _questionnaires.value.toMutableMap()
        currentMap[response.patientId] = response
        _questionnaires.value = currentMap
    }

    fun saveAssessment(result: AssessmentResult) {
        _assessments.value = listOf(result) + _assessments.value
        // Update patient risk profile and assessment count
        _patients.value = _patients.value.map { p ->
            if (p.id == result.patientId) {
                p.copy(
                    riskCategory = result.overallProfile,
                    totalAssessmentsCount = p.totalAssessmentsCount + 1
                )
            } else p
        }
    }

    fun getPatientById(id: String): Patient? {
        return _patients.value.find { it.id == id }
    }

    fun getImagesForPatient(patientId: String): List<DentalImage> {
        return _images.value.filter { it.patientId == patientId }
    }

    fun getAssessmentsForPatient(patientId: String): List<AssessmentResult> {
        return _assessments.value.filter { it.patientId == patientId }
    }

    fun getQuestionnaireForPatient(patientId: String): QuestionnaireResponse {
        return _questionnaires.value[patientId] ?: QuestionnaireResponse(patientId = patientId)
    }

    fun resetDemoData() {
        _patients.value = DemoDataProvider.samplePatients
        _images.value = DemoDataProvider.sampleImages
        _assessments.value = DemoDataProvider.sampleAssessments
        _questionnaires.value = DemoDataProvider.sampleQuestionnaires
    }

    fun clearAllData() {
        _patients.value = emptyList()
        _images.value = emptyList()
        _assessments.value = emptyList()
        _questionnaires.value = emptyMap()
    }
}
