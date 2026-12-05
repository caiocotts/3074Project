package ca.georgebrown.keags.a3074project.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ca.georgebrown.keags.a3074project.model.Restaurant
import ca.georgebrown.keags.a3074project.model.isValidRating
import ca.georgebrown.keags.a3074project.model.normalizeRating
import ca.georgebrown.keags.a3074project.model.sampleRestaurants
import ca.georgebrown.keags.a3074project.ui.theme._3074ProjectTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    restaurant: Restaurant,
    modifier: Modifier = Modifier,
    onSave: (Restaurant) -> Unit = {},
    onDelete: () -> Unit = {},
    onDirections: () -> Unit = {},
    onBackClick: () -> Unit = {},
) {
    var restaurantName by rememberSaveable(restaurant.id) { mutableStateOf(restaurant.name) }
    var location by rememberSaveable(restaurant.id) { mutableStateOf(restaurant.location) }
    var rating by rememberSaveable(restaurant.id) { mutableStateOf(restaurant.rating) }
    var notes by rememberSaveable(restaurant.id) { mutableStateOf(restaurant.notes) }
    var moreMenuExpanded by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val ratingValid = isValidRating(rating)
    val canSave = restaurantName.isNotBlank() && location.isNotBlank() && ratingValid

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete ${restaurant.name}?") },
            text = { Text("This removes the restaurant and its notes.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDelete()
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            },
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Restaurant Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = { moreMenuExpanded = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "More options"
                            )
                        }
                        DropdownMenu(
                            expanded = moreMenuExpanded,
                            onDismissRequest = { moreMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Delete") },
                                onClick = {
                                    moreMenuExpanded = false
                                    confirmDelete = true
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = restaurantName,
                    onValueChange = { restaurantName = it },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                )
            }

            // Middle section: Location, Rating, Directions
            Column(
                modifier = Modifier.width(320.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Location Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Location:", fontSize = 16.sp)
                    TextField(
                        value = location,
                        onValueChange = { location = it },
                        singleLine = true,
                        modifier = Modifier
                            .width(200.dp)
                            .height(50.dp)
                    )
                }

                // Rating Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Rating:", fontSize = 16.sp)
                    TextField(
                        value = rating,
                        onValueChange = { rating = it },
                        singleLine = true,
                        isError = !ratingValid,
                        modifier = Modifier
                            .width(100.dp)
                            .height(50.dp)
                    )
                }

                Button(
                    onClick = onDirections,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Get Directions", fontSize = 16.sp)
                }
            }

            // Notes Section
            Column(
                modifier = Modifier.width(320.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = "Notes:", fontSize = 16.sp)
                TextField(
                    value = notes,
                    onValueChange = { notes = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                )
            }

            // Bottom Button
            Button(
                onClick = {
                    onSave(
                        restaurant.copy(
                            name = restaurantName.trim(),
                            location = location.trim(),
                            rating = normalizeRating(rating),
                            notes = notes.trim(),
                        )
                    )
                },
                enabled = canSave,
                modifier = Modifier
                    .width(240.dp)
                    .height(50.dp)
            ) {
                Text("Finalize Changes", fontSize = 16.sp)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    _3074ProjectTheme {
        DetailsScreen(restaurant = sampleRestaurants.first())
    }
}
