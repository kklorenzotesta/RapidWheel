package com.kklorenzotesta.rapidwheel.view.components.wheel

import android.util.Log
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kklorenzotesta.rapidwheel.view.ui.theme.ActionButtonSize
import kotlin.math.absoluteValue
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

data class ComputedOffsets(
    val x: Float,
    val y: Float,
)

fun Density.computeLabelPosition(
    actionsSize: Int,
    index: Int,
    maxHeight: Dp,
    bottomCircleReservedHeightPercentage: Float,
    bounds: Rect,
): ComputedOffsets {
    val itemsWidth = itemsWidth(actionsSize, bounds)
    val targetOffsetX =
        (ActionButtonSize.toPx() / 2) + (itemsWidth * index) + (itemsWidth / 2)
    val posY =
        getPositiveY(
            ((itemsWidth * index) + ActionButtonSize.toPx() / 2 + itemsWidth / 2 - (bounds.width / 2)),
            bounds,
        )
    val targetOffsetY =
        (maxHeight.toPx() * (1f - bottomCircleReservedHeightPercentage)) - ActionButtonSize.toPx() + posY
    return ComputedOffsets(
        x = targetOffsetX,
        y = targetOffsetY,
    )
}

fun Density.computeActionButtonPosition(
    actionsSize: Int,
    index: Int,
    currentPressedIndex: Int,
    bounds: Rect,
): ComputedOffsets {
    // spacing is zero on the selected item or on the extremes when a non-adjacent element is selected
    // otherwise its linearly reduced based on the distance from the selected element
    val spacing =
        if (index == currentPressedIndex || (index == 0 && currentPressedIndex != 1) ||
            (index == actionsSize - 1 && currentPressedIndex != index - 1)
        ) {
            0f
        } else {
            (
                (ActionButtonSize.toPx() / 2) *
                    (1 - ((index - currentPressedIndex).toFloat().absoluteValue / actionsSize))
            )
        }
    val itemsWidth = itemsWidth(actionsSize, bounds)
    val boundedSpacing =
        if (index == 0 || index == actionsSize - 1) {
            min(
                spacing,
                ActionButtonSize.toPx() * 1 / 3,
            )
        } else {
            spacing
        }
    val targetOffsetX = if (index < currentPressedIndex) -boundedSpacing else boundedSpacing
    val targetOffsetY =
        getPositiveY(
            ((itemsWidth * index) + ActionButtonSize.toPx() / 2 + itemsWidth / 2 + targetOffsetX - (bounds.width / 2)),
            bounds,
        )
    return ComputedOffsets(targetOffsetX, targetOffsetY)
}

fun Density.computeActionButtonStartingPosition(
    actionsSize: Int,
    index: Int,
    bounds: Rect,
): ComputedOffsets {
    val itemsWidth = itemsWidth(actionsSize, bounds)
    val firstOffsetX =
        bounds.width / 2 - ((itemsWidth * index) + ActionButtonSize.toPx())
    return ComputedOffsets(firstOffsetX, 0f)
}

private fun getPositiveY(
    x: Float,
    bounds: Rect?,
): Float =
    if (bounds != null) {
        (
            (bounds.height / 2.0) - (
                ((bounds.height / 2.0) / (bounds.width * 1.25 / 2.0)) *
                    sqrt(
                        (bounds.width * 1.25 / 2.0).pow(2) -
                            x.toDouble().pow(
                                2,
                            ),
                    )
            )
        ).toFloat()
    } else {
        0f
    }

private fun Density.itemsWidth(
    actionsSize: Int,
    bounds: Rect,
): Float = (bounds.width - ActionButtonSize.toPx()) / actionsSize
