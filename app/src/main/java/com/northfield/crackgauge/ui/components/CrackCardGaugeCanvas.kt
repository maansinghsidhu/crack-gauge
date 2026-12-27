package com.northfield.crackgauge.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.crackgauge.R
import com.northfield.crackgauge.domain.CrackOrientation
import com.northfield.crackgauge.domain.StructuralTriageEngine
import com.northfield.crackgauge.ui.theme.IbmPlexMonoFamily
import com.northfield.crackgauge.ui.theme.TerracottaBrandStroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val ComparatorReferenceBars = listOf(0.2, 0.5, 1.0, 1.5, 2.5, 3.5, 5.0, 8.0)

@Composable
fun CrackCardGaugeCanvas(
    widthMm: Double,
    shearAngleDeg: Int,
    orientation: CrackOrientation,
    preferMetric: Boolean,
    onWidthChanged: (Double) -> Unit,
    modifier: Modifier = Modifier,
    transparentOverlay: Boolean = false,
) {
    val haptic = LocalHapticFeedback.current
    val currentBand = StructuralTriageEngine.classifyWidthBand(widthMm)
    var previousBand by remember { mutableStateOf(currentBand) }
    LaunchedEffect(currentBand) {
        if (currentBand != previousBand) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            previousBand = currentBand
        }
    }

    val textMeasurer = rememberTextMeasurer()
    val scheme = MaterialTheme.colorScheme
    val gridColor = if (transparentOverlay) {
        Color.White.copy(alpha = 0.24f)
    } else {
        scheme.outlineVariant.copy(alpha = 0.65f)
    }
    val cardBg = if (transparentOverlay) {
        Color(0x8812161A)
    } else {
        scheme.surfaceContainer
    }
    val labelColor = if (transparentOverlay) Color.White else scheme.onSurface
    val strokeAccent = if (transparentOverlay) Color(0xFFFF8A5B) else TerracottaBrandStroke
    val textAccent = if (transparentOverlay) Color(0xFFFF8A5B) else scheme.primary
    val vectorColor = if (transparentOverlay) Color(0xFF73C6E8) else scheme.secondary

    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, scheme.outlineVariant, MaterialTheme.shapes.medium)
            .background(cardBg, MaterialTheme.shapes.medium)
            .padding(12.dp),
    ) {
        CanvasHeaderRow(
            widthMm = widthMm,
            shearAngleDeg = shearAngleDeg,
            preferMetric = preferMetric,
            labelColor = labelColor,
            accentColor = textAccent,
        )

        CrackCardCanvasViewport(
            widthMm = widthMm,
            shearAngleDeg = shearAngleDeg,
            orientation = orientation,
            gridColor = gridColor,
            labelColor = labelColor,
            accentColor = strokeAccent,
            textAccentColor = textAccent,
            vectorColor = vectorColor,
            textMeasurer = textMeasurer,
            onWidthChanged = onWidthChanged,
        )
    }
}

@Composable
private fun CrackCardCanvasViewport(
    widthMm: Double,
    shearAngleDeg: Int,
    orientation: CrackOrientation,
    gridColor: Color,
    labelColor: Color,
    accentColor: Color,
    textAccentColor: Color,
    vectorColor: Color,
    textMeasurer: TextMeasurer,
    onWidthChanged: (Double) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(192.dp)
            .padding(top = 8.dp)
            .testTag("crack_card_canvas")
            .semantics {
                contentDescription =
                    "Crack comparator ruler set to ${formatMetric(widthMm)} millimeters " +
                    "at $shearAngleDeg degrees for ${orientation.label}"
            }
            .pointerInput(widthMm) {
                detectHorizontalDragGestures { _, dragAmount ->
                    val deltaMm = (dragAmount / size.width.coerceAtLeast(1)) * 10.0
                    val next = ((widthMm + deltaMm).coerceIn(0.1, 10.0) * 10.0).roundToInt() / 10.0
                    onWidthChanged(next)
                }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawBlueprintGrid(gridColor)
            drawComparatorBars(
                selectedWidthMm = widthMm,
                baseColor = labelColor,
                activeColor = accentColor,
                labelAccentColor = textAccentColor,
                textMeasurer = textMeasurer,
            )
            drawShearVectorDial(
                spec = ShearDialSpec(
                    widthMm = widthMm,
                    shearAngleDeg = shearAngleDeg,
                    orientation = orientation,
                    vectorColor = vectorColor,
                    accentColor = accentColor,
                    labelColor = labelColor,
                ),
                textMeasurer = textMeasurer,
            )
        }
    }
}

