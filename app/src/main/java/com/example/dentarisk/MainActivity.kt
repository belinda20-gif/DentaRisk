package com.example.dentarisk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.dentarisk.data.local.DemoDataProvider
import com.example.dentarisk.data.local.PatientRepository
import com.example.dentarisk.data.model.UserRole
import com.example.dentarisk.data.model.UserSession
import com.example.dentarisk.ui.screens.AuthScreen
import com.example.dentarisk.ui.screens.DashboardScreen
import com.example.dentarisk.ui.screens.ImageAnalysisScreen
import com.example.dentarisk.ui.screens.IntegratedAssessmentScreen
import com.example.dentarisk.ui.screens.PatientListScreen
import com.example.dentarisk.ui.screens.PersonalDashboardScreen
import com.example.dentarisk.ui.screens.QuestionnaireScreen
import com.example.dentarisk.ui.screens.ReportsScreen
import com.example.dentarisk.ui.screens.SettingsDialog
import com.example.dentarisk.ui.theme.DentaRiskTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DentaRiskTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    DentaRiskApp()
                }
            }
        }
    }
}

enum class NavTab(val title: String, val icon: ImageVector) {
    DASHBOARD("Dashboard", Icons.Default.Dashboard),
    IMAGE_ANALYSIS("Image AI", Icons.Default.AddAPhoto),
    ASSESSMENT("Assessment", Icons.Default.Assignment),
    PATIENTS("Patients", Icons.Default.People),
    REPORTS("Reports", Icons.Default.Assessment)
}

