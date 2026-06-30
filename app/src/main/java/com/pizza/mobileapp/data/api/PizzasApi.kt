package com.pizza.mobileapp.data.api

import com.pizza.mobileapp.data.api.models.PizzasResponse
import retrofit2.http.GET

interface PizzasApi {
    @GET("pizzas")
    suspend fun getPizzas(): PizzasResponse
}
