package com.example.dentarisk.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.dentarisk.data.model.CariesAssessmentCategory
import com.example.dentarisk.data.model.ToothAnnotation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToothAnnotatorCanvas(
    imageUri: String,
    annotations: List<ToothAnnotation>,
    onAnnotationAdded: (ToothAnnotation) -> Unit,
    onAnnotationDeleted: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingTapOffset by remember { mutableStateOf<Offset?>(null) }
    var selectedAnnotation by remember { mutableStateOf<ToothAnnotation?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.33f)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black)
            .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
            .pointerInput(annotations) {
                detectTapGestures { offset ->
                    val relX = offset.x / size.width.toFloat()
                    val relY = offset.y / size.height.toFloat()

                    // Check if clicked near an existing pin
                    val tappedExisting = annotations.find { ann ->
                        val pinX = ann.relativeX * size.width
                        val pinY = ann.relativeY * size.height
                        val distSq = (offset.x - pinX) * (offset.x - pinX) + (offset.y - pinY) * (offset.y - pinY)
                        distSq < (24.dp.toPx() * 24.dp.toPx())
                    }

                    if (tappedExisting != null) {
                        selectedAnnotation = tappedExisting
                    } else {
                        pendingTapOffset = Offset(relX, relY)
                        showAddDialog = true
                    }
                }
            }
    ) {
        // 1. Render dental intraoral image
        AsyncImage(
            model = imageUri,
            contentDescription = "Intraoral Dental Image for Annotation",
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )

        // 2. Annotation Pins Overlay
        annotations.forEachIndexed { index, ann ->
            val pinColor = ann.assessment.color
            Box(
                modifier = Modifier
                    .matchParentSize()
            ) {
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (ann.relativeX * 300.dp.toPx()).toInt() - 16,
                                (ann.relativeY * 225.dp.toPx()).toInt() - 16
                            )
                        }
                        .size(32.dp)
                        .background(pinColor.copy(alpha = 0.9f), CircleShape)
                        .border(2.dp, Color.White, CircleShape)
                        .clickable { selectedAnnotation = ann },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${index + 1}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Tap instructions overlay tag
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
                .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Tap image to add tooth region finding",
                    color = Color.White,
                    fontSize = 11.sp
                )
            }
        }
    }

    // Add Tooth Finding Dialog
    if (showAddDialog && pendingTapOffset != null) {
        AddAnnotationDialog(
            relativeX = pendingTapOffset!!.x,
            relativeY = pendingTapOffset!!.y,
            onDismiss = { showAddDialog = false },
            onSave = { toothNumber, assessment, notes ->
                val newAnn = ToothAnnotation(
                    toothNumber = toothNumber,
                    relativeX = pendingTapOffset!!.x,
                    relativeY = pendingTapOffset!!.y,
                    assessment = assessment,
                    notes = notes
                )
                onAnnotationAdded(newAnn)
                showAddDialog = false
            }
        )
    }

    // View / Delete Existing Annotation Dialog
    selectedAnnotation?.let { ann ->
        AlertDialog(
            onDismissRequest = { selectedAnnotation = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(ann.assessment.color, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Tooth Region: ${ann.toothNumber}")
                }
            },
            text = {
                Column {
                    Text(
                        text = "Assessment: ${ann.assessment.title}",
                        fontWeight = FontWeight.Bold,
                        color = ann.assessment.color
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = ann.assessment.icdasDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (ann.notes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Dentist Notes: ${ann.notes}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedAnnotation = null }) {
                    Text("Close")
                }
            },
            dismissButton = {
                IconButton(onClick = {
                    onAnnotationDeleted(ann.id)
                    selectedAnnotation = null
                }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Annotation",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAnnotationDialog(
    relativeX: Float,
    relativeY: Float,
    onDismiss: () -> Unit,
    onSave: (toothNumber: String, assessment: CariesAssessmentCategory, notes: String) -> Unit
) {
    var toothNumber by remember { mutableStateOf("#16 Upper Molar") }
    var selectedCategory by remember { mutableStateOf(CariesAssessmentCategory.INITIAL_CHANGES) }
    var notes by remember { mutableStateOf("") }

    val toothOptions = listOf(
        "#11 Upper Right Central Incisor",
        "#12 Upper Right Lateral Incisor",
        "#16 Upper Right First Molar",
        "#21 Upper Left Central Incisor",
        "#26 Upper Left First Molar",
        "#36 Lower Left First Molar",
        "#46 Lower Right First Molar",
        "#47 Lower Right Second Molar",
        "General Occlusal Fissure Region",
        "Interproximal Surface Region"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Add Tooth Region Annotation") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Select tooth or region location:",
                    style = MaterialTheme.typography.labelMedium
                )

                // Simple selector for tooth number
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = toothNumber,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        toothOptions.forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(opt) },
                                onClick = {
                                    toothNumber = opt
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Text(
                    text = "Provisional Caries Finding:",
                    style = MaterialTheme.typography.labelMedium
                )

                CariesAssessmentCategory.values().forEach { cat ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedCategory = cat }
                    ) {
                        RadioButton(
                            selected = (selectedCategory == cat),
                            onClick = { selectedCategory = cat }
                        )
                        Column(modifier = Modifier.padding(start = 4.dp)) {
                            Text(
                                text = cat.title,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = cat.color
                            )
                            Text(
                                text = cat.icdasDescription,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Clinical Observation Notes") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(toothNumber, selectedCategory, notes) }
            ) {
                Text("Save Finding")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
