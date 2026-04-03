package com.pomodoro.timer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun PomoIcon(
    completed: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    Canvas(modifier = modifier.size(size)) {
        drawPomoFace(completed)
    }
}

private fun DrawScope.drawPomoFace(completed: Boolean) {
    val cx = this.size.width / 2f
    val cy = this.size.height * 0.6f
    val r = this.size.width * 0.38f

    // Shadow
    drawOval(
        color = Color(0x20000000),
        topLeft = Offset(cx - r * 0.9f, cy + r * 0.75f),
        size = Size(r * 1.8f, r * 0.25f)
    )

    // Body
    val bodyColor = if (completed) Color(0xFFFF6A20) else Color(0xFFE8CC40)
    drawCircle(color = bodyColor, radius = r, center = Offset(cx, cy))

    // Highlight
    val hlColor = if (completed) Color(0xFFFFAA70) else Color(0xFFFAEA80)
    drawCircle(color = hlColor, radius = r * 0.22f, center = Offset(cx - r * 0.22f, cy - r * 0.24f))

    // Left leaf
    val leafColor = Color(0xFF3DAA40)
    val lp1 = Path().apply {
        moveTo(cx, cy - r * 0.88f)
        cubicTo(cx - r * 0.45f, cy - r * 1.45f, cx - r * 0.85f, cy - r * 0.75f, cx, cy - r * 0.72f)
        close()
    }
    drawPath(lp1, leafColor)

    // Right leaf
    val lp2 = Path().apply {
        moveTo(cx, cy - r * 0.88f)
        cubicTo(cx + r * 0.45f, cy - r * 1.45f, cx + r * 0.85f, cy - r * 0.75f, cx, cy - r * 0.72f)
        close()
    }
    drawPath(lp2, leafColor)

    // Stem
    drawOval(
        color = leafColor,
        topLeft = Offset(cx - r * 0.065f, cy - r * 1.36f),
        size = Size(r * 0.13f, r * 0.52f)
    )

    // Eyes
    val eyeColor = Color(0xFF5A2A08)
    val eyeR = r * 0.09f
    val eyeY = cy - r * 0.04f
    drawCircle(eyeColor, eyeR, Offset(cx - r * 0.21f, eyeY))
    drawCircle(eyeColor, eyeR, Offset(cx + r * 0.21f, eyeY))

    // Mouth
    val mouthPath = Path().apply {
        if (completed) {
            moveTo(cx - r * 0.2f, cy + r * 0.18f)
            quadraticTo(cx, cy + r * 0.36f, cx + r * 0.2f, cy + r * 0.18f)
        } else {
            // sad/neutral
            moveTo(cx - r * 0.18f, cy + r * 0.32f)
            quadraticTo(cx, cy + r * 0.16f, cx + r * 0.18f, cy + r * 0.32f)
        }
    }
    drawPath(mouthPath, eyeColor, style = Stroke(width = r * 0.09f))
}
