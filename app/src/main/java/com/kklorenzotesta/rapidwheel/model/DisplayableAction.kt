package com.kklorenzotesta.rapidwheel.model

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter

data class DisplayableAction(
    val action: Action,
    val name: String,
    val painterGenerator: @Composable () -> Painter,
)
