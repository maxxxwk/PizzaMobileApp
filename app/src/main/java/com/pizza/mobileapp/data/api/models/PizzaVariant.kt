package com.pizza.mobileapp.data.api.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PizzaVariant(
    @SerialName("size") val size: String,
    @SerialName("price") val price: Double
)
