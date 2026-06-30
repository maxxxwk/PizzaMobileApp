package com.pizza.mobileapp.screens.main.ui

import com.pizza.mobileapp.data.api.models.Pizza

data class MainScreenState(
    val pizzas: List<Pizza> = emptyList(),
    val currentPizzaIndex: Int = 0,
    val currentPizzaSize: String = "M",
    val pizzaCount: Int = 1,
    val price: Double = 0.0
)
