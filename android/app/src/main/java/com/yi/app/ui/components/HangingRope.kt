package com.yi.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yi.app.ui.theme.YiColors

/**
 * 从上方一点分开两条绳,垂到签顶
 */
@Composable
fun HangingRope(
    modifier: Modifier = Modifier,
    length: Dp = 44.dp,
) {
    Box(
        modifier = modifier
            .width(40.dp)
            .height(length),
    ) {
        Canvas(modifier = Modifier.width(40.dp).height(length)) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val spread = 9f * this.density

            val left = Path().apply {
                moveTo(cx - 0.5f, 3f)
                quadraticBezierTo(
                    cx - spread * 0.3f, h * 0.5f,
                    cx - spread, h
                )
            }
            val right = Path().apply {
                moveTo(cx + 0.5f, 3f)
                quadraticBezierTo(
                    cx + spread * 0.3f, h * 0.5f,
                    cx + spread, h
                )
            }

            val stroke = Stroke(width = 1.6f * this.density)
            drawPath(left, YiColors.Rope, style = stroke)
            drawPath(right, YiColors.Rope, style = stroke)

            val shadowStroke = Stroke(
                width = 0.5f * this.density,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 3f))
            )
            drawPath(left, YiColors.RopeShadow, style = shadowStroke, alpha = 0.65f)
            drawPath(right, YiColors.RopeShadow, style = shadowStroke, alpha = 0.65f)

            drawOval(
                YiColors.Rope,
                topLeft = Offset(cx - 3.5f, 0f),
                size = androidx.compose.ui.geometry.Size(7f, 4f)
            )
        }
    }
}
