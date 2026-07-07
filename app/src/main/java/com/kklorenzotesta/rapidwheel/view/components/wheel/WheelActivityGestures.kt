package com.kklorenzotesta.rapidwheel.view.components.wheel

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import com.kklorenzotesta.rapidwheel.view.ui.theme.ActionButtonSize
import kotlin.math.floor
import kotlin.math.min

suspend fun AwaitPointerEventScope.handleWheelActivityGestures(
    bottomCircleReservedHeightPercentage: Float,
    addActionButtonBounds: Rect?,
    actionsCount: Int,
    closeActivity: () -> Unit,
    setActionButtonPressed: (Int?) -> Unit,
    setAddActionButtonIsPressed: (Boolean) -> Unit,
    showBottomSheet: () -> Unit,
    executePressedAction: () -> Unit,
): Nothing {
    while (true) {
        val event = awaitPointerEvent()
        event.changes.firstOrNull()?.let { pointer ->
            val upperAreaIsPressed =
                pointer.position.y < size.height * (1f - bottomCircleReservedHeightPercentage - 0.1f)
            val addActionButtonIsPressed =
                addActionButtonBounds?.contains(
                    pointer.position,
                ) == true
            setAddActionButtonIsPressed(addActionButtonIsPressed)
            if (upperAreaIsPressed) {
                setActionButtonPressed(null)
                if (!pointer.pressed) {
                    closeActivity()
                }
            } else {
                if (addActionButtonIsPressed) {
                    setActionButtonPressed(null)
                    if (!pointer.pressed) {
                        showBottomSheet()
                        setAddActionButtonIsPressed(false)
                    }
                } else {
                    if (pointer.pressed) {
                        val perActionWidth =
                            (size.width - ActionButtonSize.toPx()) / actionsCount
                        if (pointer.position.x < ActionButtonSize.toPx() / 2) {
                            setActionButtonPressed(0)
                        } else {
                            setActionButtonPressed(
                                min(
                                    floor(
                                        (pointer.position.x - (ActionButtonSize.toPx() / 2)) /
                                            perActionWidth,
                                    ).toInt(),
                                    actionsCount - 1,
                                ),
                            )
                        }
                    } else {
                        executePressedAction()
                        setActionButtonPressed(null)
                    }
                }
            }
        }
    }
}
