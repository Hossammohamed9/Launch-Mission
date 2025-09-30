package com.challenge.selaunchmission.presentation.launchdetail

import com.challenge.selaunchmission.common.domain.DataError

sealed class LaunchDetailSideEffect {
    data object Close : LaunchDetailSideEffect()
    data class Error(val error: DataError): LaunchDetailSideEffect()
}
