package com.pizza.mobileapp.di.modules

import android.content.Context
import androidx.room.Room
import com.pizza.mobileapp.data.db.PizzasDB
import com.pizza.mobileapp.data.db.PizzasDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataBaseModule {
    @Provides
    @Singleton
    fun providePizzasDB(@ApplicationContext context: Context): PizzasDB = Room.databaseBuilder(
        context,
        PizzasDB::class.java,
        "pizzas_db"
    ).build()

    @Provides
    fun providePizzasDao(pizzasDB: PizzasDB): PizzasDao = pizzasDB.pizzasDao()
}
