package com.challenge.selaunchmission.common.data

import com.apollographql.apollo3.exception.ApolloHttpException
import com.apollographql.apollo3.exception.ApolloNetworkException
import com.apollographql.apollo3.exception.ApolloParseException
import com.challenge.selaunchmission.common.domain.DataError
import com.challenge.selaunchmission.common.domain.Result

fun <T> mapExceptionToResult(exception: Exception): Result<T, DataError> {
    return return when (exception) {
        is ApolloNetworkException -> {
            Result.Error(DataError.NO_INTERNET)
        }
        is ApolloHttpException -> {
            when (exception.statusCode) {
                401 -> Result.Error(DataError.UNAUTHORIZED)
                403 -> Result.Error(DataError.FORBIDDEN)
                else -> Result.Error(DataError.SERVER_ERROR)
            }
        }
        is ApolloParseException -> {
            Result.Error(DataError.PARSING)
        }
        else -> Result.Error(DataError.UNKNOWN_ERROR)
    }
}
