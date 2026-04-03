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
import androidx.compose.ui.unit.dp
import com.pomodoro.timer.ui.theme.TomatoHighlight
import com.pomodoro.timer.ui.theme.TomatoLeafGreen
import com.pomodoro.timer.ui.theme.TomatoOrange

@Composable
fun TomatoMascot(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(64.dp)) {
        drawTomato()
    }
}

private fun DrawScope.drawTomato() {
    val cx = size.width / 2f
    val cy = size.height * 0.58f
    val radius = size.width * 0.42f

    // Shadow
    drawOval(
        color = Color(0x30000000),
        topLeft = Offset(cx - radius * 0.9f, cy + radius * 0.7f),
        size = Size(radius * 1.8f, radius * 0.3f)
    )

    // Body
    drawCircle(color = TomatoOrange, radius = radius, center = Offset(cx, cy))

    // Highlight
    drawCircle(
        color = TomatoHighlight,
        radius = radius * 0.25f,
        center = Offset(cx - radius * 0.25f, cy - radius * 0.25f)
    )

    // Left leaf
    val leafPath = Path().apply {
        moveTo(cx, cy - radius * 0.9f)
        cubicTo(
            cx - radius * 0.5f, cy - radius * 1.5f,
            cx - radius * 0.9f, cy - radius * 0.8f,
            cx, cy - radius * 0.75f
        )
        close()
    }
    drawPath(leafPath, color = TomatoLeafGreen)

    // Right leaf
    val leafPath2 = Path().apply {
        moveTo(cx, cy - radius * 0.9f)
        cubicTo(
            cx + radius * 0.5f, cy - radius * 1.5f,
            cx + radius * 0.9f, cy - radius * 0.8f,
            cx, cy - radius * 0.75f
        )
        close()
    }
    drawPath(leafPath2, color = TomatoLeafGreen)

    // Center stem
    drawOval(
        color = TomatoLeafGreen,
        topLeft = Offset(cx - radius * 0.07f, cy - radius * 1.4f),
        size = Size(radius * 0.14f, radius * 0.55f)
    )

    // Eyes
    val eyeY = cy - radius * 0.05f
    val eyeRadius = radius * 0.1f
    drawCircle(color = Color(0xFF5C3010), radius = eyeRadius, center = Offset(cx - radius * 0.22f, eyeY))
    drawCircle(color = Color(0xFF5C3010), radius = eyeRadius, center = Offset(cx + radius * 0.22f, eyeY))

    // Smile (quadratic bezier)
    val smilePath = Path().apply {
        moveTo(cx - radius * 0.2f, cy + radius * 0.18f)
        quadraticTo(cx, cy + radius * 0.38f, cx + radius * 0.2f, cy + radius * 0.18f)
    }
    drawPath(
        smilePath,
        color = Color(0xFF5C3010),
        style = Stroke(width = radius * 0.08f)
    )
}
