package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.HistoricalPoint
import com.example.ui.theme.*
import com.example.util.CalculatorEngine

@Composable
fun HistoricalChartCard(
    points: List<HistoricalPoint>,
    selectedDays: Int,
    onTimeframeSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedPointIndex by remember(points) { mutableStateOf<Int?>(null) }

    val minRate = remember(points) { points.minOfOrNull { it.rate } ?: 390.0 }
    val maxRate = remember(points) { points.maxOfOrNull { it.rate } ?: 395.0 }
    val avgRate = remember(points) { if (points.isNotEmpty()) points.map { it.rate }.average() else 392.5 }
    val spread = remember(minRate, maxRate) { maxRate - minRate }

    val activePoint = selectedPointIndex?.let { if (it in points.indices) points[it] else points.lastOrNull() }
        ?: points.lastOrNull()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, ElegantDarkOutline, RoundedCornerShape(24.dp))
            .testTag("historical_chart_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = ElegantDarkSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header & Inspector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "JOD / PKR Rate History",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ElegantDarkOnSurface
                    )
                    Text(
                        text = if (activePoint != null) "${activePoint.dateLabel}: 1 JOD = ${CalculatorEngine.formatNumber(activePoint.rate)} PKR"
                        else "Historical Exchange Rate",
                        style = MaterialTheme.typography.bodySmall,
                        color = LavenderPrimary
                    )
                }

                if (activePoint != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = LavenderContainer
                    ) {
                        Text(
                            text = "${CalculatorEngine.formatNumber(activePoint.rate)} PKR",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = LavenderOnContainer
                        )
                    }
                }
            }

            // Timeframe Selector Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ElegantDarkBackground)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(
                    7 to "7D",
                    30 to "1M",
                    90 to "3M",
                    365 to "1Y"
                ).forEach { (days, label) ->
                    val isSelected = selectedDays == days
                    Surface(
                        onClick = { onTimeframeSelected(days) },
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                            .testTag("timeframe_tab_$label"),
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) LavenderPrimary else Color.Transparent,
                        contentColor = if (isSelected) LavenderOnPrimary else ElegantDarkOnSurfaceVariant
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                        }
                    }
                }
            }

            // Canvas Chart Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ElegantDarkSurfaceElevated)
                    .border(0.5.dp, ElegantDarkOutline, RoundedCornerShape(14.dp))
                    .padding(8.dp)
            ) {
                if (points.size >= 2) {
                    val lineColor = LavenderPrimary
                    val gradientColor = LavenderPrimary.copy(alpha = 0.35f)
                    val gridColor = ElegantDarkOutline.copy(alpha = 0.3f)

                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(points) {
                                detectTapGestures { offset ->
                                    val pointWidth = size.width / (points.size - 1)
                                    val index = ((offset.x + pointWidth / 2) / pointWidth).toInt().coerceIn(0, points.size - 1)
                                    selectedPointIndex = index
                                }
                            }
                    ) {
                        val w = size.width
                        val h = size.height
                        val paddingBottom = 16f
                        val paddingTop = 16f
                        val usableHeight = h - paddingTop - paddingBottom
                        val range = (maxRate - minRate).coerceAtLeast(0.1)

                        // Draw Grid lines
                        val gridLines = 3
                        for (i in 0..gridLines) {
                            val y = paddingTop + usableHeight * (i.toFloat() / gridLines)
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, y),
                                end = Offset(w, y),
                                strokeWidth = 1f
                            )
                        }

                        // Build Path
                        val path = Path()
                        val fillPath = Path()
                        val stepX = w / (points.size - 1)

                        points.forEachIndexed { index, point ->
                            val x = index * stepX
                            val normalizedY = ((point.rate - minRate) / range).toFloat()
                            val y = paddingTop + usableHeight * (1f - normalizedY)

                            if (index == 0) {
                                path.moveTo(x, y)
                                fillPath.moveTo(x, h)
                                fillPath.lineTo(x, y)
                            } else {
                                path.lineTo(x, y)
                            }

                            if (index == points.size - 1) {
                                fillPath.lineTo(x, h)
                                fillPath.close()
                            }
                        }

                        // Draw area gradient
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(gradientColor, Color.Transparent),
                                startY = paddingTop,
                                endY = h
                            )
                        )

                        // Draw line
                        drawPath(
                            path = path,
                            color = lineColor,
                            style = Stroke(width = 3.dp.toPx())
                        )

                        // Draw selected point indicator
                        selectedPointIndex?.let { selIdx ->
                            if (selIdx in points.indices) {
                                val selX = selIdx * stepX
                                val normY = ((points[selIdx].rate - minRate) / range).toFloat()
                                val selY = paddingTop + usableHeight * (1f - normY)

                                drawLine(
                                    color = lineColor.copy(alpha = 0.5f),
                                    start = Offset(selX, paddingTop),
                                    end = Offset(selX, h),
                                    strokeWidth = 1.5.dp.toPx()
                                )
                                drawCircle(
                                    color = lineColor,
                                    radius = 6.dp.toPx(),
                                    center = Offset(selX, selY)
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = 3.dp.toPx(),
                                    center = Offset(selX, selY)
                                )
                            }
                        }
                    }
                }
            }

            // Stats row (Min, Average, Max, Range)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatChip(label = "Lowest", value = "${CalculatorEngine.formatNumber(minRate)} ₨")
                StatChip(label = "Average", value = "${CalculatorEngine.formatNumber(avgRate)} ₨")
                StatChip(label = "Highest", value = "${CalculatorEngine.formatNumber(maxRate)} ₨")
                StatChip(label = "Spread", value = "±${CalculatorEngine.formatNumber(spread)} ₨")
            }
        }
    }
}

@Composable
private fun StatChip(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ElegantDarkOnSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = ElegantDarkOnSurface
        )
    }
}
