package ru.konovaloooov.fra.presentation.ui.navigation
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun AppNavigationBar(
    currentRoute: String?,
    onDestinationClick: (AppDestination) -> Unit,
) {
    NavigationBar {
        AppDestination.bottomNavigationItems.forEach { destination ->
            NavigationBarItem(
                selected = currentRoute == destination.route,
                onClick = {
                    onDestinationClick(destination)
                },
                icon = {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = destination.title,
                    )
                },
                label = {
                    Text(text = destination.title)
                },
            )
        }
    }
}