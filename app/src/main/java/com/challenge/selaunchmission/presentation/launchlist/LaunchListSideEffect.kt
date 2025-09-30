package com.challenge.selaunchmission.presentation.launchlist

import com.challenge.selaunchmission.common.domain.DataError

sealed class LaunchListSideEffect {
    data class OpenLaunchDetails(val launchId: String): LaunchListSideEffect()
    data class Error(val error: DataError): LaunchListSideEffect()
}
