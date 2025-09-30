package com.challenge.selaunchmission.data.repository

import com.challenge.selaunchmission.common.TestDispatcherProvider
import com.challenge.selaunchmission.common.data.DispatcherProvider
import com.challenge.selaunchmission.common.domain.DataError
import com.challenge.selaunchmission.common.domain.Result
import com.challenge.selaunchmission.domain.datasource.ApolloDataSource
import com.challenge.selaunchmission.mocks.MockModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LaunchRepositoryImplTest {

    private val apolloDataSource: ApolloDataSource = mockk(relaxed = true)
    private lateinit var launchRepository: LaunchRepositoryImpl
    private lateinit var dispatcherProvider: DispatcherProvider

    @Before
    fun setup() {
        dispatcherProvider = TestDispatcherProvider()
        launchRepository = LaunchRepositoryImpl(apolloDataSource, dispatcherProvider)
    }

    @Test(expected = Test.None::class)
    fun `No exception when getting launches from the repository`() = runTest {
        // Act
        launchRepository.getLaunches(5, null)
        // Assert
        coVerify { apolloDataSource.getLaunches(5, null) }
    }

    @Test
    fun `Repository returns the same result as the data source for getting Launches`() = runTest {
        // Arrange
        val expectedResult = Result.Success(MockModel.firstLaunchResult)
        coEvery { apolloDataSource.getLaunches(5, null) } returns expectedResult

        // Act
        val result = launchRepository.getLaunches(5, null)

        // Assert
        assertEquals(expectedResult, result)
        coVerify { apolloDataSource.getLaunches(5, null) }
    }

    @Test
    fun `Repository returns the same error as the data source for getting Launches`() = runTest {
        // Arrange
        val expectedResult = Result.Error(DataError.SERVER_ERROR)
        coEvery { apolloDataSource.getLaunches(5, null) } returns expectedResult

        // Act
        val result = launchRepository.getLaunches(5, null)

        // Assert
        assertEquals(expectedResult, result)
        coVerify { apolloDataSource.getLaunches(5, null) }
    }


    @Test(expected = Test.None::class)
    fun `No exception when getting launch information from the repository`() = runTest {
        // Act
        launchRepository.getLaunchInfo("110")
        // Assert
        coVerify { apolloDataSource.getLaunchInfo("110") }
    }

    @Test
    fun `Repository returns the same result as the data source for getting launch info`() = runTest {
        // Arrange
        val expectedResult = Result.Success(MockModel.firstLaunchInfo)
        coEvery { apolloDataSource.getLaunchInfo("110") } returns expectedResult

        // Act
        val result = launchRepository.getLaunchInfo("110")

        // Assert
        assertEquals(expectedResult, result)
        coVerify { apolloDataSource.getLaunchInfo("110") }
    }

    @Test
    fun `Repository returns the same error as the data source for getting launch info`() = runTest {
        // Arrange
        val expectedResult = Result.Error(DataError.NO_INTERNET)
        coEvery { apolloDataSource.getLaunchInfo("110") } returns expectedResult

        // Act
        val result = launchRepository.getLaunchInfo("110")

        // Assert
        assertEquals(expectedResult, result)
        coVerify { apolloDataSource.getLaunchInfo("110") }
    }
}