@Composable
private fun CanvasHeaderRow(
    widthMm: Double,
    shearAngleDeg: Int,
    preferMetric: Boolean,
    labelColor: Color,
    accentColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.canvas_header_title),
            style = MaterialTheme.typography.labelMedium,
            color = labelColor,
        )
        val displayWidth = if (preferMetric) {
            "${formatMetric(widthMm)} mm"
        } else {
            "${formatInch(widthMm / 25.4)} in"
        }
        Text(
            text = "$displayWidth · $shearAngleDeg°",
            style = MaterialTheme.typography.labelMedium,
            color = accentColor,
        )
    }
}

private fun DrawScope.drawBlueprintGrid(gridColor: Color) {
    val step = 18.dp.toPx()
    var x = 0f
    while (x <= size.width) {
        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 0.7f)
        x += step
    }
    var y = 0f
    while (y <= size.height) {
        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 0.7f)
        y += step
    }
}

private fun DrawScope.drawComparatorBars(
    selectedWidthMm: Double,
    baseColor: Color,
    activeColor: Color,
    labelAccentColor: Color,
    textMeasurer: TextMeasurer,
) {
    val rulerWidth = size.width * 0.56f
    val rowHeight = size.height / ComparatorReferenceBars.size
    val pxPerMm = 3.2.dp.toPx()

    ComparatorReferenceBars.forEachIndexed { index, mm ->
        val centerY = rowHeight * index + rowHeight * 0.5f
        val isNearest = ComparatorReferenceBars.minByOrNull { kotlin.math.abs(it - selectedWidthMm) } == mm
        val strokePx = (mm.toFloat() * pxPerMm).coerceAtLeast(1.2f)
        val color = if (isNearest) activeColor else baseColor.copy(alpha = 0.8f)
        val textColor = if (isNearest) labelAccentColor else baseColor.copy(alpha = 0.88f)

        drawLine(
            color = color,
            start = Offset(10.dp.toPx(), centerY),
            end = Offset(rulerWidth - 42.dp.toPx(), centerY),
            strokeWidth = strokePx,
            cap = StrokeCap.Butt,
        )

        val labelLayout = textMeasurer.measure(
            text = "${formatMetric(mm)}mm",
            style = TextStyle(
                fontFamily = IbmPlexMonoFamily,
                fontSize = 10.sp,
                color = textColor,
                fontFeatureSettings = "tnum",
            ),
        )
        drawText(
            textLayoutResult = labelLayout,
            topLeft = Offset(
                x = rulerWidth - 38.dp.toPx(),
                y = centerY - labelLayout.size.height / 2f,
            ),
        )
    }

    val caliperX = ((selectedWidthMm / 10.0).toFloat().coerceIn(0.02f, 1.0f)) * (rulerWidth - 48.dp.toPx())
    drawLine(
        color = activeColor,
        start = Offset(10.dp.toPx() + caliperX, 4.dp.toPx()),
        end = Offset(10.dp.toPx() + caliperX, size.height - 4.dp.toPx()),
        strokeWidth = 2.dp.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
    )
}

private data class ShearDialSpec(
    val widthMm: Double,
    val shearAngleDeg: Int,
    val orientation: CrackOrientation,
    val vectorColor: Color,
    val accentColor: Color,
    val labelColor: Color,
)

