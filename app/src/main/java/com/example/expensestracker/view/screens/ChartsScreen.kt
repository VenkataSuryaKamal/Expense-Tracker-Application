package com.example.expensestracker.view.screens


import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.expensestracker.data.repository
import com.example.expensestracker.view.AppScaffold
import com.example.expensestracker.viewmodel.ChartViewModel
import com.example.expensestracker.viewmodel.MonthData
import kotlinx.coroutines.flow.collectLatest
import java.text.DecimalFormat
import kotlin.math.max
import kotlin.math.min
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import com.example.expensestracker.viewmodel.DaySummary


@Composable
fun ChartsScreen(onBack: () -> Unit, repository: repository) {
    val vm = remember { ChartViewModel(repository) }
    val monthsToShow = 6
    var monthly by remember { mutableStateOf(true) }
    var monthlyData by remember { mutableStateOf<List<MonthData>>(emptyList()) }
    var dailyData by remember { mutableStateOf<List<DaySummary>>(emptyList()) }

    LaunchedEffect(vm) { vm.lastNMonthsFlow(monthsToShow).collectLatest { monthlyData = it } }
    LaunchedEffect(vm) {
        vm.lastNDaysFlow().collectLatest { dailyData = it }
    }



    AppScaffold(title = "Insights", showBack = true, onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Top
        ) {
            // Controls card centered at top
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                Card(modifier = Modifier.wrapContentWidth().padding(8.dp)) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .wrapContentWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Title centered
                        Text("View", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(12.dp))

                        // Buttons row centered & spaced
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.wrapContentWidth()
                        ) {
                            Button(onClick = { monthly = true }) { Text("Monthly") }
                            Button(onClick = { monthly = false }) { Text("Daily") }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Chart area below controls, takes remaining width
            Box(modifier = Modifier
                .fillMaxWidth()
                .weight(1f), // allows chart to expand vertically if parent Column has space
                contentAlignment = Alignment.TopCenter
            ) {
                if (monthly && monthlyData.isEmpty()) {
                    Text("No monthly data yet", modifier = Modifier.padding(8.dp))
                } else {
                    val points = if (monthly) {
                        monthlyData.map { DataPoint(it.monthLabel, it.expenses) }
                    } else {
                        dailyData
                            // optionally filter out zeros if you truly want to hide days with no expense
                            // .filter { it.total != 0.0 }
                            .sortedByDescending { it.dayStartMillis }         // sort by millis (reliable)
                            .map { DataPoint(it.label, it.total) } // label = "08 Nov", value = total
                    }




                    // Keep the chart at a reasonable height
                    SpendingLineChart(
                        data = points,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(360.dp)
                    )
                }
            }
        }
    }

}

data class DataPoint(val label: String, val value: Double)

