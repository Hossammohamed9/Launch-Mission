package com.challenge.selaunchmission.presentation.launchlist

import app.cash.turbine.test
import com.challenge.selaunchmission.common.TestDispatcherProvider
import com.challenge.selaunchmission.common.data.DispatcherProvider
import com.challenge.selaunchmission.common.domain.DataError
import com.challenge.selaunchmission.common.domain.Result
import com.challenge.selaunchmission.domain.use_cases.GetLaunchesUseCase
import com.challenge.selaunchmission.mocks.MockModel
import io.mockk.coEvery
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test


@OptIn(ExperimentalCoroutinesApi::class)
class LaunchListViewModelTest {

    private val getLaunchesUseCase: GetLaunchesUseCase = mockk(relaxed = true)
    private lateinit var dispatcherProvider: DispatcherProvider
    private lateinit var launchListViewModel: LaunchListViewModel

    @Before
    fun setup() {
        dispatcherProvider = TestDispatcherProvider()
        runTest {
            coEvery { getLaunchesUseCase.execute(LaunchListViewModel.PAGE_SIZE, null) } returns Result.Success(MockModel.firstLaunchResult)
        }
        launchListViewModel = LaunchListViewModel(getLaunchesUseCase, dispatcherProvider)
        launchListViewModel.resetState()
    }


    @Test
    fun `On event Reload emits loading state then show list state with data when success`() = runTest {
        // Arrange
        val expectedResult = Result.Success(MockModel.firstLaunchResult)
        val expectedLoadingState = LaunchListViewState(
            viewState = LaunchListState.LOADING
        )
        val expectedSuccessState = LaunchListViewState(
            LaunchListState.SHOW_LIST,
            launches = MockModel.firstLaunchResult.launches,
            canLoadMore = MockModel.firstLaunchResult.canLoadMore,
            cursor = MockModel.firstLaunchResult.cursor
        )
        coEvery { getLaunchesUseCase.execute(LaunchListViewModel.PAGE_SIZE, null) } returns expectedResult

        launchListViewModel.state.test {
            // Act
            launchListViewModel.onEvent(LaunchListEvent.Reload)

            // Assert
            val loadingState = awaitItem()
            assertEquals(expectedLoadingState, loadingState)

            val successState = awaitItem()
            assertEquals(expectedSuccessState, successState)

            cancelAndIgnoreRemainingEvents()
        }
    }


    @Test
    fun `On event Reload emits loading state then error state with side effect when error occurs`() = runTest {
        // Arrange
        val expectedResult = Result.Error(DataError.NO_INTERNET)
        val expectedLoadingState = LaunchListViewState(
            viewState = LaunchListState.LOADING
        )
        val expectedErrorState  = LaunchListViewState(
            LaunchListState.ERROR,
            launches = emptyList(),
            canLoadMore = false,
            cursor = null
        )
        coEvery { getLaunchesUseCase.execute(LaunchListViewModel.PAGE_SIZE, null) } returns expectedResult

        launchListViewModel.state.test {
            // Act
            launchListViewModel.onEvent(LaunchListEvent.Reload)

            // Assert
            val loadingState = awaitItem()
            assertEquals(expectedLoadingState, loadingState)

            val errorState = awaitItem()
            assertEquals(expectedErrorState, errorState)

            cancelAndIgnoreRemainingEvents()
        }

        launchListViewModel.sideEffect.test {
            // Act
            launchListViewModel.onEvent(LaunchListEvent.Reload)
            // Assert
            val emittedEffect = awaitItem()
            assertEquals(LaunchListSideEffect.Error(DataError.NO_INTERNET), emittedEffect)
            cancelAndIgnoreRemainingEvents()
        }

    }

    @Test
    fun `On event Reload emits loading state then empty state with side effect when no data error occurs`() = runTest {
        // Arrange
        val expectedResult = Result.Error(DataError.NO_DATA)
        val expectedLoadingState = LaunchListViewState(
            viewState = LaunchListState.LOADING
        )
        val expectedErrorState  = LaunchListViewState(
            LaunchListState.EMPTY,
            launches = emptyList(),
            canLoadMore = false,
            cursor = null
        )
        coEvery { getLaunchesUseCase.execute(LaunchListViewModel.PAGE_SIZE, null) } returns expectedResult

        launchListViewModel.state.test {
            // Act
            launchListViewModel.onEvent(LaunchListEvent.Reload)

            // Assert
            val loadingState = awaitItem()
            assertEquals(expectedLoadingState, loadingState)

            val errorState = awaitItem()
            assertEquals(expectedErrorState, errorState)

            cancelAndIgnoreRemainingEvents()
        }

        launchListViewModel.sideEffect.test {
            // Act
            launchListViewModel.onEvent(LaunchListEvent.Reload)
            // Assert
            val emittedEffect = awaitItem()
            assertEquals(LaunchListSideEffect.Error(DataError.NO_DATA), emittedEffect)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `On event SelectLaunch emits open launch details side effect with launch id`() = runTest {
        // Arrange
        val launch = MockModel.firstLaunch

        launchListViewModel.sideEffect.test {
            // Act
            launchListViewModel.onEvent(LaunchListEvent.SelectLaunch(launch))

            // Assert
            val emittedEffect = awaitItem()
            assertEquals(LaunchListSideEffect.OpenLaunchDetails(MockModel.firstLaunch.id), emittedEffect)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `On event LoadMore appends data if canLoadMore is true`() = runTest {
        // Arrange
        val firstExpectedResult = Result.Success(MockModel.firstLaunchResult)
        val secondExpectedResult = Result.Success(MockModel.secondLaunchResult)
        val expectedLoadingState = LaunchListViewState(
            viewState = LaunchListState.LOADING
        )

        coEvery { getLaunchesUseCase.execute(15, null) } returns firstExpectedResult
        coEvery { getLaunchesUseCase.execute(15, firstExpectedResult.data.cursor) } returns secondExpectedResult

        launchListViewModel.state.test {
            // Act
            launchListViewModel.onEvent(LaunchListEvent.Reload)

            // Assert
            val loading = awaitItem()
            assertEquals(expectedLoadingState.viewState, loading.viewState)
            val result = awaitItem()
            assertEquals(firstExpectedResult.data.launches, result.launches)
            assertEquals(MockModel.secondLaunch.id, result.launches.last().id)

            // Act
            launchListViewModel.onEvent(LaunchListEvent.LoadMore)

            // Assert
            val loadingMore = awaitItem()
            assertEquals(LaunchListState.PAGE_LOADING, loadingMore.viewState)

            val updatedResult = awaitItem()
            assertEquals(4, updatedResult.launches.size)
            assertEquals(MockModel.fourthLaunch.missionName, updatedResult.launches.last().missionName)
            assertFalse(updatedResult.canLoadMore)
            cancelAndIgnoreRemainingEvents()
        }
    }

}