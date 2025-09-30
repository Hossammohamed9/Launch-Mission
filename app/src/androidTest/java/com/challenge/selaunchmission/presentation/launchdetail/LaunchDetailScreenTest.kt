package com.challenge.selaunchmission.presentation.launchdetail

import androidx.activity.compose.setContent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.challenge.selaunchmission.MainActivity
import com.challenge.selaunchmission.mocks.MockModel
import com.challenge.selaunchmission.ui.theme.LaunchMissionTheme
import org.junit.Rule
import org.junit.Test


class LaunchDetailScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun loadingState_isActive() {
        val launch = MockModel.firstLaunchInfo
        composeTestRule.activity.setContent {
            LaunchMissionTheme {
                LaunchDetailScreen(
                    launchId = launch.id,
                    viewState = LaunchDetailViewState(viewState = LaunchDetailState.LOADING),
                    onEvent = {}
                )
            }
        }

        composeTestRule
            .onNodeWithTag("launchDetailScreen")
            .assertExists()

        composeTestRule
            .onNodeWithTag("loadingState")
            .assertIsDisplayed()
    }

    @Test
    fun errorState_isActive() {
        val launch = MockModel.firstLaunchInfo
        composeTestRule.activity.setContent {
            LaunchMissionTheme {
                LaunchDetailScreen(
                    launchId = launch.id,
                    viewState = LaunchDetailViewState(viewState = LaunchDetailState.ERROR),
                    onEvent = {}
                )
            }
        }

        composeTestRule
            .onNodeWithTag("launchDetailScreen")
            .assertExists()

        composeTestRule
            .onNodeWithTag("errorState")
            .assertIsDisplayed()
    }

    @Test
    fun showDetailsState_isActive() {
        val launch = MockModel.firstLaunchInfo
        composeTestRule.activity.setContent {
            LaunchMissionTheme {
                LaunchDetailScreen(
                    launchId = launch.id,
                    viewState = LaunchDetailViewState(
                        viewState = LaunchDetailState.SHOW_DETAIL,
                        launch = launch
                    ),
                    onEvent = {}
                )
            }
        }

        composeTestRule
            .onNodeWithTag("launchDetailScreen")
            .assertExists()

        composeTestRule
            .onNodeWithTag("launchDetailContent")
            .assertIsDisplayed()
    }

    @Test
    fun showDetailsState_ScreenTitle_IncludeLaunchId() {
        val launch = MockModel.firstLaunchInfo
        composeTestRule.activity.setContent {
            LaunchMissionTheme {
                LaunchDetailScreen(
                    launchId = launch.id,
                    viewState = LaunchDetailViewState(
                        viewState = LaunchDetailState.SHOW_DETAIL,
                        launch = launch
                    ),
                    onEvent = {}
                )
            }
        }

        composeTestRule
            .onNodeWithTag("launchDetailScreen")
            .assertExists()

        composeTestRule
            .onNodeWithTag("launchDetailTitle").assertTextContains(value = launch.id, substring = true)
    }

    @Test
    fun onFirstScreenLaunch_FireOnScreenLoadedEvent() {
        val launch = MockModel.firstLaunchInfo
        composeTestRule.activity.setContent {
            LaunchMissionTheme {
                LaunchDetailScreen(
                    launchId = launch.id,
                    viewState = LaunchDetailViewState(
                        viewState = LaunchDetailState.SHOW_DETAIL,
                        launch = launch
                    ),
                    onEvent = { event ->
                        assert(event == LaunchDetailEvent.OnScreenLoaded(launch.id))
                    }
                )
            }
        }
    }

    @Test
    fun onBackButtonClicked_FireCloseEvent() {
        val launch = MockModel.firstLaunchInfo
        val events = mutableListOf<LaunchDetailEvent>()
        composeTestRule.activity.setContent {
            LaunchMissionTheme {
                LaunchDetailScreen(
                    launchId = launch.id,
                    viewState = LaunchDetailViewState(
                        viewState = LaunchDetailState.SHOW_DETAIL,
                        launch = launch
                    ),
                    onEvent = { event ->
                        events.add(event)
                    }
                )
            }
        }

        composeTestRule.onNodeWithTag("goBack").performClick()
        assert(events.last() == LaunchDetailEvent.Close)
    }

    @Test
    fun onErrorRetryButtonClicked_FireReloadEvent() {
        val launch = MockModel.firstLaunchInfo
        val events = mutableListOf<LaunchDetailEvent>()
        composeTestRule.activity.setContent {
            LaunchMissionTheme {
                LaunchDetailScreen(
                    launchId = launch.id,
                    viewState = LaunchDetailViewState(
                        viewState = LaunchDetailState.ERROR,
                        launch = null
                    ),
                    onEvent = { event ->
                        events.add(event)
                    }
                )
            }
        }

        composeTestRule.onNodeWithTag("errorRetryButton").performClick()
        assert(events.last() == LaunchDetailEvent.Reload(launch.id))
    }

}