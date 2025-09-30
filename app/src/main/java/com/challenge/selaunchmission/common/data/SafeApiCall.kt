package com.challenge.selaunchmission.common.data

import com.challenge.selaunchmission.common.domain.DataError
import com.challenge.selaunchmission.common.domain.Result
import kotlinx.coroutines.ensureActive
import kotlin.coroutines.coroutineContext

suspend fun <T> safeApiCall(
    request: suspend () -> T
): Result<T, DataError> {
    try {
        val response = request()
        return response?.let {
             Result.Success(it)
        } ?: Result.Error(DataError.NO_DATA)
    } catch(e: Exception) {
        coroutineContext.ensureActive()
        return mapExceptionToResult(e)
    }
}