package com.challenge.selaunchmission.data.datasource.remote

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import com.apollographql.apollo3.ApolloClient
import com.apollographql.apollo3.annotations.ApolloExperimental
import com.apollographql.apollo3.exception.ApolloException
import com.apollographql.apollo3.exception.ApolloHttpException
import com.apollographql.apollo3.exception.ApolloNetworkException
import com.apollographql.apollo3.exception.ApolloParseException
import com.apollographql.apollo3.testing.MapTestNetworkTransport
import com.apollographql.apollo3.testing.registerTestResponse
import com.challenge.selaunchmission.GetLaunchInfoQuery
import com.challenge.selaunchmission.GetLaunchesQuery
import com.challenge.selaunchmission.common.domain.DataError
import com.challenge.selaunchmission.common.domain.Result
import com.challenge.selaunchmission.domain.models.LaunchResult
import com.challenge.selaunchmission.fakes.FakeConstant
import com.challenge.selaunchmission.mocks.MockModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ApolloExperimental::class)
class ApolloDataSourceImplTest {


    private lateinit var apolloClient: ApolloClient
    private lateinit var apolloDataSource: ApolloDataSourceImpl

    @Before
    fun setup() {
        apolloClient = ApolloClient.Builder().networkTransport(MapTestNetworkTransport()).build()
        apolloDataSource = ApolloDataSourceImpl(apolloClient)
    }

    @Test
    fun `get launches query returns result from the apollo client and map properly`() = runTest {
        // Arrange
        val query = GetLaunchesQuery(5)
        val response = GetLaunchesQuery.Data(
            GetLaunchesQuery.Launches(
                cursor = FakeConstant.initialCursor,
                hasMore = true,
                launches = listOf(MockModel.firstLaunchGetLaunches),
            )
        )
        val expectedResult = LaunchResult(
            launches = listOf(MockModel.firstLaunch),
            canLoadMore = true,
            cursor = FakeConstant.initialCursor
        )
        apolloClient.registerTestResponse(query, response)
        // Act
        val result = apolloDataSource.getLaunches(5, null)
        // Assert
        assertThat(result is Result.Success).isTrue()
        assertThat((result as Result.Success).data).isEqualTo(expectedResult)
    }

    @Test
    fun `get launches query returns fail result when the server returns an error`() = runTest {
        // Arrange
        val query = GetLaunchesQuery(5)
        val error = com.apollographql.apollo3.api.Error(
            message = "invalid query",
            locations = null,
            path = null,
            extensions = null,
            nonStandardFields = null,
        )
        apolloClient.registerTestResponse(query, null, listOf(error))
        // Act
        val result = apolloDataSource.getLaunches(5, null)
        // Assert
        assertThat(result is Result.Error).isTrue()
        assertThat((result as Result.Error).error).isEqualTo(DataError.NO_DATA)
    }

    @Test
    fun `get launches query with page size 0 returns empty list from the apollo client`() = runTest {
        // Arrange
        val query = GetLaunchesQuery(0)
        val response = GetLaunchesQuery.Data(
            GetLaunchesQuery.Launches(
                cursor = FakeConstant.initialCursor,
                hasMore = false,
                launches = emptyList(),
            )
        )
        val expectedResult = LaunchResult(
            launches = emptyList(),
            canLoadMore = false,
            cursor = FakeConstant.initialCursor
        )
        apolloClient.registerTestResponse(query, response)
        // Act
        val result = apolloDataSource.getLaunches(0, null)
        // Assert
        assertThat(result is Result.Success).isTrue()
        assertThat((result as Result.Success).data).isEqualTo(expectedResult)
    }

    @Test
    fun `get launches query returns result canLoadMore false with hasMore false from the apollo client`() = runTest {
        // Arrange
        val query = GetLaunchesQuery(5)
        val response = GetLaunchesQuery.Data(
            GetLaunchesQuery.Launches(
                cursor = FakeConstant.initialCursor,
                hasMore = false,
                launches = listOf(MockModel.firstLaunchGetLaunches),
            )
        )
        val expectedResult = LaunchResult(
            launches = listOf(MockModel.firstLaunch),
            canLoadMore = false,
            cursor = FakeConstant.initialCursor
        )
        apolloClient.registerTestResponse(query, response)
        // Act
        val result = apolloDataSource.getLaunches(5, null)
        // Assert
        assertThat(result is Result.Success).isTrue()
        assertThat((result as Result.Success).data).isEqualTo(expectedResult)
    }

