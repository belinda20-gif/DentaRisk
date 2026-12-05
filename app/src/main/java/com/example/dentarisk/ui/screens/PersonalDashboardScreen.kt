package com.example.dentarisk.ui.screens

import android.widget.Toast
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
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dentarisk.data.model.AssessmentResult
import com.example.dentarisk.data.model.DentalImage
import com.example.dentarisk.data.model.Patient
import com.example.dentarisk.data.model.QuestionnaireResponse
import com.example.dentarisk.data.model.RiskCategory
import com.example.dentarisk.data.model.UserSession
import com.example.dentarisk.ui.components.GlassCard
import com.example.dentarisk.util.PdfReportGenerator

@Composable
fun PersonalDashboardScreen(
    userSession: UserSession,
    patient: Patient,
    images: List<DentalImage>,
    questionnaire: QuestionnaireResponse,
    assessment: AssessmentResult?,
    onStartQuestionnaire: () -> Unit,
    onUploadImage: () -> Unit,
    onViewResults: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentRisk = assessment?.overallProfile ?: patient.riskCategory

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        // Top Personal Header Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0F172A),
                            Color(0xFF0B192C)
                        )
                    )
                )
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(0xFF0284C7), shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Hello, ${userSession.name}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Personal ID: ${patient.id} • Personal Oral Portal",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF67E8F9)
                        )
                    }
                }

                IconButton(onClick = onOpenSettings) {
                    Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings", tint = Color.White)
                }
            }
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Personal Caries Risk Status Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MY DENTAL CARIES RISK PROFILE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF94A3B8)
                        )

                        Surface(
                            color = currentRisk.color.copy(alpha = 0.2f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, currentRisk.color),
                            shape = CircleShape
                        ) {
                            Text(
                                text = currentRisk.label,
                                color = currentRisk.color,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (assessment != null) assessment.summaryText else "Complete your behavioural survey and upload dental images to calculate your personal caries risk.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "ICDAS Scale Equivalent: ${currentRisk.icdasEquivalent}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF67E8F9)
                    )
                }
            }

            // Quick Actions Cards Grid
            Text(
                text = "Personal Oral Health Actions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActionCard(
                    title = "1. Survey (Q1-Q16)",
                    subtitle = "Complete oral habits",
                    icon = Icons.Default.Assignment,
                    color = Color(0xFF0284C7),
                    onClick = onStartQuestionnaire,
                    modifier = Modifier.weight(1f)
                )

                ActionCard(
                    title = "2. Intraoral Photo",
                    subtitle = "Upload or take photo",
                    icon = Icons.Default.AddAPhoto,
                    color = Color(0xFF06B6D4),
                    onClick = onUploadImage,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActionCard(
                    title = "3. My AI Summary",
                    subtitle = "View integrated profile",
                    icon = Icons.Default.Psychology,
                    color = Color(0xFF10B981),
                    onClick = onViewResults,
                    modifier = Modifier.weight(1f)
                )

                ActionCard(
                    title = "4. Export My PDF",
                    subtitle = "Download PDF report",
                    icon = Icons.Default.Description,
                    color = Color(0xFF8B5CF6),
                    onClick = {
                        if (assessment != null) {
                            val pdfFile = PdfReportGenerator.generatePdfReport(
                                context = context,
                                patient = patient,
                                assessment = assessment,
                                images = images,
                                questionnaire = questionnaire
                            )
                            if (pdfFile != null) {
                                Toast.makeText(context, "Exported Personal PDF Report", Toast.LENGTH_SHORT).show()
                                PdfReportGenerator.sharePdf(context, pdfFile)
                            }
                        } else {
                            Toast.makeText(context, "Please complete assessment to generate PDF", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Personal Preventive Care Guidance Card
            GlassCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.HealthAndSafety, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Personalised Preventive Care Guidance",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "• Brush teeth twice daily with fluoride toothpaste (1450 ppm F).", style = MaterialTheme.typography.bodySmall)
                    Text(text = "• Limit between-meal refined sugar snacks and sugary beverages.", style = MaterialTheme.typography.bodySmall)
                    Text(text = "• Use interdental floss daily to clean interproximal surfaces.", style = MaterialTheme.typography.bodySmall)
                    Text(text = "• Visit your dental professional regularly for routine check-ups.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun ActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(color.copy(alpha = 0.15f), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
