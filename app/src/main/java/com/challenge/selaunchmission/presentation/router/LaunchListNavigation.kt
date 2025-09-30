package com.challenge.selaunchmission.presentation.router

import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.challenge.selaunchmission.common.presentation.compose.ObserveAsEvents
import com.challenge.selaunchmission.common.presentation.extensions.toString
import com.challenge.selaunchmission.presentation.launchlist.LaunchListScreen
import com.challenge.selaunchmission.presentation.launchlist.LaunchListSideEffect
import com.challenge.selaunchmission.presentation.launchlist.LaunchListViewModel

fun NavGraphBuilder.launchListScreen(
    onNavigateToLaunchDetail: (launchId: String) -> Unit,
) {
    composable<Screen.LaunchList> {
        val launchListViewModel: LaunchListViewModel = hiltViewModel()
        val state by launchListViewModel.state.collectAsStateWithLifecycle()
        val context = LocalContext.current

        ObserveAsEvents(events = launchListViewModel.sideEffect) { sideEffect ->
            when(sideEffect) {
                is LaunchListSideEffect.OpenLaunchDetails -> {
                    onNavigateToLaunchDetail(sideEffect.launchId)
                }
                is LaunchListSideEffect.Error -> {
                    Toast.makeText(context, sideEffect.error.toString(context), Toast.LENGTH_LONG).show()
                }
            }
        }

        LaunchListScreen(
            viewState = state,
            onEvent = { launchListViewModel.onEvent(it) },
        )
    }
}
