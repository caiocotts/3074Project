package ca.georgebrown.keags.a3074project.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ca.georgebrown.keags.a3074project.components.Avatar
import ca.georgebrown.keags.a3074project.components.RestaurantCard
import ca.georgebrown.keags.a3074project.model.Restaurant
import ca.georgebrown.keags.a3074project.model.User
import ca.georgebrown.keags.a3074project.model.sampleRestaurants
import ca.georgebrown.keags.a3074project.ui.theme._3074ProjectTheme

@Composable
fun SearchScreen(
    restaurants: List<Restaurant>,
    onRestaurantClick: (id: Int) -> Unit,
    onAddClick: (prefillName: String) -> Unit,
    user: User,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var search by rememberSaveable { mutableStateOf("") }

    val filteredRestaurants = remember(search, restaurants) {
        if (search.isBlank()) {
            restaurants
        } else {
            restaurants.filter { restaurant ->
                restaurant.name.contains(search, ignoreCase = true) ||
                        restaurant.location.contains(search, ignoreCase = true)
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextField(
                    value = search,
                    onValueChange = { search = it },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Search by name or location") },
                )
                IconButton(onClick = onProfileClick, modifier = Modifier.size(48.dp)) {
                    Avatar(user = user)
                }
            }

            if (filteredRestaurants.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = if (search.isBlank()) "No restaurants yet."
                        else "No restaurants match \"${search.trim()}\".",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                    )
                    Button(onClick = { onAddClick(search.trim()) }) {
                        Text(if (search.isBlank()) "Add a restaurant" else "Add \"${search.trim()}\"")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp),
                ) {
                    items(
                        items = filteredRestaurants,
                        key = { it.id },
                    ) { restaurant ->
                        RestaurantCard(
                            restaurant = restaurant,
                            onClick = { onRestaurantClick(restaurant.id) },
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { onAddClick("") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add restaurant")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SearchScreenPreview() {
    _3074ProjectTheme {
        SearchScreen(
            restaurants = sampleRestaurants,
            onRestaurantClick = {},
            onAddClick = {},
            user = User(id = "1", username = "alex", displayName = "Alex Chen"),
            onProfileClick = {},
        )
    }
}
