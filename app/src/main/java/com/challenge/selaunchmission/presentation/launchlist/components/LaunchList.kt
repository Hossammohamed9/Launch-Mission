package com.challenge.selaunchmission.presentation.launchlist.components

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.challenge.selaunchmission.domain.models.LaunchSnippet
import com.challenge.selaunchmission.presentation.launchlist.LaunchListState
import com.challenge.selaunchmission.presentation.launchlist.LaunchListViewModel
import com.challenge.selaunchmission.presentation.launchlist.LaunchListViewState

@Composable
fun LaunchList(
    viewState: LaunchListViewState,
    modifier: Modifier = Modifier,
    onLoadMore: () -> Unit,
    onSelectLaunch: (LaunchSnippet) -> Unit,
) {
    val lazyColumnListState = rememberLazyListState()

    val shouldLoadMore: Boolean = viewState.canLoadMore && (lazyColumnListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
                    ?: 0) >= (viewState.launches.size - LaunchListViewModel.LOAD_MORE_WHEN_SEEING_LAST_X_ITEM)

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) {
            onLoadMore()
        }
    }

    LazyColumn(
        modifier = modifier.testTag("launchList"),
        contentPadding = PaddingValues(vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        state = lazyColumnListState,
    ) {
        itemsIndexed(
            items = viewState.launches,
            key = { _, launch -> launch.id }
        ) { index, launch ->
            LaunchListItem(
                index = index,
                launch = launch,
                onSelectLaunch = onSelectLaunch,
            )
        }

        if (viewState.viewState == LaunchListState.PAGE_LOADING) {
            item(key = "pageLoading") {
                LaunchListPageLoading()
            }
        } else if (viewState.viewState == LaunchListState.PAGE_ERROR) {
            item(key = "pageError") {
                LaunchListPageRetry(
                    onLoadMore = onLoadMore,
                )
                LaunchedEffect(Unit) {
                    lazyColumnListState.animateScrollToItem(viewState.launches.size)
                }
            }
        }
    }
}
