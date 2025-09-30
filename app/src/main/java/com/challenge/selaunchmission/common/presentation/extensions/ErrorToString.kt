package com.challenge.selaunchmission.common.presentation.extensions

import android.content.Context
import com.challenge.selaunchmission.R
import com.challenge.selaunchmission.common.domain.DataError

fun DataError.toString(context: Context): String {
    val resId = when(this) {
        DataError.PARSING -> R.string.parsing_error
        DataError.NO_INTERNET -> R.string.network_error_please_check_your_connection
        DataError.SERVER_ERROR -> R.string.server_error
        DataError.UNAUTHORIZED -> R.string.unauthorized_request
        DataError.FORBIDDEN -> R.string.forbidden_request
        DataError.UNKNOWN_ERROR -> R.string.unknown_error
        DataError.NO_DATA -> R.string.null_data
    }
    return context.getString(resId)
}