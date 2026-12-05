package com.example.dentarisk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dentarisk.data.model.Patient
import com.example.dentarisk.data.model.QuestionnaireResponse
import com.example.dentarisk.ui.components.GlassCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionnaireScreen(
    patientId: String,
    patients: List<Patient>,
    existingQuestionnaire: QuestionnaireResponse?,
    onSaveQuestionnaire: (QuestionnaireResponse) -> Unit,
    onNavigateToResults: (patientId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedPatientId by remember { mutableStateOf(patientId.ifEmpty { patients.firstOrNull()?.id ?: "P001" }) }
    var currentStep by remember { mutableIntStateOf(0) }

    var formState by remember {
        mutableStateOf(existingQuestionnaire ?: QuestionnaireResponse(patientId = selectedPatientId))
    }

    val steps = listOf(
        "A. Background Info",
        "B. Sugar Intake",
        "C. Oral Hygiene",
        "D. Fluoride Exposure",
        "E. Dental Visits",
        "F. Self-Reported Health",
        "G. Review & Submit"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Oral Health Behavioural Questionnaire",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        // Voluntary Consent Box Header
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .clickable { formState = formState.copy(consentAgreed = !formState.consentAgreed) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = formState.consentAgreed,
                    onCheckedChange = { formState = formState.copy(consentAgreed = it) }
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "I have read and understood the information above, and I voluntarily agree to participate in this study.",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        // Patient Selector Header
        var patientExpanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = patientExpanded,
            onExpandedChange = { patientExpanded = !patientExpanded }
        ) {
            OutlinedTextField(
                value = "Patient ID: $selectedPatientId",
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = patientExpanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = patientExpanded,
                onDismissRequest = { patientExpanded = false }
            ) {
                patients.forEach { p ->
                    DropdownMenuItem(
                        text = { Text("${p.id} (${p.ageGroup}, ${p.sex})") },
                        onClick = {
                            selectedPatientId = p.id
                            formState = formState.copy(patientId = p.id)
                            patientExpanded = false
                        }
                    )
                }
            }
        }

        // Step Progress Bar
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Step ${currentStep + 1} of ${steps.size}: ${steps[currentStep]}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${((currentStep + 1).toFloat() / steps.size * 100).toInt()}%",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            LinearProgressIndicator(
                progress = (currentStep + 1).toFloat() / steps.size,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(Color.LightGray.copy(alpha = 0.3f), CircleShape),
                color = Color(0xFF0284C7)
            )
        }

        // Question Cards Container
        GlassCard {
            Column(modifier = Modifier.padding(20.dp)) {
                when (currentStep) {
                    0 -> SectionBackgroundInfo(formState) { formState = it }
                    1 -> SectionSugarIntake(formState) { formState = it }
                    2 -> SectionOralHygienePractices(formState) { formState = it }
                    3 -> SectionFluorideExposure(formState) { formState = it }
                    4 -> SectionDentalVisits(formState) { formState = it }
                    5 -> SectionSelfReportedHealth(formState) { formState = it }
                    6 -> SectionReviewSubmit(formState)
                }
            }
        }

        // Navigation Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (currentStep > 0) {
                OutlinedButton(
                    onClick = { currentStep-- },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Previous")
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.width(12.dp))

            if (currentStep < steps.size - 1) {
                Button(
                    onClick = { currentStep++ },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                ) {
                    Text("Next Step")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null)
                }
            } else {
                Button(
                    onClick = {
                        val finalResp = formState.copy(patientId = selectedPatientId)
                        onSaveQuestionnaire(finalResp)
                        onNavigateToResults(selectedPatientId)
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4))
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save & Evaluate")
                }
            }
        }
    }
}

@Composable
fun SectionBackgroundInfo(state: QuestionnaireResponse, onUpdate: (QuestionnaireResponse) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Section A: Background information", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        SingleChoiceGroup(
            label = "Q1. What is your age group?",
            options = listOf("18–24 years", "25–34 years", "35–44 years", "45 years and above"),
            selectedOption = state.q1AgeGroup,
            onSelected = { onUpdate(state.copy(q1AgeGroup = it)) }
        )

        SingleChoiceGroup(
            label = "Q2. What is your sex?",
            options = listOf("Male", "Female", "Prefer not to say"),
            selectedOption = state.q2Sex,
            onSelected = { onUpdate(state.copy(q2Sex = it)) }
        )
    }
}

