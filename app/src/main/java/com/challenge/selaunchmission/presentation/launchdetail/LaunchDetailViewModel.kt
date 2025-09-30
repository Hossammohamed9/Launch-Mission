package com.challenge.selaunchmission.presentation.launchdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.challenge.selaunchmission.common.data.DispatcherProvider
import com.challenge.selaunchmission.common.domain.onError
import com.challenge.selaunchmission.common.domain.onSuccess
import com.challenge.selaunchmission.domain.use_cases.GetLaunchInfoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LaunchDetailViewModel @Inject constructor(
    private val getLaunchInfoUseCase: GetLaunchInfoUseCase,
    private val dispatcherProvider: DispatcherProvider
) : ViewModel() {

    private val _state: MutableStateFlow<LaunchDetailViewState> = MutableStateFlow(LaunchDetailViewState())
    val state = _state.asStateFlow()

    private val _sideEffect: MutableSharedFlow<LaunchDetailSideEffect> = MutableSharedFlow()
    val sideEffect = _sideEffect.asSharedFlow()

    fun onEvent(event: LaunchDetailEvent) {
        when (event) {
            is LaunchDetailEvent.OnScreenLoaded -> loadLaunchInfo(event.launchId)
            is LaunchDetailEvent.Reload -> loadLaunchInfo(event.launchId)
            is LaunchDetailEvent.Close -> closeScreen()
        }
    }

    private fun loadLaunchInfo(launchId: String) {
        _state.update {
            it.copy(viewState = LaunchDetailState.LOADING)
        }
        viewModelScope.launch(dispatcherProvider.main) {
            getLaunchInfoUseCase.execute(launchId).onSuccess { launch ->
                _state.update {
                    it.copy(
                        viewState = LaunchDetailState.SHOW_DETAIL,
                        launch = launch,
                    )
                }
            }.onError { error ->
                _state.update {
                    it.copy(
                        viewState = LaunchDetailState.ERROR,
                        launch = null,
                    )
                }
                _sideEffect.emit(LaunchDetailSideEffect.Error(error))
            }
        }
    }

    private fun closeScreen(){
        viewModelScope.launch(dispatcherProvider.main) {
            _sideEffect.emit(LaunchDetailSideEffect.Close)
        }
    }
}