private fun DrawScope.drawShearVectorDial(
    spec: ShearDialSpec,
    textMeasurer: TextMeasurer,
) {
    val dialCenter = Offset(size.width * 0.79f, size.height * 0.44f)
    val radius = (size.height * 0.34f).coerceAtMost(size.width * 0.17f)

    drawCircle(
        color = spec.vectorColor.copy(alpha = 0.25f),
        radius = radius,
        center = dialCenter,
        style = Stroke(width = 2.dp.toPx()),
    )
    drawLine(
        color = spec.labelColor.copy(alpha = 0.35f),
        start = Offset(dialCenter.x - radius, dialCenter.y),
        end = Offset(dialCenter.x + radius, dialCenter.y),
        strokeWidth = 1.dp.toPx(),
    )
    drawLine(
        color = spec.labelColor.copy(alpha = 0.35f),
        start = Offset(dialCenter.x, dialCenter.y - radius),
        end = Offset(dialCenter.x, dialCenter.y + radius),
        strokeWidth = 1.dp.toPx(),
    )

    val crackStroke = (spec.widthMm.toFloat() * 2.1.dp.toPx()).coerceIn(2.dp.toPx(), 11.dp.toPx())
    drawCrackPatternInDial(dialCenter, radius, crackStroke, spec)

    val angleTag = textMeasurer.measure(
        text = "${spec.shearAngleDeg}°",
        style = TextStyle(
            fontFamily = IbmPlexMonoFamily,
            fontSize = 11.sp,
            color = spec.vectorColor,
            fontFeatureSettings = "tnum",
        ),
    )
    drawText(
        textLayoutResult = angleTag,
        topLeft = Offset(dialCenter.x - angleTag.size.width / 2f, dialCenter.y + radius + 4.dp.toPx()),
    )
}

private fun DrawScope.drawCrackPatternInDial(
    dialCenter: Offset,
    radius: Float,
    crackStroke: Float,
    spec: ShearDialSpec,
) {
    val accentColor = spec.accentColor
    when (spec.orientation) {
        CrackOrientation.STAIR_STEP_MORTAR -> {
            val path = Path().apply {
                val left = dialCenter.x - radius * 0.78f
                val bottom = dialCenter.y + radius * 0.65f
                val stepX = (radius * 1.56f) / 3f
                val stepY = (radius * 1.30f) / 3f
                moveTo(left, bottom)
                lineTo(left + stepX, bottom)
                lineTo(left + stepX, bottom - stepY)
                lineTo(left + stepX * 2f, bottom - stepY)
                lineTo(left + stepX * 2f, bottom - stepY * 2f)
                lineTo(left + stepX * 3f, bottom - stepY * 2f)
                lineTo(left + stepX * 3f, bottom - stepY * 3f)
            }
            drawPath(path = path, color = accentColor, style = Stroke(width = crackStroke))
        }
        CrackOrientation.MAP_CRAZING -> {
            drawLine(
                color = accentColor,
                start = Offset(dialCenter.x - radius * 0.6f, dialCenter.y - radius * 0.4f),
                end = Offset(dialCenter.x + radius * 0.5f, dialCenter.y + radius * 0.3f),
                strokeWidth = crackStroke * 0.65f,
            )
            drawLine(
                color = accentColor,
                start = Offset(dialCenter.x - radius * 0.2f, dialCenter.y + radius * 0.6f),
                end = Offset(dialCenter.x + radius * 0.4f, dialCenter.y - radius * 0.5f),
                strokeWidth = crackStroke * 0.65f,
            )
        }
        else -> {
            val rad = spec.shearAngleDeg.toDouble() * PI / 180.0
            val dx = (cos(rad) * radius * 0.85f).toFloat()
            val dy = (sin(rad) * radius * 0.85f).toFloat()
            drawLine(
                color = accentColor,
                start = Offset(dialCenter.x - dx, dialCenter.y + dy),
                end = Offset(dialCenter.x + dx, dialCenter.y - dy),
                strokeWidth = crackStroke,
                cap = StrokeCap.Round,
            )
        }
    }
}

private fun formatMetric(value: Double): String {
    val rounded = (value * 10.0).roundToInt() / 10.0
    return rounded.toString()
}

private fun formatInch(value: Double): String {
    val rounded = (value * 1000.0).roundToInt() / 1000.0
    return rounded.toString()
}