@Composable
fun SectionSugarIntake(state: QuestionnaireResponse, onUpdate: (QuestionnaireResponse) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Section B: Sugar intake", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        SingleChoiceGroup(
            label = "Q3. How many times per day do you consume sugary foods or drinks (sodas, sweets, biscuits, juice, sugared tea)?",
            options = listOf("Never", "1 time per day", "2–3 times per day", "4 or more times per day"),
            selectedOption = state.q3SugarDailyFreq,
            onSelected = { onUpdate(state.copy(q3SugarDailyFreq = it)) }
        )

        SingleChoiceGroup(
            label = "Q4. How often do you consume sugary snacks between meals?",
            options = listOf("Never", "Rarely (a few times a month)", "Sometimes (1–2 times a week)", "Often (most days)"),
            selectedOption = state.q4SugarSnacksBetweenMeals,
            onSelected = { onUpdate(state.copy(q4SugarSnacksBetweenMeals = it)) }
        )

        SingleChoiceGroup(
            label = "Q5. Do you add sugar to beverages such as tea or porridge?",
            options = listOf(
                "No, I never add sugar",
                "Yes, a small amount (1 teaspoon or less)",
                "Yes, a moderate amount (2–3 teaspoons)",
                "Yes, a large amount (more than 3 teaspoons)"
            ),
            selectedOption = state.q5SugarAddedToBeverages,
            onSelected = { onUpdate(state.copy(q5SugarAddedToBeverages = it)) }
        )
    }
}

@Composable
fun SectionOralHygienePractices(state: QuestionnaireResponse, onUpdate: (QuestionnaireResponse) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Section C: Oral hygiene practices", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        SingleChoiceGroup(
            label = "Q6. How often do you brush your teeth?",
            options = listOf("Never", "Less than once a day", "Once a day", "Twice a day", "More than twice a day"),
            selectedOption = state.q6BrushingFreq,
            onSelected = { onUpdate(state.copy(q6BrushingFreq = it)) }
        )

        SingleChoiceGroup(
            label = "Q7. What do you mainly use to clean your teeth?",
            options = listOf(
                "Toothbrush and toothpaste",
                "Toothbrush without toothpaste",
                "Chewing stick",
                "Charcoal or ash",
                "I do not regularly clean my teeth"
            ),
            selectedOption = state.q7CleaningTool,
            onSelected = { onUpdate(state.copy(q7CleaningTool = it)) }
        )

        SingleChoiceGroup(
            label = "Q8. Do you use dental floss or an interdental brush?",
            options = listOf("Never", "Rarely (a few times a month)", "Sometimes (weekly)", "Daily"),
            selectedOption = state.q8FlossFreq,
            onSelected = { onUpdate(state.copy(q8FlossFreq = it)) }
        )

        SingleChoiceGroup(
            label = "Q9. Do you rinse your mouth after eating?",
            options = listOf("Never", "Sometimes", "Usually", "Always"),
            selectedOption = state.q9RinseAfterEating,
            onSelected = { onUpdate(state.copy(q9RinseAfterEating = it)) }
        )
    }
}

@Composable
fun SectionFluorideExposure(state: QuestionnaireResponse, onUpdate: (QuestionnaireResponse) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Section D: Fluoride exposure", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        SingleChoiceGroup(
            label = "Q10. Does the toothpaste you use contain fluoride?",
            options = listOf("Yes", "No", "I am not sure", "I do not use toothpaste"),
            selectedOption = state.q10ToothpasteFluoride,
            onSelected = { onUpdate(state.copy(q10ToothpasteFluoride = it)) }
        )

        SingleChoiceGroup(
            label = "Q11. Have you ever received a fluoride application at a dental clinic?",
            options = listOf("Yes", "No", "I am not sure"),
            selectedOption = state.q11ClinicFluoride,
            onSelected = { onUpdate(state.copy(q11ClinicFluoride = it)) }
        )
    }
}

