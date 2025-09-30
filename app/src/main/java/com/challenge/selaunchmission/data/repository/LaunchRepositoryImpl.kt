package com.challenge.selaunchmission.data.repository

import com.challenge.selaunchmission.common.data.DispatcherProvider
import com.challenge.selaunchmission.common.domain.DataError
import com.challenge.selaunchmission.common.domain.Result
import com.challenge.selaunchmission.domain.datasource.ApolloDataSource
import com.challenge.selaunchmission.domain.models.Launch
import com.challenge.selaunchmission.domain.models.LaunchResult
import com.challenge.selaunchmission.domain.repository.LaunchRepository
import kotlinx.coroutines.withContext
import javax.inject.Inject

class LaunchRepositoryImpl @Inject constructor(
    private val apolloDataSource: ApolloDataSource,
    private val dispatcherProvider: DispatcherProvider
) : LaunchRepository {

    override suspend fun getLaunches(pageSize: Int, after: String?): Result<LaunchResult, DataError> =
        withContext(dispatcherProvider.io) {
            apolloDataSource.getLaunches(pageSize, after)
        }

    override suspend fun getLaunchInfo(launchId: String): Result<Launch, DataError> =
        withContext(dispatcherProvider.io) {
            apolloDataSource.getLaunchInfo(launchId)
        }
}
