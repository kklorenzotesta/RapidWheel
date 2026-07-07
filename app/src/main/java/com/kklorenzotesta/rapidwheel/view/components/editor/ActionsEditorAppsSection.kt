package com.kklorenzotesta.rapidwheel.view.components.editor

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import com.kklorenzotesta.rapidwheel.R
import com.kklorenzotesta.rapidwheel.model.LaunchAppAction
import com.kklorenzotesta.rapidwheel.view.ui.theme.ActionsEditorActionSize
import com.kklorenzotesta.rapidwheel.view.ui.theme.PositiveGreen
import com.kklorenzotesta.rapidwheel.viewmodel.ActionsViewModel
import com.kklorenzotesta.rapidwheel.viewmodel.AppsViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ActionsEditorAppsSection(
    modifier: Modifier = Modifier,
    appsViewModel: AppsViewModel = koinViewModel(),
    actionsViewModel: ActionsViewModel = koinViewModel(),
) {
    val apps = appsViewModel.apps.collectAsStateWithLifecycle()
    val actions = actionsViewModel.actions.collectAsStateWithLifecycle()
    val selectedApps =
        remember(actions.value) {
            actions.value.filterIsInstance<LaunchAppAction>()
        }
    val loading = appsViewModel.loading.collectAsStateWithLifecycle()
    if (loading.value) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier =
                modifier
                    .padding(48.dp)
                    .fillMaxSize(),
        ) {
            CircularProgressIndicator()
        }
    } else {
        val lazyGridState = rememberLazyGridState()
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = modifier.padding(vertical = 16.dp),
            state = lazyGridState,
        ) {
            items(apps.value, key = { "${it.packageName}:${it.activityName}" }) { app ->
                var icon by remember { mutableStateOf<Drawable?>(null) }
                LaunchedEffect(Unit) {
                    icon = app.icon?.invoke()
                }
                val selected =
                    remember(selectedApps) { selectedApps.any { action -> action.packageName == app.packageName && action.activityName == app.activityName } }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .aspectRatio(1f)
                            .clickable {
                                if (selected) {
                                    actionsViewModel.removeLaunchAppAction(app)
                                } else {
                                    actionsViewModel.addLaunchAppAction(app)
                                }
                            },
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (icon != null) {
                        Box(
                            modifier = Modifier.size(ActionsEditorActionSize),
                        ) {
                            Image(
                                painter = rememberDrawablePainter(icon),
                                contentDescription = app.name,
                                modifier = Modifier.fillMaxSize(),
                            )
                            if (selected) {
                                Icon(
                                    painter = painterResource(R.drawable.check_circle_24px),
                                    contentDescription = "selected",
                                    modifier =
                                        Modifier
                                            .fillMaxWidth(0.45f)
                                            .align(Alignment.BottomStart)
                                            .background(Color.White, CircleShape),
                                    tint = PositiveGreen,
                                )
                            }
                        }
                    }
                    Text(
                        app.name,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 12.sp,
                        maxLines = 1,
                        modifier = Modifier.padding(8.dp),
                    )
                }
            }
        }
    }
}