@Composable
fun DentaRiskApp(
    repository: PatientRepository = remember { PatientRepository() }
) {
    var userSession by remember {
        mutableStateOf(
            UserSession(
                email = "user@dentarisk.org",
                name = "Individual Patient User",
                role = UserRole.INDIVIDUAL,
                isLoggedIn = true,
                assignedPatientId = "P001"
            )
        )
    }

    var selectedTab by remember { mutableStateOf(NavTab.DASHBOARD) }
    var activePatientId by remember { mutableStateOf("P001") }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val patients by repository.patients.collectAsState()
    val images by repository.images.collectAsState()
    val assessments by repository.assessments.collectAsState()
    val questionnaires by repository.questionnaires.collectAsState()
    val isDemoMode by repository.isDemoMode.collectAsState()

    if (!userSession.isLoggedIn) {
        AuthScreen(
            onLoginSuccess = { session ->
                userSession = session
                activePatientId = session.assignedPatientId
                selectedTab = NavTab.DASHBOARD
            }
        )
        return
    }

    // Nav tabs filtering according to role
    val visibleTabs = if (userSession.role == UserRole.INDIVIDUAL) {
        listOf(NavTab.DASHBOARD, NavTab.IMAGE_ANALYSIS, NavTab.ASSESSMENT, NavTab.REPORTS)
    } else {
        listOf(NavTab.DASHBOARD, NavTab.IMAGE_ANALYSIS, NavTab.ASSESSMENT, NavTab.PATIENTS, NavTab.REPORTS)
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                visibleTabs.forEach { tab ->
                    NavigationBarItem(
                        selected = (selectedTab == tab),
                        onClick = { selectedTab = tab },
                        icon = { Icon(imageVector = tab.icon, contentDescription = tab.title) },
                        label = { Text(tab.title) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (selectedTab != NavTab.IMAGE_ANALYSIS && selectedTab != NavTab.ASSESSMENT) {
                FloatingActionButton(
                    onClick = {
                        selectedTab = NavTab.IMAGE_ANALYSIS
                    },
                    containerColor = Color(0xFF0284C7),
                    contentColor = Color.White
                ) {
                    Icon(imageVector = Icons.Default.Psychology, contentDescription = "New AI Assessment")
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                NavTab.DASHBOARD -> {
                    if (userSession.role == UserRole.INDIVIDUAL) {
                        val personalPatient = patients.find { it.id == activePatientId } ?: patients.first()
                        val personalImages = images.filter { it.patientId == activePatientId }
                        val personalQuest = questionnaires[activePatientId] ?: repository.getQuestionnaireForPatient(activePatientId)
                        val personalAssessment = assessments.find { it.patientId == activePatientId }

                        PersonalDashboardScreen(
                            userSession = userSession,
                            patient = personalPatient,
                            images = personalImages,
                            questionnaire = personalQuest,
                            assessment = personalAssessment,
                            onStartQuestionnaire = { selectedTab = NavTab.ASSESSMENT },
                            onUploadImage = { selectedTab = NavTab.IMAGE_ANALYSIS },
                            onViewResults = { selectedTab = NavTab.ASSESSMENT },
                            onOpenSettings = { showSettingsDialog = true }
                        )
                    } else {
                        DashboardScreen(
                            patients = patients,
                            images = images,
                            assessments = assessments,
                            metrics = DemoDataProvider.demoMetrics,
                            onStartNewAssessment = { selectedTab = NavTab.IMAGE_ANALYSIS },
                            onOpenSettings = { showSettingsDialog = true }
                        )
                    }
                }
                NavTab.IMAGE_ANALYSIS -> {
                    ImageAnalysisScreen(
                        patients = patients,
                        onImageProcessed = { img ->
                            repository.addDentalImage(img)
                        },
                        onNavigateToQuestionnaire = { targetPatientId ->
                            activePatientId = targetPatientId
                            selectedTab = NavTab.ASSESSMENT
                        }
                    )
                }
                NavTab.ASSESSMENT -> {
                    val activePatient = patients.find { it.id == activePatientId } ?: patients.firstOrNull()
                    if (activePatient != null) {
                        var isQuestionnaireDone by remember { mutableStateOf(false) }
                        val patientImages = repository.getImagesForPatient(activePatient.id)
                        val patientQuest = repository.getQuestionnaireForPatient(activePatient.id)

                        if (!isQuestionnaireDone) {
                            QuestionnaireScreen(
                                patientId = activePatient.id,
                                patients = patients,
                                existingQuestionnaire = patientQuest,
                                onSaveQuestionnaire = { q ->
                                    repository.saveQuestionnaire(q)
                                    isQuestionnaireDone = true
                                },
                                onNavigateToResults = { pid ->
                                    activePatientId = pid
                                    isQuestionnaireDone = true
                                }
                            )
                        } else {
                            IntegratedAssessmentScreen(
                                patient = activePatient,
                                images = patientImages,
                                questionnaire = repository.getQuestionnaireForPatient(activePatient.id),
                                onSaveAssessment = { res ->
                                    repository.saveAssessment(res)
                                }
                            )
                        }
                    }
                }
                NavTab.PATIENTS -> {
                    PatientListScreen(
                        patients = patients,
                        onPatientSelected = { pid ->
                            activePatientId = pid
                            selectedTab = NavTab.ASSESSMENT
                        },
                        onRegisterPatient = { age, sex, notes ->
                            repository.addPatient(age, sex, notes)
                        }
                    )
                }
                NavTab.REPORTS -> {
                    ReportsScreen(
                        patients = patients,
                        assessments = assessments,
                        images = images,
                        questionnaires = questionnaires
                    )
                }
            }
        }
    }

    if (showSettingsDialog) {
        SettingsDialog(
            userSession = userSession,
            isDemoMode = isDemoMode,
            onToggleDemoMode = { repository.toggleDemoMode(it) },
            onSwitchRole = { newRole ->
                userSession = userSession.copy(role = newRole)
                showSettingsDialog = false
            },
            onLogout = {
                userSession = userSession.copy(isLoggedIn = false)
                showSettingsDialog = false
            },
            onResetDemoData = {
                repository.resetDemoData()
                showSettingsDialog = false
            },
            onClearAllData = {
                repository.clearAllData()
                showSettingsDialog = false
            },
            onDismiss = { showSettingsDialog = false }
        )
    }
}
