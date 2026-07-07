package com.kklorenzotesta.rapidwheel.view.components

import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidthIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kklorenzotesta.rapidwheel.view.components.editor.ActionsEditor
import com.kklorenzotesta.rapidwheel.view.components.wheel.computeActionButtonPosition
import com.kklorenzotesta.rapidwheel.view.components.wheel.computeActionButtonStartingPosition
import com.kklorenzotesta.rapidwheel.view.components.wheel.computeLabelPosition
import com.kklorenzotesta.rapidwheel.view.components.wheel.handleWheelActivityGestures
import com.kklorenzotesta.rapidwheel.view.ui.theme.ActionButtonSize
import com.kklorenzotesta.rapidwheel.view.ui.theme.Opaque
import com.kklorenzotesta.rapidwheel.viewmodel.ActionsViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WheelActivityLayout(
    onCloseActivity: () -> Unit,
    modifier: Modifier = Modifier,
    actionsViewModel: ActionsViewModel = koinViewModel(),
) {
    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }
    val displayableActions = actionsViewModel.displayableActions.collectAsStateWithLifecycle()
    var addActionButtonBounds by remember { mutableStateOf<Rect?>(null) }
    var bottomCircleBounds by remember { mutableStateOf<Rect?>(null) }
    var addActionButtonIsPressed by remember { mutableStateOf(false) }
    var actionButtonPressed by remember { mutableStateOf<Int?>(null) }
    val bottomCircleReservedHeightPercentage =
        if (LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE) 0.4f else 0.2f
    val density = LocalDensity.current
    val actionsSize = displayableActions.value.size
    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxSize()
                .background(Opaque)
                .pointerInput(displayableActions.value) {
                    awaitEachGesture {
                        handleWheelActivityGestures(
                            bottomCircleReservedHeightPercentage,
                            addActionButtonBounds,
                            displayableActions.value.size,
                            onCloseActivity,
                            { actionButtonPressed = it },
                            { addActionButtonIsPressed = it },
                            { showBottomSheet = true },
                            {
                                actionButtonPressed?.let { index ->
                                    actionsViewModel.executeAction(
                                        displayableActions.value[index].action,
                                    )
                                    onCloseActivity()
                                }
                            },
                        )
                    }
                },
    ) {
        BottomCircleView(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(if (LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE) 0.4f else 0.2f)
                    .align(Alignment.BottomCenter)
                    .onGloballyPositioned { position ->
                        bottomCircleBounds = Rect(position.positionInParent(), position.size.toSize())
                    },
        )
        AddActionButton(
            modifier =
                Modifier
                    .fillMaxWidth(0.15f)
                    .aspectRatio(1f)
                    .align(Alignment.BottomCenter)
                    .offset(
                        0.dp,
                        (-30).dp,
                    ).onGloballyPositioned { position ->
                        addActionButtonBounds =
                            Rect(
                                position.positionInParent(),
                                position.size.toSize(),
                            )
                    },
            pressed = addActionButtonIsPressed,
            tint = Color.White,
        )
        val currentButtonPressed = actionButtonPressed
        if (currentButtonPressed != null) {
            var labelWidth by remember { mutableIntStateOf(0) }
            val labelOffsets =
                remember(
                    bottomCircleBounds,
                    actionsSize,
                    currentButtonPressed,
                    bottomCircleReservedHeightPercentage,
                ) {
                    bottomCircleBounds?.let { bounds ->
                        with(density) {
                            computeLabelPosition(
                                actionsSize,
                                currentButtonPressed,
                                maxHeight,
                                bottomCircleReservedHeightPercentage,
                                bounds,
                            )
                        }
                    }
                }
            Text(
                displayableActions.value[currentButtonPressed].name,
                modifier =
                    Modifier.offset {
                        IntOffset(
                            x = (labelOffsets?.x?.toInt() ?: 0) - (labelWidth / 2),
                            y = labelOffsets?.y?.toInt() ?: 0,
                        )
                    },
                color = Color.White,
                onTextLayout = { result ->
                    labelWidth = result.size.width
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Row(
            modifier =
                Modifier
                    .padding(horizontal = ActionButtonSize / 2)
                    .offset(y = (maxHeight * (1f - bottomCircleReservedHeightPercentage)) - (ActionButtonSize / 2)),
        ) {
            displayableActions.value.forEachIndexed { index, action ->
                key(action.action.uniqueKey()) {
                    var firstAnimationDone by remember { mutableStateOf(false) }
                    val offsets =
                        remember(
                            bottomCircleBounds,
                            actionButtonPressed,
                            firstAnimationDone,
                            index,
                        ) {
                            bottomCircleBounds?.let { bounds ->
                                with(density) {
                                    if (firstAnimationDone) {
                                        computeActionButtonPosition(
                                            actionsSize,
                                            index,
                                            actionButtonPressed ?: index,
                                            bounds,
                                        )
                                    } else {
                                        computeActionButtonStartingPosition(
                                            actionsSize,
                                            index,
                                            bounds,
                                        )
                                    }
                                }
                            }
                        }
                    val offsetX by animateFloatAsState(
                        targetValue = offsets?.x ?: 0f,
                        animationSpec = tween(durationMillis = 300),
                    )
                    val offsetY by animateFloatAsState(
                        targetValue = offsets?.y ?: 0f,
                        animationSpec = tween(durationMillis = 300),
                    )
                    LaunchedEffect(bottomCircleBounds) {
                        firstAnimationDone = bottomCircleBounds != null
                    }
                    ActionButton(
                        action,
                        modifier =
                            Modifier
                                .weight(1f)
                                .offset {
                                    IntOffset(
                                        x = offsetX.toInt(),
                                        y = offsetY.toInt(),
                                    )
                                }.requiredWidthIn(min = ActionButtonSize),
                    )
                }
            }
        }
    }
    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState,
            modifier = Modifier.fillMaxHeight(),
        ) {
            ActionsEditor()
        }
    }
}
