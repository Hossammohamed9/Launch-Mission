package com.challenge.selaunchmission.presentation.launchlist

import androidx.activity.compose.setContent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import com.challenge.selaunchmission.MainActivity
import com.challenge.selaunchmission.domain.models.LaunchSnippet
import com.challenge.selaunchmission.mocks.MockModel
import com.challenge.selaunchmission.ui.theme.LaunchMissionTheme
import org.junit.Rule
import org.junit.Test


class LaunchListScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun loadingState_isActive() {
        composeTestRule.activity.setContent {
            LaunchMissionTheme {
                LaunchListScreen(
                    viewState = LaunchListViewState(
                        viewState = LaunchListState.LOADING,
                        launches = emptyList()
                    ),
                    onEvent = {}
                )
            }
        }

        composeTestRule
            .onNodeWithTag("launchListScreen")
            .assertExists()

        composeTestRule
            .onNodeWithTag("loadingState")
            .assertIsDisplayed()
    }

    @Test
    fun errorState_isActive() {
        composeTestRule.activity.setContent {
            LaunchMissionTheme {
                LaunchListScreen(
                    viewState = LaunchListViewState(
                        viewState = LaunchListState.ERROR,
                        launches = emptyList()
                    ),
                    onEvent = {}
                )
            }
        }

        composeTestRule
            .onNodeWithTag("launchListScreen")
            .assertExists()

        composeTestRule
            .onNodeWithTag("errorState")
            .assertIsDisplayed()
    }

    @Test
    fun emptyState_isActive() {
        composeTestRule.activity.setContent {
            LaunchMissionTheme {
                LaunchListScreen(
                    viewState = LaunchListViewState(
                        viewState = LaunchListState.EMPTY,
                        launches = emptyList()
                    ),
                    onEvent = {}
                )
            }
        }

        composeTestRule
            .onNodeWithTag("launchListScreen")
            .assertExists()

        composeTestRule
            .onNodeWithTag("emptyState")
            .assertIsDisplayed()
    }

    @Test
    fun showListState_isActive() {
        composeTestRule.activity.setContent {
            LaunchMissionTheme {
                LaunchListScreen(
                    viewState = LaunchListViewState(
                        viewState = LaunchListState.SHOW_LIST,
                        launches = listOf(MockModel.firstLaunch)
                    ),
                    onEvent = {}
                )
            }
        }

        composeTestRule
            .onNodeWithTag("launchListScreen")
            .assertExists()

        composeTestRule
            .onNodeWithTag("launchList")
            .assertIsDisplayed()
    }


    @Test
    fun onErrorRetryButtonClicked_FireReloadEvent() {
        val events = mutableListOf<LaunchListEvent>()
        composeTestRule.activity.setContent {
            LaunchMissionTheme {
                LaunchListScreen(
                    viewState = LaunchListViewState(
                        viewState = LaunchListState.ERROR,
                        launches = emptyList()
                    ),
                    onEvent = { event ->
                        events.add(event)
                    }
                )
            }
        }

        composeTestRule.onNodeWithTag("errorRetryButton").performClick()
        assert(events.last() == LaunchListEvent.Reload)
    }

    @Test
    fun onEmptyRetryButtonClicked_FireReloadEvent() {
        val events = mutableListOf<LaunchListEvent>()
        composeTestRule.activity.setContent {
            LaunchMissionTheme {
                LaunchListScreen(
                    viewState = LaunchListViewState(
                        viewState = LaunchListState.EMPTY,
                        launches = emptyList()
                    ),
                    onEvent = { event ->
                        events.add(event)
                    }
                )
            }
        }

        composeTestRule.onNodeWithTag("emptyRetryButton").performClick()
        assert(events.last() == LaunchListEvent.Reload)
    }

    @Test
    fun onLaunchItemClicked_FireSelectLaunchEvent() {
        val events = mutableListOf<LaunchListEvent>()
        val launchList = listOf(MockModel.firstLaunch, MockModel.secondLaunch, MockModel.thirdLaunch)
        val launchItem = launchList.first()
        composeTestRule.activity.setContent {
            LaunchMissionTheme {
                LaunchListScreen(
                    viewState = LaunchListViewState(
                        viewState = LaunchListState.SHOW_LIST,
                        launches = launchList
                    ),
                    onEvent = { event ->
                        events.add(event)
                    }
                )
            }
        }

        composeTestRule.onNodeWithText(launchItem.missionName).performClick()
        assert(events.last() == LaunchListEvent.SelectLaunch(launchItem))
    }

    @Test
    fun onScrollToLastThreeItems_FireLoadMoreEvent() {
        val events = mutableListOf<LaunchListEvent>()

        val launchList = List(15) { index ->
            LaunchSnippet(id = index.toString(), missionName = "Launch $index", missionPatch = "", rocketName = "falcon 9")
        }

        composeTestRule.activity.setContent {
            LaunchMissionTheme {
                LaunchListScreen(
                    viewState = LaunchListViewState(
                        launches = launchList,
                        canLoadMore = true,
                        viewState = LaunchListState.SHOW_LIST
                    ),
                    onEvent = { event ->
                        events.add(event)
                    }
                )
            }
        }

        composeTestRule
            .onNodeWithTag("launchList")
            .performScrollToIndex(launchList.lastIndex - LaunchListViewModel.LOAD_MORE_WHEN_SEEING_LAST_X_ITEM)

        composeTestRule.waitForIdle()
        assert(events.last() == LaunchListEvent.LoadMore)
    }

}