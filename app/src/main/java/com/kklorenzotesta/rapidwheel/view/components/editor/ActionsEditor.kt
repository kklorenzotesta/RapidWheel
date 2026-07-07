package com.kklorenzotesta.rapidwheel.view.components.editor

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.kklorenzotesta.rapidwheel.R
import kotlinx.coroutines.launch

enum class ActionsSection(
    val labelResource: Int,
) {
    APPS(labelResource = R.string.actions_editor_apps_section_title),
    ACTIONS(labelResource = R.string.actions_editor_actions_section_title),
    ORDER(labelResource = R.string.actions_editor_order_section_title),
}

@Composable
fun ActionsEditor(modifier: Modifier = Modifier) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val composableScope = rememberCoroutineScope()
    Scaffold(containerColor = Color.Transparent, modifier = modifier, topBar = {
        PrimaryTabRow(
            selectedTabIndex = pagerState.currentPage,
            divider = {},
            containerColor = Color.Transparent,
        ) {
            ActionsSection.entries.forEachIndexed { index, section ->
                Tab(selected = pagerState.currentPage == index, onClick = {
                    composableScope.launch {
                        pagerState.animateScrollToPage(index)
                    }
                }, text = {
                    Text(
                        text = stringResource(section.labelResource),
                        overflow = TextOverflow.Ellipsis,
                    )
                })
            }
        }
    }) { contentPadding ->
        HorizontalPager(
            state = pagerState,
            modifier =
                Modifier
                    .padding(contentPadding)
                    .fillMaxSize(),
        ) { page ->
            Box(modifier = Modifier.fillMaxSize()) {
                when (ActionsSection.entries[page]) {
                    ActionsSection.APPS -> ActionsEditorAppsSection()
                    ActionsSection.ACTIONS -> Text("TODO")
                    ActionsSection.ORDER -> ActionsEditorOrderSection()
                }
            }
        }
    }
}
