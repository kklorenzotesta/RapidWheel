package com.kklorenzotesta.rapidwheel.view.components.editor

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kklorenzotesta.rapidwheel.R
import com.kklorenzotesta.rapidwheel.model.DisplayableAction
import com.kklorenzotesta.rapidwheel.view.ui.theme.ActionsEditorActionSize
import com.kklorenzotesta.rapidwheel.viewmodel.ActionsViewModel
import org.koin.compose.viewmodel.koinViewModel
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
fun ActionsEditorOrderSection(
    modifier: Modifier = Modifier,
    actionsViewModel: ActionsViewModel = koinViewModel(),
) {
    val actions = actionsViewModel.displayableActions.collectAsStateWithLifecycle()
    // Use this cached version as state so the reorders don't have a flicker effect cause by a
    // delay in the DataStore Update
    var list by remember { mutableStateOf(emptyList<DisplayableAction>()) }
    LaunchedEffect(actions.value, list) {
        if (actions.value.size != list.size) {
            list = actions.value
        }
    }
    val lazyListState = rememberLazyListState()
    val reorderableLazyListState =
        rememberReorderableLazyListState(lazyListState) { from, to ->
            actionsViewModel.moveAction(list[from.index].action, to.index)
            list =
                list.toMutableList().apply {
                    add(to.index, removeAt(from.index))
                }
        }
    LazyColumn(
        modifier =
            modifier
                .padding(vertical = 16.dp)
                .fillMaxSize(),
        state = lazyListState,
    ) {
        items(list, key = { item -> item.action.uniqueKey() }) { action ->
            ReorderableItem(
                reorderableLazyListState,
                key = action.action.uniqueKey(),
            ) { isDragging ->
                val buttonsOpacity by animateFloatAsState(if (isDragging) 1f else 0.3f)
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.drag_indicator_24px),
                        contentDescription = "drag",
                        modifier =
                            Modifier
                                .padding(end = 8.dp)
                                .alpha(buttonsOpacity)
                                .draggableHandle(),
                    )
                    Image(
                        painter = action.painterGenerator(),
                        contentDescription = action.name,
                        modifier =
                            Modifier.size(
                                ActionsEditorActionSize - 2.dp,
                            ),
                    )
                    Text(
                        action.name,
                        modifier =
                            Modifier
                                .padding(start = 16.dp)
                                .weight(1f),
                    )
                    Icon(
                        painter = painterResource(R.drawable.delete_forever_24px),
                        contentDescription = "delete",
                        modifier =
                            Modifier
                                .padding(start = 8.dp)
                                .alpha(buttonsOpacity)
                                .clickable {
                                    actionsViewModel.removeAction(action.action)
                                },
                    )
                }
            }
        }
    }
}