@Composable
fun SpendingLineChart(
    data: List<DataPoint>,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(300.dp),
    showGrid: Boolean = true,
    showAllLabels: Boolean = false
) {
    if (data.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text("No data", style = MaterialTheme.typography.bodySmall)
        }
        return
    }

    val maxVal = data.maxOf { it.value }
    val minVal = data.minOf { it.value }
    val yMax = if (maxVal <= 0.0) 1.0 else maxVal
    val yMin = min(0.0, minVal)
    val yRange = (yMax - yMin).coerceAtLeast(1.0)

    val density = LocalDensity.current

    var selectedIndex by remember(data) { mutableStateOf<Int?>(null) }
    var tooltipOffset by remember { mutableStateOf(Offset.Zero) }


    val paddingLeft = 52.dp
    val paddingRight = 12.dp
    val paddingTop = 12.dp
    val paddingBottom = 48.dp

    val pointSpacing = 72.dp // change this to increase/decrease horizontal spacing between points
    val minContentWidth = 300.dp // minimum width so chart doesn't collapse for tiny data sets
    val contentWidth = remember(data.size, pointSpacing, minContentWidth) {
        val cw = pointSpacing * max(1, data.size - 1)  // Dp * Int => Dp
        if (cw < minContentWidth) minContentWidth else cw
    }

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .horizontalScroll(scrollState) // make the chart horizontally scrollable
    ) {
        Canvas(
            modifier = Modifier
                .width(contentWidth) // set width based on number of points
                .fillMaxHeight()
                .pointerInput(data) {
                    detectTapGestures { pos ->
                        val size = this.size
                        val pxLeft = with(density) { paddingLeft.toPx() }
                        val pxRight = with(density) { paddingRight.toPx() }
                        val pxTop = with(density) { paddingTop.toPx() }
                        val pxBottom = with(density) { paddingBottom.toPx() }

                        val chartW = size.width - pxLeft - pxRight
                        val chartH = size.height - pxTop - pxBottom
                        if (chartW <= 0f || chartH <= 0f) return@detectTapGestures

                        // compute step from the actual chartW and number of points
                        val step = if (data.size <= 1) chartW else chartW / (data.size - 1)
                        var nearest = -1
                        var nearestDist = Float.MAX_VALUE
                        for (i in data.indices) {
                            val x = pxLeft + i * step
                            val v = data[i].value
                            val yNorm = ((v - yMin) / yRange).toFloat().coerceIn(0f, 1f)
                            val y = pxTop + (1f - yNorm) * chartH
                            val dx = pos.x - x
                            val dy = pos.y - y
                            val dist = dx * dx + dy * dy
                            if (dist < nearestDist) {
                                nearestDist = dist
                                nearest = i
                            }
                        }
                        if (nearest != -1) {
                            selectedIndex = nearest
                            val x = pxLeft + nearest * step
                            val v = data[nearest].value
                            val yNorm = ((v - yMin) / yRange).toFloat().coerceIn(0f, 1f)
                            val y = pxTop + (1f - yNorm) * chartH
                            tooltipOffset = Offset(x, y)
                        }
                    }
                }
        ) {
            // --- inside draw scope: size, pxLeft/Right/Top/Bottom calculated as before ---
            val w = size.width
            val h = size.height
            val pxLeft = with(density) { paddingLeft.toPx() }
            val pxRight = with(density) { paddingRight.toPx() }
            val pxTop = with(density) { paddingTop.toPx() }
            val pxBottom = with(density) { paddingBottom.toPx() }
            val extraRightPadding = with(density) { 40.dp.toPx() } // adjust 40.dp as needed
            val chartW = w - pxLeft - pxRight - extraRightPadding

            val chartH = h - pxTop - pxBottom

            // grid and labels (unchanged)
            val gridCount = 4
            val textPaint = android.graphics.Paint().apply {
                isAntiAlias = true
                textSize = (12 * density.fontScale * density.density)
                color = android.graphics.Color.DKGRAY
            }

            for (i in 0..gridCount) {
                val y = pxTop + i * (chartH / gridCount)
                if (showGrid) {
                    drawLine(
                        color = Color(0xFFE6E6E6),
                        start = Offset(pxLeft, y),
                        end = Offset(pxLeft + chartW, y),
                        strokeWidth = 1f
                    )
                }
                val tval = yMax - (i.toDouble() / gridCount) * yRange
                val label = formatRupee(tval)
                drawContext.canvas.nativeCanvas.drawText(label, 6f, y + textPaint.textSize / 2f, textPaint)
            }

            drawLine(
                color = Color.Gray,
                start = Offset(pxLeft, pxTop + chartH),
                end = Offset(pxLeft + chartW, pxTop + chartH),
                strokeWidth = 2f
            )

            // build path using explicit step based on chartW and number of points
            val path = Path()
            val step = if (data.size <= 1) chartW / 2f else chartW / (data.size - 1)
            for (i in data.indices) {
                val x = pxLeft + i * step
                val v = data[i].value
                val yNorm = ((v - yMin) / yRange).toFloat().coerceIn(0f, 1f)
                val y = pxTop + (1f - yNorm) * chartH
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }

            // fill + stroke (unchanged)
            val fillPath = Path().apply { addPath(path) }
            fillPath.lineTo(pxLeft + chartW, pxTop + chartH)
            fillPath.lineTo(pxLeft, pxTop + chartH)
            fillPath.close()
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(listOf(Color(0x33D93025), Color.Transparent)),
                style = Fill
            )
            drawPath(
                path = path,
                color = Color(0xFFD93025),
                style = Stroke(width = 3f, cap = StrokeCap.Round)
            )

            // draw points and labels using the same step
            val pointRadius = 6f
            val labelStep = max(1, data.size / 6)
            for (i in data.indices) {
                val x = pxLeft + i * step
                val v = data[i].value
                val yNorm = ((v - yMin) / yRange).toFloat().coerceIn(0f, 1f)
                val y = pxTop + (1f - yNorm) * chartH

                drawCircle(Color.White, radius = pointRadius + 1.2f, center = Offset(x, y))
                drawCircle(Color(0xFFD93025), radius = pointRadius, center = Offset(x, y))

                val valueText = formatRupee(v)
                drawContext.canvas.nativeCanvas.drawText(valueText, x, y - 10f, textPaint)

                if (i % labelStep == 0 || i == data.lastIndex) {
                    val lbl = data[i].label
                    drawContext.canvas.nativeCanvas.drawText(lbl, x, pxTop + chartH + 18f + textPaint.textSize / 2f, textPaint)
                }
            }

            // tooltip handling unchanged
            selectedIndex?.let { idx ->
                if (idx !in data.indices) return@let
                val x = tooltipOffset.x
                val y = tooltipOffset.y
                val tooltipText = "${data[idx].label}: ${formatRupee(data[idx].value)}"
                val paint = android.graphics.Paint().apply {
                    isAntiAlias = true
                    textSize = (12 * density.fontScale * density.density)
                    color = android.graphics.Color.WHITE
                }
                val textWidth = paint.measureText(tooltipText)
                val padding = 8f
                val boxW = textWidth + padding * 2
                val boxH = paint.fontMetrics.run { descent - ascent } + padding
                val boxLeft = (x - boxW / 2f).coerceIn(pxLeft, pxLeft + chartW - boxW)
                val boxTop = (y - boxH - 12f).coerceAtLeast(pxTop)

                drawRoundRect(
                    color = Color(0xFF222222),
                    topLeft = Offset(boxLeft, boxTop),
                    size = androidx.compose.ui.geometry.Size(boxW, boxH),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawContext.canvas.nativeCanvas.drawText(tooltipText, boxLeft + padding, boxTop + padding - paint.fontMetrics.ascent, paint)
            }
        }
    }
}

private fun formatRupee(value: Double): String {
    val df = DecimalFormat("#,###")
    val v = value.toLong()
    return "₹${df.format(v)}"
}
