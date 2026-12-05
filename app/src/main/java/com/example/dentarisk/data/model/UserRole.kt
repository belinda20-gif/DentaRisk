package com.example.dentarisk.data.model

enum class UserRole(val displayName: String, val description: String) {
    INDIVIDUAL(
        displayName = "Individual / Patient Access",
        description = "Personal oral health questionnaire, self-assessment & care recommendations"
    ),
    CLINICIAN_ADMIN(
        displayName = "Clinician / Researcher Admin",
        description = "Full multi-patient database, tooth region annotations & model performance analytics"
    )
}

data class UserSession(
    val email: String = "user@dentarisk.org",
    val name: String = "Patient User",
    val role: UserRole = UserRole.INDIVIDUAL,
    val isLoggedIn: Boolean = false,
    val assignedPatientId: String = "P001"
)
