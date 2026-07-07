package com.kklorenzotesta.rapidwheel.view.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kklorenzotesta.rapidwheel.model.DisplayableAction
import com.kklorenzotesta.rapidwheel.view.ui.theme.ActionButtonSize

@Composable
fun ActionButton(
    action: DisplayableAction,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = action.painterGenerator(),
        contentDescription = action.name,
        modifier = modifier.size(ActionButtonSize),
    )
}
