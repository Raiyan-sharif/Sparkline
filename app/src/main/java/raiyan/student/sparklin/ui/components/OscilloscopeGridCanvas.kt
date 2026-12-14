package raiyan.student.sparklin.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import raiyan.student.sparklin.model.Direction
import raiyan.student.sparklin.model.GridTile
import raiyan.student.sparklin.model.SectorGrid
import raiyan.student.sparklin.model.TileType
import raiyan.student.sparklin.ui.theme.OscilloscopeColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun OscilloscopeGridCanvas(
    grid: SectorGrid,
    selectedCell: Pair<Int, Int>?,
    onCellClick: (Int, Int) -> Unit,
    onCellLongClick: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseProgress"
    )

    val glowAlphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(OscilloscopeColors.OscilloscopeBg)
            .pointerInput(grid.width, grid.height) {
                detectTapGestures(
                    onTap = { offset ->
                        val cellWidth = size.width / grid.width
                        val cellHeight = size.height / grid.height
                        val gx = (offset.x / cellWidth).toInt().coerceIn(0, grid.width - 1)
                        val gy = (offset.y / cellHeight).toInt().coerceIn(0, grid.height - 1)
                        onCellClick(gx, gy)
                    },
                    onLongPress = { offset ->
                        val cellWidth = size.width / grid.width
                        val cellHeight = size.height / grid.height
                        val gx = (offset.x / cellWidth).toInt().coerceIn(0, grid.width - 1)
                        val gy = (offset.y / cellHeight).toInt().coerceIn(0, grid.height - 1)
                        onCellLongClick(gx, gy)
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellW = size.width / grid.width
            val cellH = size.height / grid.height

            // 1. Draw Blueprint Graph Sub-grid
            drawBlueprintGrid(grid.width, grid.height, cellW, cellH)

            // 2. Draw Selected Cell Highlight
            selectedCell?.let { (sx, sy) ->
                drawRect(
                    color = OscilloscopeColors.TraceCyanGlow,
                    topLeft = Offset(sx * cellW, sy * cellH),
                    size = Size(cellW, cellH)
                )
                drawRect(
                    color = OscilloscopeColors.TraceCyan,
                    topLeft = Offset(sx * cellW, sy * cellH),
                    size = Size(cellW, cellH),
                    style = Stroke(width = 3.dp.toPx())
                )
            }

            // 3. Draw Grid Tiles
            for (x in 0 until grid.width) {
                for (y in 0 until grid.height) {
                    val tile = grid.getTile(x, y)
                    val cellOffset = Offset(x * cellW, y * cellH)
                    val cellCenter = Offset(cellOffset.x + cellW / 2f, cellOffset.y + cellH / 2f)

                    if (tile != null) {
                        drawGridTile(
                            tile = tile,
                            center = cellCenter,
                            size = Size(cellW, cellH),
                            pulseProgress = pulseAnim,
                            glowAlpha = glowAlphaAnim
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawBlueprintGrid(cols: Int, rows: Int, cellW: Float, cellH: Float) {
    val linePaint = OscilloscopeColors.BlueprintGrid
    val strokePx = 1.dp.toPx()

    // Vertical lines
    for (i in 0..cols) {
        val x = i * cellW
        drawLine(
            color = linePaint,
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = strokePx
        )
    }

    // Horizontal lines
    for (j in 0..rows) {
        val y = j * cellH
        drawLine(
            color = linePaint,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = strokePx
        )
    }

    // Intersection crosshairs
    val dotColor = OscilloscopeColors.BlueprintGridSubtle
    val dotRadius = 2.dp.toPx()
    for (i in 0..cols) {
        for (j in 0..rows) {
            drawCircle(
                color = dotColor,
                radius = dotRadius,
                center = Offset(i * cellW, j * cellH)
            )
        }
    }
}

private fun DrawScope.drawGridTile(
    tile: GridTile,
    center: Offset,
    size: Size,
    pulseProgress: Float,
    glowAlpha: Float
) {
    val cellW = size.width
    val cellH = size.height
    val halfW = cellW / 2f
    val halfH = cellH / 2f

    // 1. Heat Overlay Glow
    if (tile.currentHeat > 5f) {
        val heatRatio = (tile.currentHeat / tile.maxHeat).coerceIn(0f, 1f)
        val heatGlowColor = OscilloscopeColors.ThermalRed.copy(alpha = heatRatio * 0.45f * glowAlpha)
        drawCircle(
            color = heatGlowColor,
            radius = halfW * 0.9f,
            center = center
        )
    }

    // 2. Tile Base Frame
    val frameColor = when {
        tile.isBlown -> OscilloscopeColors.ThermalRed
        tile.type == TileType.GENERATOR -> OscilloscopeColors.GeneratorGold
        tile.type == TileType.DEMAND -> if (tile.isPowered) OscilloscopeColors.DemandEmerald else OscilloscopeColors.ThermalRed
        tile.currentVoltage > 0f -> OscilloscopeColors.TraceCyan
        else -> OscilloscopeColors.PanelBorder
    }

    drawRect(
        color = frameColor.copy(alpha = 0.25f),
        topLeft = Offset(center.x - halfW * 0.85f, center.y - halfH * 0.85f),
        size = Size(cellW * 0.85f, cellH * 0.85f)
    )

    drawRect(
        color = frameColor,
        topLeft = Offset(center.x - halfW * 0.85f, center.y - halfH * 0.85f),
        size = Size(cellW * 0.85f, cellH * 0.85f),
        style = Stroke(width = 1.5.dp.toPx())
    )

    // 3. Render Vector Traces based on Tile Type & Rotation
    rotate(degrees = tile.rotation * 90f, pivot = center) {
        if (tile.isBlown) {
            drawBlownScorched(center, halfW)
        } else {
            val traceColor = if (tile.currentVoltage > 0f) OscilloscopeColors.TraceCyan else OscilloscopeColors.OffText
            val activeGlow = if (tile.currentVoltage > 0f) OscilloscopeColors.TraceCyan.copy(alpha = glowAlpha) else traceColor

            val strokeWidth = (2.5f + (tile.currentVoltage / 10f).coerceAtMost(4f)).dp.toPx()

            when (tile.type) {
                TileType.WIRE_STRAIGHT -> {
                    drawLine(
                        color = activeGlow,
                        start = Offset(center.x, center.y - halfH),
                        end = Offset(center.x, center.y + halfH),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )
                    if (tile.currentVoltage > 0f) {
                        drawPulseParticle(center.x, center.y - halfH, center.x, center.y + halfH, pulseProgress)
                    }
                }
                TileType.WIRE_CORNER -> {
                    val path = Path().apply {
                        moveTo(center.x, center.y - halfH)
                        lineTo(center.x, center.y)
                        lineTo(center.x + halfW, center.y)
                    }
                    drawPath(
                        path = path,
                        color = activeGlow,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
                TileType.WIRE_CROSS -> {
                    drawLine(color = activeGlow, start = Offset(center.x, center.y - halfH), end = Offset(center.x, center.y + halfH), strokeWidth = strokeWidth)
                    drawLine(color = activeGlow, start = Offset(center.x - halfW, center.y), end = Offset(center.x + halfW, center.y), strokeWidth = strokeWidth)
                }
                TileType.GENERATOR -> {
                    drawCircle(color = OscilloscopeColors.GeneratorGold, radius = halfW * 0.45f, center = center, style = Stroke(width = 2.dp.toPx()))
                    val path = Path().apply {
                        moveTo(center.x - halfW * 0.25f, center.y)
                        lineTo(center.x - halfW * 0.08f, center.y - halfH * 0.25f)
                        lineTo(center.x + halfW * 0.08f, center.y + halfH * 0.25f)
                        lineTo(center.x + halfW * 0.25f, center.y)
                    }
                    drawPath(path = path, color = OscilloscopeColors.GeneratorGold, style = Stroke(width = 2.dp.toPx()))
                }
                TileType.DEMAND -> {
                    val demandColor = if (tile.isPowered) OscilloscopeColors.DemandEmerald else OscilloscopeColors.ThermalRed
                    drawRect(
                        color = demandColor,
                        topLeft = Offset(center.x - halfW * 0.35f, center.y - halfH * 0.35f),
                        size = Size(halfW * 0.7f, halfH * 0.7f),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(color = demandColor, radius = 4.dp.toPx(), center = center)
                }
                TileType.DIODE -> {
                    val path = Path().apply {
                        moveTo(center.x, center.y + halfH)
                        lineTo(center.x, center.y - halfH)
                    }
                    drawPath(path = path, color = activeGlow, style = Stroke(width = strokeWidth))
                    val arrowPath = Path().apply {
                        moveTo(center.x - halfW * 0.25f, center.y + halfH * 0.2f)
                        lineTo(center.x + halfW * 0.25f, center.y + halfH * 0.2f)
                        lineTo(center.x, center.y - halfH * 0.25f)
                        close()
                    }
                    drawPath(path = arrowPath, color = OscilloscopeColors.DiodeBlue)
                }
                TileType.SPLITTER -> {
                    drawLine(color = activeGlow, start = Offset(center.x, center.y + halfH), end = Offset(center.x, center.y), strokeWidth = strokeWidth)
                    drawLine(color = activeGlow, start = Offset(center.x, center.y), end = Offset(center.x, center.y - halfH), strokeWidth = strokeWidth)
                    drawLine(color = activeGlow, start = Offset(center.x, center.y), end = Offset(center.x + halfW, center.y), strokeWidth = strokeWidth)
                    drawLine(color = activeGlow, start = Offset(center.x, center.y), end = Offset(center.x - halfW, center.y), strokeWidth = strokeWidth)
                }
                TileType.CAPACITOR -> {
                    drawLine(color = activeGlow, start = Offset(center.x, center.y - halfH), end = Offset(center.x, center.y - halfH * 0.25f), strokeWidth = strokeWidth)
                    drawLine(color = activeGlow, start = Offset(center.x, center.y + halfH), end = Offset(center.x, center.y + halfH * 0.25f), strokeWidth = strokeWidth)
                    drawLine(color = OscilloscopeColors.CapacitorViolet, start = Offset(center.x - halfW * 0.35f, center.y - halfH * 0.25f), end = Offset(center.x + halfW * 0.35f, center.y - halfH * 0.25f), strokeWidth = 3.dp.toPx())
                    drawLine(color = OscilloscopeColors.CapacitorViolet, start = Offset(center.x - halfW * 0.35f, center.y + halfH * 0.25f), end = Offset(center.x + halfW * 0.35f, center.y + halfH * 0.25f), strokeWidth = 3.dp.toPx())
                }
                TileType.FUSE -> {
                    drawLine(color = activeGlow, start = Offset(center.x, center.y - halfH), end = Offset(center.x, center.y - halfH * 0.3f), strokeWidth = strokeWidth)
                    drawLine(color = activeGlow, start = Offset(center.x, center.y + halfH), end = Offset(center.x, center.y + halfH * 0.3f), strokeWidth = strokeWidth)
                    drawRect(color = OscilloscopeColors.FuseOrange, topLeft = Offset(center.x - halfW * 0.25f, center.y - halfH * 0.3f), size = Size(halfW * 0.5f, halfH * 0.6f), style = Stroke(width = 1.5.dp.toPx()))
                    drawLine(color = OscilloscopeColors.FuseOrange, start = Offset(center.x, center.y - halfH * 0.25f), end = Offset(center.x, center.y + halfH * 0.25f), strokeWidth = 1.dp.toPx())
                }
                TileType.OVERCLOCKER -> {
                    drawCircle(color = OscilloscopeColors.OverclockerCrimson, radius = halfW * 0.4f, center = center, style = Stroke(width = 2.dp.toPx()))
                    val boltPath = Path().apply {
                        moveTo(center.x + 2.dp.toPx(), center.y - halfH * 0.3f)
                        lineTo(center.x - halfW * 0.2f, center.y + 2.dp.toPx())
                        lineTo(center.x, center.y + 2.dp.toPx())
                        lineTo(center.x - 2.dp.toPx(), center.y + halfH * 0.3f)
                        lineTo(center.x + halfW * 0.2f, center.y - 2.dp.toPx())
                        lineTo(center.x, center.y - 2.dp.toPx())
                        close()
                    }
                    drawPath(path = boltPath, color = OscilloscopeColors.OverclockerCrimson)
                }
                TileType.HAZARD_STORM -> {
                    drawCircle(color = OscilloscopeColors.StormCellPurple, radius = halfW * 0.5f, center = center, style = Stroke(width = 2.dp.toPx()))
                }
            }
        }
    }
}

private fun DrawScope.drawPulseParticle(x1: Float, y1: Float, x2: Float, y2: Float, progress: Float) {
    val px = x1 + (x2 - x1) * progress
    val py = y1 + (y2 - y1) * progress
    drawCircle(
        color = Color.White,
        radius = 3.dp.toPx(),
        center = Offset(px, py)
    )
}

private fun DrawScope.drawBlownScorched(center: Offset, radius: Float) {
    val scorchColor = OscilloscopeColors.ThermalRed
    val strokeWidth = 3.dp.toPx()
    val r = radius * 0.4f
    drawLine(color = scorchColor, start = Offset(center.x - r, center.y - r), end = Offset(center.x + r, center.y + r), strokeWidth = strokeWidth)
    drawLine(color = scorchColor, start = Offset(center.x + r, center.y - r), end = Offset(center.x - r, center.y + r), strokeWidth = strokeWidth)
}
