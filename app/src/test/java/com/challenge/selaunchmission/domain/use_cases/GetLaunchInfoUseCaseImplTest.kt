package com.challenge.selaunchmission.domain.use_cases

import com.challenge.selaunchmission.common.MainCoroutineScopeRule
import com.challenge.selaunchmission.common.domain.DataError
import com.challenge.selaunchmission.common.domain.Result
import com.challenge.selaunchmission.domain.repository.LaunchRepository
import com.challenge.selaunchmission.mocks.MockModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class GetLaunchInfoUseCaseImplTest {

    @get:Rule
    val mainCoroutineScopeRule: MainCoroutineScopeRule = MainCoroutineScopeRule()

    private val launchRepository: LaunchRepository = mockk(relaxed = true)
    private lateinit var getLaunchInfoUseCase: GetLaunchInfoUseCaseImpl

    @Before
    fun setup() {
        getLaunchInfoUseCase = GetLaunchInfoUseCaseImpl(launchRepository)
    }

    @Test(expected = Test.None::class)
    fun `No exception when getting launch information from the repository`() = runTest {
        // Act
        getLaunchInfoUseCase.execute("110")
        // Assert
        coVerify { launchRepository.getLaunchInfo("110") }
    }

    @Test
    fun `Use case returns the same result as the repository for getting Launches`() = runTest {
        // Arrange
        val expectedResult = Result.Success(MockModel.firstLaunchInfo)
        coEvery { launchRepository.getLaunchInfo("110") } returns expectedResult

        // Act
        val result = getLaunchInfoUseCase.execute("110")

        // Assert
        assertEquals(expectedResult, result)
        coVerify { launchRepository.getLaunchInfo("110") }
    }

    @Test
    fun `Use case returns the same error as the repository for getting Launches`() = runTest {
        // Arrange
        val expectedResult = Result.Error(DataError.SERVER_ERROR)
        coEvery { launchRepository.getLaunchInfo("110") } returns expectedResult

        // Act
        val result = getLaunchInfoUseCase.execute("110")

        // Assert
        assertEquals(expectedResult, result)
        coVerify { launchRepository.getLaunchInfo("110") }
    }
}
