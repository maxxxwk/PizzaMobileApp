package com.pizza.mobileapp.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.pizza.mobileapp.data.db.models.PizzaEntity

@Database(entities = [PizzaEntity::class], version = 1, exportSchema = false)
abstract class PizzasDB : RoomDatabase() {
    abstract fun pizzasDao(): PizzasDao
}