@Composable
fun SectionDentalVisits(state: QuestionnaireResponse, onUpdate: (QuestionnaireResponse) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Section E: Dental visits", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        SingleChoiceGroup(
            label = "Q12. When did you last visit a dental clinic or dental health worker?",
            options = listOf("Never visited", "More than 3 years ago", "1–3 years ago", "Within the last 12 months"),
            selectedOption = state.q12LastVisit,
            onSelected = { onUpdate(state.copy(q12LastVisit = it)) }
        )

        SingleChoiceGroup(
            label = "Q13. What was the main reason for your last dental visit? (Skip if you have never visited.)",
            options = listOf("Pain or toothache", "Tooth extraction", "Routine check-up / cleaning", "Filling / restoration", "Other"),
            selectedOption = state.q13VisitReason,
            onSelected = { onUpdate(state.copy(q13VisitReason = it)) }
        )

        SingleChoiceGroup(
            label = "Q14. What is the main reason you do not visit a dental clinic regularly?",
            options = listOf("Cost / affordability", "No dental clinic nearby", "I only go when I have pain", "Fear of dental treatment", "Other"),
            selectedOption = state.q14NoVisitReason,
            onSelected = { onUpdate(state.copy(q14NoVisitReason = it)) }
        )
    }
}

@Composable
fun SectionSelfReportedHealth(state: QuestionnaireResponse, onUpdate: (QuestionnaireResponse) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Section F: Self-reported oral health", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        SingleChoiceGroup(
            label = "Q15. Have you experienced toothache or tooth sensitivity in the past 6 months?",
            options = listOf("No", "Yes, mild (occasional, bearable)", "Yes, moderate (frequent)", "Yes, severe (persistent or affecting eating/sleep)"),
            selectedOption = state.q15Toothache6Months,
            onSelected = { onUpdate(state.copy(q15Toothache6Months = it)) }
        )

        SingleChoiceGroup(
            label = "Q16. Have you ever been told by a dental health worker that you have tooth decay (cavities)?",
            options = listOf("No", "Yes, in the past", "Yes, currently", "I have never seen a dental health worker"),
            selectedOption = state.q16ToldToothDecay,
            onSelected = { onUpdate(state.copy(q16ToldToothDecay = it)) }
        )
    }
}

@Composable
fun SectionReviewSubmit(state: QuestionnaireResponse) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("G. Review Questionnaire Responses", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Verify responses prior to running Model B Behavioural Profile Clustering.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(modifier = Modifier.height(6.dp))

        ReviewItem("Q1. Age Group", state.q1AgeGroup)
        ReviewItem("Q2. Sex", state.q2Sex)
        ReviewItem("Q3. Daily Sugar Freq", state.q3SugarDailyFreq)
        ReviewItem("Q4. Sugar Snacks", state.q4SugarSnacksBetweenMeals)
        ReviewItem("Q5. Added Sugar", state.q5SugarAddedToBeverages)
        ReviewItem("Q6. Brushing Freq", state.q6BrushingFreq)
        ReviewItem("Q7. Cleaning Tool", state.q7CleaningTool)
        ReviewItem("Q8. Flossing", state.q8FlossFreq)
        ReviewItem("Q10. Fluoride Toothpaste", state.q10ToothpasteFluoride)
        ReviewItem("Q12. Last Dental Visit", state.q12LastVisit)
        ReviewItem("Q15. Toothache (6 Mos)", state.q15Toothache6Months)
        ReviewItem("Q16. Tooth Decay History", state.q16ToldToothDecay)

        Spacer(modifier = Modifier.height(10.dp))
        Surface(
            color = Color(0xFFF1F5F9),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = Color.Gray)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Thank you for completing this questionnaire. Your responses are completely anonymous and will be used only for research purposes.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF475569)
                )
            }
        }
    }
}

@Composable
fun ReviewItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun SingleChoiceGroup(
    label: String,
    options: List<String>,
    selectedOption: String,
    onSelected: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        options.forEach { opt ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelected(opt) }
                    .padding(vertical = 2.dp)
            ) {
                RadioButton(selected = (selectedOption == opt), onClick = { onSelected(opt) })
                Text(text = opt, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
