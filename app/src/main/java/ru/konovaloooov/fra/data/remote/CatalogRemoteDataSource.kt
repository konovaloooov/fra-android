package ru.konovaloooov.fra.data.remote

import com.google.firebase.firestore.FirebaseFirestore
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
            .get()
            .await()
            .documents
            .map { document ->
                document.toObject(RestaurantRemoteDto::class.java)
                    ?: error("Restaurant document ${document.id} could not be parsed")
            }

    suspend fun getDishes(): List<DishRemoteDto> =
        firestore.collection(DISHES_COLLECTION)
            .get()
            .await()
            .documents
            .map { document ->
                document.toObject(DishRemoteDto::class.java)
                    ?: error("Dish document ${document.id} could not be parsed")
            }

    private companion object {
        const val RESTAURANTS_COLLECTION = "restaurants"
        const val DISHES_COLLECTION = "dishes"
    }
}
