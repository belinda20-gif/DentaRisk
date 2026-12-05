package com.example.dentarisk.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dentarisk.ui.theme.RiskHighRed
import com.example.dentarisk.ui.theme.RiskLowGreen
import com.example.dentarisk.ui.theme.RiskModerateAmber
import com.example.dentarisk.ui.theme.RiskUncertainGray

data class ChartSlice(
    val label: String,
    val value: Float,
    val color: Color
)

@Composable
fun DoughnutRiskChart(
    lowCount: Int,
    moderateCount: Int,
    highCount: Int,
    modifier: Modifier = Modifier
) {
    val total = (lowCount + moderateCount + highCount).coerceAtLeast(1).toFloat()
    val slices = listOf(
        ChartSlice("Low Risk", lowCount.toFloat(), RiskLowGreen),
        ChartSlice("Moderate Risk", moderateCount.toFloat(), RiskModerateAmber),
        ChartSlice("High Risk", highCount.toFloat(), RiskHighRed)
    )

    val progress = remember { Animatable(0f) }
    LaunchedEffect(lowCount, moderateCount, highCount) {
        progress.animateTo(1f, animationSpec = tween(1000))
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        Box(
            modifier = Modifier.size(140.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(130.dp)) {
                val strokeWidth = 26.dp.toPx()
                var startAngle = -90f

                slices.forEach { slice ->
                    val sweepAngle = (slice.value / total) * 360f * progress.value
                    if (sweepAngle > 0f) {
                        drawArc(
                            color = slice.color,
                            startAngle = startAngle,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                            size = Size(size.width - strokeWidth, size.height - strokeWidth),
                            topLeft = Offset(strokeWidth / 2, strokeWidth / 2)
                        )
                        startAngle += sweepAngle
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${(lowCount + moderateCount + highCount)}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Patients",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            slices.forEach { slice ->
                val percentage = if (total > 0) ((slice.value / total) * 100).toInt() else 0
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(slice.color, shape = CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${slice.label}: ",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${slice.value.toInt()} ($percentage%)",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = slice.color
                    )
                }
            }
        }
    }
}

@Composable
fun BehaviouralClusterBarChart(
    cluster1Count: Int,
    cluster2Count: Int,
    cluster3Count: Int,
    modifier: Modifier = Modifier
) {
    val total = (cluster1Count + cluster2Count + cluster3Count).coerceAtLeast(1).toFloat()
    val maxVal = maxOf(cluster1Count, cluster2Count, cluster3Count, 1).toFloat()

    val clusters = listOf(
        Triple("Cluster 1: Low Cariogenic", cluster1Count, RiskLowGreen),
        Triple("Cluster 2: Moderate Risk", cluster2Count, RiskModerateAmber),
        Triple("Cluster 3: High Cariogenic", cluster3Count, RiskHighRed)
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        clusters.forEach { (label, count, color) ->
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$count (${((count / total) * 100).toInt()}%)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = CircleShape
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = count / maxVal)
                            .height(10.dp)
                            .background(color = color, shape = CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
fun ClusterScatterPlot(
    modifier: Modifier = Modifier
) {
    val points = remember {
        listOf(
            // Cluster 1 (Low risk - bottom left)
            Offset(0.2f, 0.25f) to RiskLowGreen,
            Offset(0.25f, 0.35f) to RiskLowGreen,
            Offset(0.18f, 0.40f) to RiskLowGreen,
            Offset(0.30f, 0.22f) to RiskLowGreen,
            // Cluster 2 (Moderate risk - center)
            Offset(0.50f, 0.55f) to RiskModerateAmber,
            Offset(0.55f, 0.45f) to RiskModerateAmber,
            Offset(0.60f, 0.62f) to RiskModerateAmber,
            // Cluster 3 (High risk - top right)
            Offset(0.80f, 0.78f) to RiskHighRed,
            Offset(0.85f, 0.82f) to RiskHighRed,
            Offset(0.75f, 0.88f) to RiskHighRed
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = MaterialTheme.shapes.medium
            )
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(116.dp)) {
            val width = size.width
            val height = size.height

            // Draw grid lines
            drawRect(
                color = Color.LightGray.copy(alpha = 0.3f),
                style = Stroke(width = 1f)
            )

            drawLine(
                color = Color.Gray.copy(alpha = 0.3f),
                start = Offset(0f, height / 2),
                end = Offset(width, height / 2)
            )

            drawLine(
                color = Color.Gray.copy(alpha = 0.3f),
                start = Offset(width / 2, 0f),
                end = Offset(width / 2, height)
            )

            // Draw cluster points
            points.forEach { (relPos, color) ->
                drawCircle(
                    color = color,
                    radius = 8.dp.toPx(),
                    center = Offset(relPos.x * width, (1f - relPos.y) * height)
                )
                drawCircle(
                    color = Color.White,
                    radius = 3.dp.toPx(),
                    center = Offset(relPos.x * width, (1f - relPos.y) * height)
                )
            }
        }
    }
}
