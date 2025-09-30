package com.challenge.selaunchmission.presentation.launchlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.challenge.selaunchmission.common.data.DispatcherProvider
import com.challenge.selaunchmission.common.domain.DataError
import com.challenge.selaunchmission.common.domain.onError
import com.challenge.selaunchmission.common.domain.onSuccess
import com.challenge.selaunchmission.domain.use_cases.GetLaunchesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LaunchListViewModel @Inject constructor(
    private val getLaunchesUseCase: GetLaunchesUseCase,
    private val dispatcherProvider: DispatcherProvider
) : ViewModel() {

    private val _state: MutableStateFlow<LaunchListViewState> = MutableStateFlow(LaunchListViewState())
    val state = _state.asStateFlow()

    private val _sideEffect: MutableSharedFlow<LaunchListSideEffect> = MutableSharedFlow()
    val sideEffect = _sideEffect.asSharedFlow()

    init {
        loadInitialLaunches()
    }

    fun onEvent(event: LaunchListEvent) {
        when (event) {
            is LaunchListEvent.Reload -> loadInitialLaunches()
            is LaunchListEvent.SelectLaunch -> goToLaunchDetails(event.launch.id)
            is LaunchListEvent.LoadMore -> {
                if (_state.value.canLoadMore && _state.value.viewState != LaunchListState.PAGE_LOADING) {
                    loadMoreLaunches()
                }
            }
        }
    }

    private fun loadInitialLaunches() {
        _state.update {
            it.copy(viewState = LaunchListState.LOADING)
        }

        viewModelScope.launch(dispatcherProvider.main) {
            getLaunchesUseCase.execute(PAGE_SIZE, null).onSuccess { launchResult ->
                _state.update {
                    it.copy(
                        launches = launchResult.launches,
                        canLoadMore = launchResult.canLoadMore,
                        viewState = if (launchResult.launches.isNotEmpty()) LaunchListState.SHOW_LIST else LaunchListState.EMPTY,
                        cursor = launchResult.cursor
                    )
                }
            }.onError { error ->
                _state.update {
                    it.copy(
                        launches = emptyList(),
                        canLoadMore = false,
                        viewState = if (error == DataError.NO_DATA) LaunchListState.EMPTY else LaunchListState.ERROR,
                    )
                }
                _sideEffect.emit(LaunchListSideEffect.Error(error))
            }
        }

    }

    private fun loadMoreLaunches() {
        _state.update {
            it.copy(viewState = LaunchListState.PAGE_LOADING)
        }
        viewModelScope.launch(dispatcherProvider.main) {
            getLaunchesUseCase.execute(PAGE_SIZE, _state.value.cursor).onSuccess { launchResult ->
                _state.update {
                    it.copy(
                        launches = _state.value.launches + launchResult.launches,
                        canLoadMore = launchResult.canLoadMore,
                        viewState = LaunchListState.SHOW_LIST,
                        cursor = launchResult.cursor
                    )
                }
            }.onError { error ->
                _state.update {
                    it.copy(
                        viewState = if (error == DataError.NO_DATA) LaunchListState.EMPTY else LaunchListState.PAGE_ERROR,
                    )
                }
                _sideEffect.emit(LaunchListSideEffect.Error(error))
            }
        }
    }

    private fun goToLaunchDetails(launchId: String){
        viewModelScope.launch(dispatcherProvider.main) {
            _sideEffect.emit(LaunchListSideEffect.OpenLaunchDetails(launchId))
        }
    }

    companion object {
        const val PAGE_SIZE: Int = 15

        /* The position from the bottom to start loading more launches when the user sees it
         * e.g.
         * 1 means load more only when the user sees the last item
         * 2 means load more only when the user sees the item before the last item
         */
        const val LOAD_MORE_WHEN_SEEING_LAST_X_ITEM: Int = 3
    }

    fun resetState(){
        _state.update {
            LaunchListViewState()
        }
    }
}
