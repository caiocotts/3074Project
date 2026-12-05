package ca.georgebrown.keags.a3074project.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ca.georgebrown.keags.a3074project.model.Restaurant
import ca.georgebrown.keags.a3074project.model.isValidRating
import ca.georgebrown.keags.a3074project.model.normalizeRating
import ca.georgebrown.keags.a3074project.ui.theme._3074ProjectTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Create(
    modifier: Modifier = Modifier,
    initialName: String = "",
    onAdd: (Restaurant) -> Unit = {},
    onBackClick: () -> Unit = {},
) {
    var getName by rememberSaveable { mutableStateOf(initialName) }
    var location by rememberSaveable { mutableStateOf("") }
    var rating by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    val ratingValid = isValidRating(rating)
    val canAdd = getName.isNotBlank() && location.isNotBlank() && ratingValid

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Add New Restaurant", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(
                modifier = Modifier.width(320.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Name Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Name", fontSize = 18.sp)
                    TextField(
                        value = getName,
                        onValueChange = { getName = it },
                        singleLine = true,
                        modifier = Modifier
                            .width(210.dp)
                            .height(55.dp)
                    )
                }

                // Location Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Location", fontSize = 18.sp)
                    TextField(
                        value = location,
                        onValueChange = { location = it },
                        singleLine = true,
                        modifier = Modifier
                            .width(210.dp)
                            .height(55.dp)
                    )
                }

                // Rating Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Rating", fontSize = 18.sp)
                    TextField(
                        value = rating,
                        onValueChange = { rating = it },
                        singleLine = true,
                        placeholder = { Text("/5") },
                        isError = !ratingValid,
                        modifier = Modifier
                            .width(100.dp)
                            .height(55.dp)
                    )
                }
            }

            // Notes Section
            Column(
                modifier = Modifier.width(320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "Notes", fontSize = 18.sp)
                TextField(
                    value = notes,
                    onValueChange = { notes = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                )
            }

            // Bottom Button
            Button(
                onClick = {
                    onAdd(
                        Restaurant(
                            id = 0,
                            name = getName.trim(),
                            location = location.trim(),
                            rating = normalizeRating(rating),
                            notes = notes.trim(),
                        )
                    )
                },
                enabled = canAdd,
                modifier = Modifier
                    .width(200.dp)
                    .height(50.dp)
            ) {
                Text("Add Now", fontSize = 16.sp)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CreatePreview() {
    _3074ProjectTheme {
        Create()
    }
}
