package com.pizza.mobileapp.data.api.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Pizza(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("description") val description: String,
    @SerialName("image_url") val imageUrl: String,
    @SerialName("variants") val variants: List<PizzaVariant>,
    @SerialName("default_size") val defaultSize: String
)
