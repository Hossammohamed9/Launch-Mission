package com.challenge.selaunchmission.domain.datasource

import com.challenge.selaunchmission.common.domain.DataError
import com.challenge.selaunchmission.common.domain.Result
import com.challenge.selaunchmission.domain.models.Launch
import com.challenge.selaunchmission.domain.models.LaunchResult

interface ApolloDataSource {
    suspend fun getLaunches(pageSize: Int, after: String?): Result<LaunchResult, DataError>
    suspend fun getLaunchInfo(launchId: String): Result<Launch, DataError>
}