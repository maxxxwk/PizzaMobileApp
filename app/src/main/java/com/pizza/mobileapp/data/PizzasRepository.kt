package com.pizza.mobileapp.data

import android.content.Context
import coil3.imageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import com.pizza.mobileapp.data.api.PizzasApi
import com.pizza.mobileapp.data.api.models.Pizza
import com.pizza.mobileapp.data.api.models.PizzaVariant
import com.pizza.mobileapp.data.db.PizzasDao
import com.pizza.mobileapp.data.db.models.PizzaEntity
import com.pizza.mobileapp.data.db.models.PizzaPrices
import com.pizza.mobileapp.di.qualifiers.DispatcherIO
import dagger.Reusable
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Reusable
class PizzasRepository @Inject constructor(
    @param:DispatcherIO private val dispatcher: CoroutineDispatcher,
    private val pizzasApi: PizzasApi,
    private val pizzasDao: PizzasDao,
    @param:ApplicationContext private val context: Context
) {
    suspend fun loadPizzas(): Result<Unit> = withContext(dispatcher) {
        runCatching { pizzasApi.getPizzas().pizzas }.onSuccess { pizzas ->
            joinAll(
                launch {
                    pizzasDao.upsertPizzas(
                        pizzas.map { pizza ->
                            PizzaEntity(
                                id = pizza.id,
                                name = pizza.name,
                                description = pizza.description,
                                imageUrl = pizza.imageUrl,
                                defaultSize = pizza.defaultSize,
                                prices = PizzaPrices(
                                    s = pizza.variants.first { it.size == "S" }.price,
                                    m = pizza.variants.first { it.size == "M" }.price,
                                    l = pizza.variants.first { it.size == "L" }.price
                                )
                            )
                        }
                    )
                },
                launch {
                    pizzas.map {
                        launch {
                            context.imageLoader.execute(
                                ImageRequest.Builder(context)
                                    .data(it.imageUrl)
                                    .memoryCachePolicy(CachePolicy.ENABLED)
                                    .memoryCacheKey(it.imageUrl)
                                    .diskCachePolicy(CachePolicy.ENABLED)
                                    .diskCacheKey(it.imageUrl)
                                    .build()
                            )
                        }
                    }.joinAll()
                }
            )
        }.map {}
    }

    fun getPizzas(): Flow<List<Pizza>> = pizzasDao.getPizzas()
        .map { entities ->
            entities.map {
                Pizza(
                    id = it.id,
                    name = it.name,
                    description = it.description,
                    defaultSize = it.defaultSize,
                    imageUrl = it.imageUrl,
                    variants = listOf(
                        PizzaVariant(
                            size = "S",
                            price = it.prices.s
                        ),
                        PizzaVariant(
                            size = "M",
                            price = it.prices.m
                        ),
                        PizzaVariant(
                            size = "L",
                            price = it.prices.l
                        )
                    )
                )
            }
        }.flowOn(dispatcher)
}
