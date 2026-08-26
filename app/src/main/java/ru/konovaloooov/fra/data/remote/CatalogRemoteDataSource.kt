package ru.konovaloooov.fra.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.tasks.await
import ru.konovaloooov.fra.data.remote.dto.DishRemoteDto
import ru.konovaloooov.fra.data.remote.dto.RestaurantRemoteDto

@Singleton
class CatalogRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
) {
    suspend fun getRestaurants(): List<RestaurantRemoteDto> =
        firestore.collection(RESTAURANTS_COLLECTION)
            .get(Source.SERVER)
            .await()
            .documents
            .map { document ->
                val dto = document.toObject(RestaurantRemoteDto::class.java)
                    ?: error("Restaurant document ${document.id} could not be parsed")
                dto.copy(id = document.id)
            }

    suspend fun getDishes(): List<DishRemoteDto> =
        firestore.collection(DISHES_COLLECTION)
            .get(Source.SERVER)
            .await()
            .documents
            .map { document ->
                val dto = document.toObject(DishRemoteDto::class.java)
                    ?: error("Dish document ${document.id} could not be parsed")
                dto.copy(id = document.id)
            }

    private companion object {
        const val RESTAURANTS_COLLECTION = "restaurants"
        const val DISHES_COLLECTION = "dishes"
    }
}
