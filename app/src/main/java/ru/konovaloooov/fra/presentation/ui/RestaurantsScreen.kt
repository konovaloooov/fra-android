package ru.konovaloooov.fra.presentation.ui
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.konovaloooov.fra.domain.model.Restaurant
import ru.konovaloooov.fra.presentation.viewmodel.RestaurantsViewModel

@Composable
fun RestaurantsScreen(
    onRestaurantClick: (Long) -> Unit,
    viewModel: RestaurantsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.restaurants.isEmpty()) {
        EmptyRestaurantsContent()
    } else {
        RestaurantsContent(
            restaurants = uiState.restaurants,
            onRestaurantClick = onRestaurantClick,
        )
    }
}

@Composable
private fun EmptyRestaurantsContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = "Рестораны не найдены")
    }
}

@Composable
private fun RestaurantsContent(
    restaurants: List<Restaurant>,
    onRestaurantClick: (Long) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(
            items = restaurants,
            key = { restaurant ->
                restaurant.id
            },
        ) { restaurant ->
            RestaurantCard(
                restaurant = restaurant,
                onClick = {
                    onRestaurantClick(restaurant.id)
                },
            )
        }
    }
}

@Composable
private fun RestaurantCard(
    restaurant: Restaurant,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = restaurant.name,
                style = MaterialTheme.typography.titleMedium,
            )

            Text(
                text = restaurant.cuisine,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}