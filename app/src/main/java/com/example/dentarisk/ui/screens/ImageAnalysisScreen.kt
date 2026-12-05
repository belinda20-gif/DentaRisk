package com.example.dentarisk.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Filter
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dentarisk.data.model.DentalImage
import com.example.dentarisk.data.model.ImageViewCategory
import com.example.dentarisk.data.model.Patient
import com.example.dentarisk.data.model.ToothAnnotation
import com.example.dentarisk.domain.UnsupervisedMLEngine
import com.example.dentarisk.ui.components.GlassCard
import com.example.dentarisk.ui.components.ToothAnnotatorCanvas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageAnalysisScreen(
    patients: List<Patient>,
    onImageProcessed: (DentalImage) -> Unit,
    onNavigateToQuestionnaire: (patientId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedPatientId by remember { mutableStateOf(patients.firstOrNull()?.id ?: "P001") }
    var selectedViewCategory by remember { mutableStateOf(ImageViewCategory.OCCLUSAL) }
    var currentImageUri by remember { mutableStateOf<String?>("sample_occlusal_p1.jpg") }
    var currentAnnotations by remember { mutableStateOf<List<ToothAnnotation>>(emptyList()) }

    var isAnalyzing by remember { mutableStateOf(false) }
    var analysisStep by remember { mutableIntStateOf(0) }
    var analysisCompleted by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            currentImageUri = it.toString()
            currentAnnotations = emptyList()
            analysisCompleted = false
        }
    }

    val pipelineSteps = listOf(
        "1. Image uploaded",
        "2. Image quality checked",
        "3. Image preprocessing",
        "4. CNN feature extraction",
        "5. PCA dimensionality reduction",
        "6. Unsupervised pattern analysis",
        "7. Results generated"
    )

    LaunchedEffect(isAnalyzing) {
        if (isAnalyzing) {
            for (step in 1..7) {
                analysisStep = step
                delay(400)
            }
            isAnalyzing = false
            analysisCompleted = true
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Card Title
        Text(
            text = "AI Intraoral Image Analysis",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        // Demo banner alert
        Surface(
            color = Color(0xFFFEF3C7),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = Color(0xFFD97706),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Demo Mode – Simulated Results. Pre-trained CNN model feature extractor simulation active.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF92400E),
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Section 1: Patient & Image View Selector
        GlassCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "1. Associate Image & View Category",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Patient Selector Dropdown
                    var patientDropdownExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = patientDropdownExpanded,
                        onExpandedChange = { patientDropdownExpanded = !patientDropdownExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = "Patient $selectedPatientId",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Patient ID") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = patientDropdownExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = patientDropdownExpanded,
                            onDismissRequest = { patientDropdownExpanded = false }
                        ) {
                            patients.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text("${p.id} (${p.ageGroup}, ${p.sex})") },
                                    onClick = {
                                        selectedPatientId = p.id
                                        patientDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // View Category Dropdown
                    var viewDropdownExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = viewDropdownExpanded,
                        onExpandedChange = { viewDropdownExpanded = !viewDropdownExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = selectedViewCategory.displayName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Image View") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = viewDropdownExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = viewDropdownExpanded,
                            onDismissRequest = { viewDropdownExpanded = false }
                        ) {
                            ImageViewCategory.values().forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.displayName) },
                                    onClick = {
                                        selectedViewCategory = cat
                                        viewDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Image Upload Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { galleryLauncher.launch("image/*") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = Icons.Default.PhotoLibrary, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Gallery")
                    }

                    Button(
                        onClick = {
                            // Load a sample image preview for demo capture
                            currentImageUri = "sample_posterior_p2.jpg"
                            currentAnnotations = emptyList()
                            analysisCompleted = false
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(imageVector = Icons.Default.AddAPhoto, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Camera")
                    }
                }
            }
        }

        // Section 2: Interactive Tooth Annotation Canvas
        GlassCard {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "2. Interactive Tooth Region Annotations",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Note: A single image can contain multiple teeth with different conditions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))

                currentImageUri?.let { uri ->
                    ToothAnnotatorCanvas(
                        imageUri = uri,
                        annotations = currentAnnotations,
                        onAnnotationAdded = { newAnn ->
                            currentAnnotations = currentAnnotations + newAnn
                        },
                        onAnnotationDeleted = { id ->
                            currentAnnotations = currentAnnotations.filter { it.id != id }
                        }
                    )
                }

                if (currentAnnotations.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Recorded Annotations (${currentAnnotations.size}):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    currentAnnotations.forEachIndexed { i, ann ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(ann.assessment.color, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${i + 1}. ${ann.toothNumber}: ${ann.assessment.title}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Section 3: Run AI Analysis Pipeline
        Button(
            onClick = { isAnalyzing = true },
            enabled = !isAnalyzing && currentImageUri != null,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
        ) {
            if (isAnalyzing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text("Executing Pipeline (${pipelineSteps[analysisStep.coerceAtMost(6)]})...")
            } else {
                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Run Model A Unsupervised Analysis", fontWeight = FontWeight.Bold)
            }
        }

        // Analysis Progress Pipeline Status Box
        if (isAnalyzing || analysisCompleted) {
            GlassCard(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Unsupervised Processing Pipeline Status",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    pipelineSteps.forEachIndexed { idx, stepName ->
                        val isDone = (idx + 1) <= analysisStep || analysisCompleted
                        val isCurrent = (idx + 1) == analysisStep && isAnalyzing

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.Filter,
                                contentDescription = null,
                                tint = if (isDone) Color(0xFF10B981) else Color.Gray,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stepName,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                color = if (isDone) MaterialTheme.colorScheme.onSurface else Color.Gray
                            )
                        }
                    }

                    if (analysisCompleted) {
                        Spacer(modifier = Modifier.height(14.dp))
                        val dummyImage = DentalImage(
                            patientId = selectedPatientId,
                            imageUri = currentImageUri ?: "",
                            viewCategory = selectedViewCategory,
                            annotations = currentAnnotations
                        )
                        val modelAResult = UnsupervisedMLEngine.evaluateModelA(listOf(dummyImage))

                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Model A Cluster Output:",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = modelAResult.clusterName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Cluster Membership: ${(modelAResult.membershipDegree * 100).toInt()}% (${modelAResult.assignmentStrength} Strength)",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = modelAResult.interpretation,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                onImageProcessed(dummyImage)
                                onNavigateToQuestionnaire(selectedPatientId)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4))
                        ) {
                            Text("Proceed to Behavioural Assessment")
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null)
                        }
                    }
                }
            }
        }
    }
}
