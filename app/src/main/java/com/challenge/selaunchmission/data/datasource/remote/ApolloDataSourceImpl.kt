package com.challenge.selaunchmission.data.datasource.remote

import com.apollographql.apollo3.ApolloClient
import com.apollographql.apollo3.api.Optional
import com.challenge.selaunchmission.GetLaunchInfoQuery
import com.challenge.selaunchmission.GetLaunchesQuery
import com.challenge.selaunchmission.common.data.safeApiCall
import com.challenge.selaunchmission.common.domain.DataError
import com.challenge.selaunchmission.common.domain.Result
import com.challenge.selaunchmission.common.domain.map
import com.challenge.selaunchmission.domain.datasource.ApolloDataSource
import com.challenge.selaunchmission.domain.models.Launch
import com.challenge.selaunchmission.domain.models.LaunchResult
import com.challenge.selaunchmission.data.mappers.toLaunch
import com.challenge.selaunchmission.data.mappers.toLaunchResult
import javax.inject.Inject

class ApolloDataSourceImpl @Inject constructor(
    private val apolloClient: ApolloClient,
) : ApolloDataSource {

    override suspend fun getLaunches(pageSize: Int, after: String?): Result<LaunchResult, DataError> =
        safeApiCall {
            apolloClient.query(GetLaunchesQuery(pageSize, Optional.presentIfNotNull(after)))
                .execute().data?.launches
        }.map {
            it!!.toLaunchResult()
        }

    override suspend fun getLaunchInfo(launchId: String): Result<Launch, DataError> =
        safeApiCall {
            apolloClient.query(GetLaunchInfoQuery(launchId)).execute().data?.launch
        }.map {
            it!!.toLaunch()
        }
}
