package com.kklorenzotesta.rapidwheel.view.components

import android.util.Log
import androidx.compose.animation.animateColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kklorenzotesta.rapidwheel.R
import com.kklorenzotesta.rapidwheel.view.ui.theme.DarkOpaque
import com.kklorenzotesta.rapidwheel.view.ui.theme.Opaque
import com.kklorenzotesta.rapidwheel.viewmodel.ActionsViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun AddActionButton(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    pressed: Boolean = false,
    viewModel: ActionsViewModel = koinViewModel(),
) {
    var highlighted by remember { mutableStateOf(pressed) }
    val actions by viewModel.actions.collectAsStateWithLifecycle()
    val infiniteTransition = rememberInfiniteTransition("border-color")
    val plusColor by animateColorAsState(
        if (highlighted) tint else DarkOpaque.compositeOver(tint),
        animationSpec =
            tween(
                durationMillis = 1000,
                easing = FastOutSlowInEasing,
            ),
    )
    val borderColor by if (actions.isEmpty()) {
        infiniteTransition.animateColor(
            initialValue = Opaque.compositeOver(tint).copy(alpha = 0f),
            targetValue = Opaque.compositeOver(tint),
            animationSpec =
                infiniteRepeatable(
                    animation =
                        tween(
                            durationMillis = 2000,
                            easing = FastOutSlowInEasing,
                        ),
                    repeatMode = RepeatMode.Reverse,
                ),
        )
    } else {
        animateColorAsState(
            if (highlighted) {
                Opaque.compositeOver(tint)
            } else {
                Opaque
                    .compositeOver(tint)
                    .copy(alpha = 0f)
            },
            animationSpec =
                tween(
                    durationMillis = 2000,
                    easing = FastOutSlowInEasing,
                ),
        )
    }
    LaunchedEffect(actions.isEmpty()) {
        highlighted = actions.isEmpty()
    }
    LaunchedEffect(pressed) {
        highlighted = pressed
    }
    Box(
        modifier =
            modifier
                .clip(CircleShape)
                .border(3.dp, borderColor, CircleShape),
    ) {
        Icon(
            painter = painterResource(R.drawable.add_24px),
            contentDescription = "",
            modifier =
                Modifier
                    .fillMaxWidth(0.6f)
                    .fillMaxHeight(0.6f)
                    .align(Alignment.Center),
            tint = plusColor,
        )
    }
}
