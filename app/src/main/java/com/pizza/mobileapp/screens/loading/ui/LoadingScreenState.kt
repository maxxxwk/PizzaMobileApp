package com.pizza.mobileapp.screens.loading.ui

import de.palm.composestateevents.StateEvent
import de.palm.composestateevents.consumed

data class LoadingScreenState(
    val loadingFinished: Boolean = false,
    val errorToastEvent: StateEvent = consumed
)