    @Test
    fun `get launches query returns success with 2 launches when response has 2 launches from the apollo client`() = runTest {
        // Arrange
        val query = GetLaunchesQuery(2)
        val response = GetLaunchesQuery.Data(
            GetLaunchesQuery.Launches(
                cursor = FakeConstant.initialCursor,
                hasMore = true,
                launches = listOf(MockModel.firstLaunchGetLaunches, MockModel.secondLaunchGetLaunches),
            )
        )
        val expectedResult = LaunchResult(
            cursor = FakeConstant.initialCursor,
            canLoadMore = true,
            launches = listOf(MockModel.firstLaunch, MockModel.secondLaunch)
        )
        apolloClient.registerTestResponse(query, response)
        // Act
        val result = apolloDataSource.getLaunches(2, null)
        // Assert
        assertThat(result is Result.Success).isTrue()
        assertThat((result as Result.Success).data.launches.size).isEqualTo(expectedResult.launches.size)
    }

    @Test
    fun `get launches returns no internet error when apollo client throws ApolloNetworkException`() = runTest {
        // Arrange
        val apolloClient = mockk<ApolloClient>()
        val datasource = ApolloDataSourceImpl(apolloClient)
        coEvery {
            apolloClient.query(any<GetLaunchesQuery>()).execute()
        } throws ApolloNetworkException(message = "Network error", platformCause = IOException())

        // Act
        val result = datasource.getLaunches(5, null)

        // Assert
        assertThat(result is Result.Error).isTrue()
        assertThat((result as Result.Error).error).isEqualTo(DataError.NO_INTERNET)
    }

    @Test
    fun `get launches returns serialization error when apollo client throws ApolloParseException`() = runTest {
        // Arrange
        val apolloClient = mockk<ApolloClient>()
        val datasource = ApolloDataSourceImpl(apolloClient)
        coEvery {
            apolloClient.query(any<GetLaunchesQuery>()).execute()
        } throws ApolloParseException(message = "Parsing error", cause = IOException())

        // Act
        val result = datasource.getLaunches(5, null)

        // Assert
        assertThat(result is Result.Error).isTrue()
        assertThat((result as Result.Error).error).isEqualTo(DataError.PARSING)
    }

    @Test
    fun `get launches returns unauthorized error when apollo client throws ApolloHttpException with code 401`() = runTest {
        // Arrange
        val apolloClient = mockk<ApolloClient>()
        val datasource = ApolloDataSourceImpl(apolloClient)
        coEvery {
            apolloClient.query(any<GetLaunchesQuery>()).execute()
        } throws ApolloHttpException(message = "Network error", statusCode = 401, headers = emptyList(), body = null)

        // Act
        val result = datasource.getLaunches(5, null)

        // Assert
        assertThat(result is Result.Error).isTrue()
        assertThat((result as Result.Error).error).isEqualTo(DataError.UNAUTHORIZED)
    }

    @Test
    fun `get launches returns forbidden error when apollo client throws ApolloHttpException with code 403`() = runTest {
        // Arrange
        val apolloClient = mockk<ApolloClient>()
        val datasource = ApolloDataSourceImpl(apolloClient)
        coEvery {
            apolloClient.query(any<GetLaunchesQuery>()).execute()
        } throws ApolloHttpException(message = "Forbidden error", statusCode = 403, headers = emptyList(), body = null)

        // Act
        val result = datasource.getLaunches(5, null)

        // Assert
        assertThat(result is Result.Error).isTrue()
        assertThat((result as Result.Error).error).isEqualTo(DataError.FORBIDDEN)
    }

    @Test
    fun `get launches returns server error when apollo client throws ApolloHttpException with code 500`() = runTest {
        // Arrange
        val apolloClient = mockk<ApolloClient>()
        val datasource = ApolloDataSourceImpl(apolloClient)
        coEvery {
            apolloClient.query(any<GetLaunchesQuery>()).execute()
        } throws ApolloHttpException(message = "Server error", statusCode = 500, headers = emptyList(), body = null)

        // Act
        val result = datasource.getLaunches(5, null)

        // Assert
        assertThat(result is Result.Error).isTrue()
        assertThat((result as Result.Error).error).isEqualTo(DataError.SERVER_ERROR)
    }

    @Test
    fun `get launches returns unknown error when apollo client throws any other exception`() = runTest {
        // Arrange
        val apolloClient = mockk<ApolloClient>()
        val datasource = ApolloDataSourceImpl(apolloClient)
        coEvery {
            apolloClient.query(any<GetLaunchesQuery>()).execute()
        } throws ApolloException(message = "Network error", cause = IOException())

        // Act
        val result = datasource.getLaunches(5, null)

        // Assert
        assertThat(result is Result.Error).isTrue()
        assertThat((result as Result.Error).error).isEqualTo(DataError.UNKNOWN_ERROR)
    }

    @Test
    fun `get launch info query returns result from the apollo client and map properly`() = runTest {
        // Arrange
        val launchId = MockModel.firstLaunchInfo.id
        val query = GetLaunchInfoQuery(launchId)
        val response = GetLaunchInfoQuery.Data(MockModel.firstGetLaunchInfo)
        apolloClient.registerTestResponse(query, response)
        // Act
        val result = apolloDataSource.getLaunchInfo(launchId)
        // Assert
        assertThat(result is Result.Success).isTrue()
        assertThat((result as Result.Success).data).isEqualTo(MockModel.firstLaunchInfo)
    }

