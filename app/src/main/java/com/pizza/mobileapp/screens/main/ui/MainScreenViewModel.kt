package com.pizza.mobileapp.screens.main.ui

import androidx.lifecycle.viewModelScope
import com.pizza.mobileapp.core.viewmodel.MviViewModel
import com.pizza.mobileapp.data.PizzasRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

@HiltViewModel
class MainScreenViewModel @Inject constructor(
    pizzasRepository: PizzasRepository
) : MviViewModel<MainScreenState>(MainScreenState()) {
    init {
        pizzasRepository.getPizzas().onEach { pizzas ->
            mutableState.update {
                MainScreenState(
                    pizzas = pizzas,
                    currentPizzaIndex = 0,
                    currentPizzaSize = pizzas[0].defaultSize,
                    pizzaCount = 1,
                    price = pizzas[0].variants.first { variant -> variant.size == pizzas[0].defaultSize }.price
                )
            }
        }.launchIn(viewModelScope)
    }

    fun selectPizza(index: Int) {
        mutableState.update { currentState ->
            val pizza = currentState.pizzas.takeIf {
                it.isNotEmpty()
            }?.get(index)
            val defaultSize = pizza?.defaultSize ?: "M"
            val price = pizza?.variants?.first { it.size == defaultSize }?.price ?: 0.0
            currentState.copy(
                currentPizzaIndex = index,
                currentPizzaSize = defaultSize,
                pizzaCount = 1,
                price = price
            )
        }
    }

    fun selectSize(size: String) {
        mutableState.update { currentState ->
            currentState.copy(
                currentPizzaSize = size,
                pizzaCount = 1,
                price = currentState.pizzas.takeIf {
                    it.isNotEmpty()
                }?.get(currentState.currentPizzaIndex)?.variants?.first { it.size == size }?.price
                    ?: 0.0
            )
        }
    }

    fun incrementCount() {
        mutableState.update { currentState ->
            val newCount = (currentState.pizzaCount + 1).coerceAtMost(Int.MAX_VALUE)
            currentState.copy(
                pizzaCount = newCount,
                price = currentState.pizzas[currentState.currentPizzaIndex].variants.first {
                    it.size == currentState.currentPizzaSize
                }.price * newCount
            )
        }
    }

    fun decrementCount() {
        mutableState.update { currentState ->
            val newCount = (currentState.pizzaCount - 1).coerceAtLeast(1)
            currentState.copy(
                pizzaCount = newCount,
                price = currentState.pizzas[currentState.currentPizzaIndex].variants.first {
                    it.size == currentState.currentPizzaSize
                }.price * newCount
            )
        }
    }
}
