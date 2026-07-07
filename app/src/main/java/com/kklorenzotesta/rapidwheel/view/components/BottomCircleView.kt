package com.kklorenzotesta.rapidwheel.view.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.kklorenzotesta.rapidwheel.view.ui.theme.DarkOpaque

@Composable
fun BottomCircleView(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val oneForthWidth = size.width / 4
        val oneForthHeight = size.height / 4
        drawRect(
            color = DarkOpaque,
            size = size.copy(width = size.width, height = oneForthHeight),
            topLeft = Offset(0f, size.height - oneForthHeight),
        )
        drawArc(
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            color = DarkOpaque,
            size = Size(size.width + (2 * oneForthWidth), size.height + (2 * oneForthHeight)),
            topLeft = Offset(-oneForthWidth, 0f),
        )
    }
}