    @Test
    fun `get launch info query returns fail result when the server returns an error`() = runTest {
        // Arrange
        val launchId = MockModel.firstLaunchInfo.id
        val query = GetLaunchInfoQuery(launchId)
        val error = com.apollographql.apollo3.api.Error(
            message = "invalid query",
            locations = null,
            path = null,
            extensions = null,
            nonStandardFields = null,
        )
        apolloClient.registerTestResponse(query, null, listOf(error))
        // Act
        val result = apolloDataSource.getLaunchInfo(launchId)
        // Assert
        assertThat(result is Result.Error).isTrue()
        assertThat((result as Result.Error).error).isEqualTo(DataError.NO_DATA)
    }

    @Test
    fun `get launch info returns no internet error when apollo client throws ApolloNetworkException`() = runTest {
        // Arrange
        val apolloClient = mockk<ApolloClient>()
        val datasource = ApolloDataSourceImpl(apolloClient)
        coEvery {
            apolloClient.query(any<GetLaunchInfoQuery>()).execute()
        } throws ApolloNetworkException(message = "Network error", platformCause = IOException())

        // Act
        val result = datasource.getLaunchInfo("100")

        // Assert
        assertThat(result is Result.Error).isTrue()
        assertThat((result as Result.Error).error).isEqualTo(DataError.NO_INTERNET)
    }

    @Test
    fun `get launch info returns serialization error when apollo client throws ApolloParseException`() = runTest {
        // Arrange
        val apolloClient = mockk<ApolloClient>()
        val datasource = ApolloDataSourceImpl(apolloClient)
        coEvery {
            apolloClient.query(any<GetLaunchInfoQuery>()).execute()
        } throws ApolloParseException(message = "Parse error", cause = IOException())

        // Act
        val result = datasource.getLaunchInfo("100")

        // Assert
        assertThat(result is Result.Error).isTrue()
        assertThat((result as Result.Error).error).isEqualTo(DataError.PARSING)
    }

    @Test
    fun `get launch info returns unauthorized error when apollo client throws ApolloHttpException with code 401`() = runTest {
        // Arrange
        val apolloClient = mockk<ApolloClient>()
        val datasource = ApolloDataSourceImpl(apolloClient)
        coEvery {
            apolloClient.query(any<GetLaunchInfoQuery>()).execute()
        } throws ApolloHttpException(message = "Network error", statusCode = 401, headers = emptyList(), body = null)

        // Act
        val result = datasource.getLaunchInfo("100")

        // Assert
        assertThat(result is Result.Error).isTrue()
        assertThat((result as Result.Error).error).isEqualTo(DataError.UNAUTHORIZED)
    }

    @Test
    fun `get launch info returns forbidden error when apollo client throws ApolloHttpException with code 403`() = runTest {
        // Arrange
        val apolloClient = mockk<ApolloClient>()
        val datasource = ApolloDataSourceImpl(apolloClient)
        coEvery {
            apolloClient.query(any<GetLaunchInfoQuery>()).execute()
        } throws ApolloHttpException(message = "Forbidden error", statusCode = 403, headers = emptyList(), body = null)

        // Act
        val result = datasource.getLaunchInfo("100")

        // Assert
        assertThat(result is Result.Error).isTrue()
        assertThat((result as Result.Error).error).isEqualTo(DataError.FORBIDDEN)
    }

    @Test
    fun `get launch info returns server error when apollo client throws ApolloHttpException with code 500`() = runTest {
        // Arrange
        val apolloClient = mockk<ApolloClient>()
        val datasource = ApolloDataSourceImpl(apolloClient)
        coEvery {
            apolloClient.query(any<GetLaunchInfoQuery>()).execute()
        } throws ApolloHttpException(message = "Server error", statusCode = 500, headers = emptyList(), body = null)

        // Act
        val result = datasource.getLaunchInfo("100")

        // Assert
        assertThat(result is Result.Error).isTrue()
        assertThat((result as Result.Error).error).isEqualTo(DataError.SERVER_ERROR)
    }

    @Test
    fun `get launch info returns unknown error when apollo client throws any other exception`() = runTest {
        // Arrange
        val apolloClient = mockk<ApolloClient>()
        val datasource = ApolloDataSourceImpl(apolloClient)
        coEvery {
            apolloClient.query(any<GetLaunchInfoQuery>()).execute()
        } throws ApolloException(message = "Network error", cause = IOException())

        // Act
        val result = datasource.getLaunchInfo("100")

        // Assert
        assertThat(result is Result.Error).isTrue()
        assertThat((result as Result.Error).error).isEqualTo(DataError.UNKNOWN_ERROR)
    }

}