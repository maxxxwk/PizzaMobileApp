package com.pizza.mobileapp.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.pizza.mobileapp.data.db.models.PizzaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PizzasDao {
    @Upsert
    suspend fun upsertPizzas(pizzas: List<PizzaEntity>)

    @Query("SELECT * FROM pizzas")
    fun getPizzas(): Flow<List<PizzaEntity>>
}
