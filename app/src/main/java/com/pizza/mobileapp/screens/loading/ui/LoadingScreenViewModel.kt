package com.pizza.mobileapp.screens.loading.ui

import androidx.lifecycle.viewModelScope
import com.pizza.mobileapp.core.viewmodel.MviViewModel
import com.pizza.mobileapp.data.PizzasRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import de.palm.composestateevents.consumed
import de.palm.composestateevents.triggered
import jakarta.inject.Inject
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class LoadingScreenViewModel @Inject constructor(
    private val repository: PizzasRepository
) : MviViewModel<LoadingScreenState>(LoadingScreenState()) {
    init {
        loadData()
    }

    fun errorToastEventConsumed() {
        mutableState.update { it.copy(errorToastEvent = consumed) }
    }

    fun loadData() {
        viewModelScope.launch {
            repository.loadPizzas().onSuccess {
                mutableState.update { it.copy(loadingFinished = true) }
            }.onFailure {
                mutableState.update { it.copy(errorToastEvent = triggered) }
            }
        }
    }
}
