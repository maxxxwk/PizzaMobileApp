package com.pizza.mobileapp.data.api.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PizzasResponse(
    @SerialName("pizzas") val pizzas: List<Pizza>
)
