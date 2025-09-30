package com.challenge.selaunchmission.presentation.launchdetail

import app.cash.turbine.test
import com.challenge.selaunchmission.common.TestDispatcherProvider
import com.challenge.selaunchmission.common.data.DispatcherProvider
import com.challenge.selaunchmission.common.domain.DataError
import com.challenge.selaunchmission.common.domain.Result
import com.challenge.selaunchmission.domain.use_cases.GetLaunchInfoUseCase
import com.challenge.selaunchmission.mocks.MockModel
import io.mockk.coEvery
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LaunchDetailViewModelTest {

    private val getLaunchInfoUseCase: GetLaunchInfoUseCase = mockk(relaxed = true)
    private lateinit var dispatcherProvider: DispatcherProvider
    private lateinit var launchDetailViewModel: LaunchDetailViewModel

    @Before
    fun setup() {
        dispatcherProvider = TestDispatcherProvider()
        launchDetailViewModel = LaunchDetailViewModel(getLaunchInfoUseCase, dispatcherProvider)
    }

    @Test
    fun `On event OnScreenLoaded emits loading state then show detail state with data when success`() = runTest {
        // Arrange
        val expectedResult = Result.Success(MockModel.firstLaunchInfo)
        val expectedLoadingState = LaunchDetailViewState(
            viewState = LaunchDetailState.LOADING
        )
        val expectedSuccessState = LaunchDetailViewState(
            viewState = LaunchDetailState.SHOW_DETAIL,
            launch = MockModel.firstLaunchInfo
        )
        coEvery { getLaunchInfoUseCase.execute(MockModel.firstLaunchInfo.id) } returns expectedResult

        launchDetailViewModel.state.test {
            // Act
            launchDetailViewModel.onEvent(LaunchDetailEvent.OnScreenLoaded(MockModel.firstLaunchInfo.id))

            // Assert
            val loadingState = awaitItem()
            assertEquals(expectedLoadingState, loadingState)

            val successState = awaitItem()
            assertEquals(expectedSuccessState, successState)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `On event Reload emits loading state then show detail state with data when success`() = runTest {
        // Arrange
        val expectedResult = Result.Success(MockModel.firstLaunchInfo)
        val expectedLoadingState = LaunchDetailViewState(
            viewState = LaunchDetailState.LOADING
        )
        val expectedSuccessState = LaunchDetailViewState(
            viewState = LaunchDetailState.SHOW_DETAIL,
            launch = MockModel.firstLaunchInfo
        )
        coEvery { getLaunchInfoUseCase.execute(MockModel.firstLaunchInfo.id) } returns expectedResult

        launchDetailViewModel.state.test {
            // Act
            launchDetailViewModel.onEvent(LaunchDetailEvent.Reload(MockModel.firstLaunchInfo.id))

            // Assert
            val loadingState = awaitItem()
            assertEquals(expectedLoadingState, loadingState)

            val successState = awaitItem()
            assertEquals(expectedSuccessState, successState)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `On event Reload emits loading then error state and side effect when error occurs`() = runTest {
        // Arrange
        val expectedResult = Result.Error(DataError.UNAUTHORIZED)
        val expectedLoadingState = LaunchDetailViewState(
            viewState = LaunchDetailState.LOADING
        )
        val expectedErrorState = LaunchDetailViewState(
            viewState = LaunchDetailState.ERROR,
            launch = null
        )
        coEvery { getLaunchInfoUseCase.execute(MockModel.firstLaunchInfo.id) } returns expectedResult

        launchDetailViewModel.state.test {
            // Act
            launchDetailViewModel.onEvent(LaunchDetailEvent.Reload(MockModel.firstLaunchInfo.id))

            // Assert
            val loadingState = awaitItem()
            assertEquals(expectedLoadingState, loadingState)

            val errorState = awaitItem()
            assertEquals(expectedErrorState, errorState)

            cancelAndIgnoreRemainingEvents()
        }

        launchDetailViewModel.sideEffect.test {
            // Act
            launchDetailViewModel.onEvent(LaunchDetailEvent.Reload(MockModel.firstLaunchInfo.id))

            // Assert
            val emittedEffect = awaitItem()
            assertEquals(LaunchDetailSideEffect.Error(DataError.UNAUTHORIZED), emittedEffect)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `On event Close emits close side effect`() = runTest {
        launchDetailViewModel.sideEffect.test {
            // Act
            launchDetailViewModel.onEvent(LaunchDetailEvent.Close)

            // Assert
            val emittedEffect = awaitItem()
            assertEquals(LaunchDetailSideEffect.Close, emittedEffect)

            cancelAndIgnoreRemainingEvents()
        }
    }
}