package com.pizza.mobileapp.core.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

abstract class MviViewModel<STATE : Any>(initialState: STATE) : ViewModel() {
    protected val mutableState = MutableStateFlow(initialState)
    val state: StateFlow<STATE> = mutableState.asStateFlow()
}
