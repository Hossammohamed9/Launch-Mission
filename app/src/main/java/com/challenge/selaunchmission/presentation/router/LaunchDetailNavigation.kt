package com.challenge.selaunchmission.presentation.router

import android.content.pm.ActivityInfo
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.challenge.selaunchmission.common.presentation.compose.ObserveAsEvents
import com.challenge.selaunchmission.common.presentation.extensions.toString
import com.challenge.selaunchmission.common.presentation.compose.LockScreenOrientation
import com.challenge.selaunchmission.presentation.launchdetail.LaunchDetailScreen
import com.challenge.selaunchmission.presentation.launchdetail.LaunchDetailSideEffect
import com.challenge.selaunchmission.presentation.launchdetail.LaunchDetailViewModel

fun NavGraphBuilder.launchDetailScreen(
    onNavigateBack: () -> Unit,
) {
    composable<Screen.LaunchDetail> { backStackEntry ->
        val launchDetailScreen = backStackEntry.toRoute<Screen.LaunchDetail>()
        val launchDetailViewModel: LaunchDetailViewModel = hiltViewModel()
        val state by launchDetailViewModel.state.collectAsStateWithLifecycle()
        val context = LocalContext.current

        LockScreenOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)

        ObserveAsEvents(events = launchDetailViewModel.sideEffect) { sideEffect ->
            when (sideEffect) {
                LaunchDetailSideEffect.Close -> onNavigateBack()
                is LaunchDetailSideEffect.Error -> {
                    Toast.makeText(context, sideEffect.error.toString(context), Toast.LENGTH_LONG).show()
                }
            }
        }

        LaunchDetailScreen(
            launchId = launchDetailScreen.launchId,
            viewState = state,
            onEvent = { launchDetailViewModel.onEvent(it) },
        )
    }
}
