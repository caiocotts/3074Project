package ca.georgebrown.keags.a3074project.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import ca.georgebrown.keags.a3074project.directions.DirectionsService
import ca.georgebrown.keags.a3074project.directions.GeocodingService
import ca.georgebrown.keags.a3074project.directions.LocationProvider
import ca.georgebrown.keags.a3074project.directions.Route
import ca.georgebrown.keags.a3074project.directions.StaticMapRenderer
import ca.georgebrown.keags.a3074project.directions.TravelMode
import ca.georgebrown.keags.a3074project.model.Restaurant
import kotlinx.coroutines.CancellationException
import kotlin.math.roundToInt

private sealed interface DirectionsState {
    data object NeedsPermission : DirectionsState
    data class Loading(val message: String) : DirectionsState
    data class Failed(val message: String) : DirectionsState
    data class Ready(val route: Route) : DirectionsState
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectionListScreen(
    restaurant: Restaurant,
    location: LocationProvider,
    geocoding: GeocodingService,
    directions: DirectionsService,
    staticMaps: StaticMapRenderer,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
) {
    val context = LocalContext.current
    fun hasPermission() = listOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    ).any { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }

    var state by remember { mutableStateOf<DirectionsState>(DirectionsState.Loading("Getting your location…")) }
    var map by remember { mutableStateOf<ImageBitmap?>(null) }
    var mapFailed by remember { mutableStateOf(false) }
    var attempt by remember { mutableIntStateOf(0) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.values.any { it }) attempt++ else state = DirectionsState.NeedsPermission
    }

    val routeColor = MaterialTheme.colorScheme.primary.toArgb()

    LaunchedEffect(attempt) {
        if (!hasPermission()) {
            state = DirectionsState.NeedsPermission
            if (attempt == 0) {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
            return@LaunchedEffect
        }
        map = null
        mapFailed = false
        try {
            state = DirectionsState.Loading("Getting your location…")
            val from = location.currentLocation() ?: run {
                state =
                    DirectionsState.Failed("Couldn't get your current location. Make sure location is turned on.")
                return@LaunchedEffect
            }
            state = DirectionsState.Loading("Finding ${restaurant.location}…")
            val to = geocoding.geocode(restaurant.location) ?: run {
                state =
                    DirectionsState.Failed("Couldn't find \"${restaurant.location}\" on the map. Try a more complete address.")
                return@LaunchedEffect
            }
            state = DirectionsState.Loading("Finding a walking route…")
            val route = directions.route(from, to, TravelMode.WALKING)
            state = DirectionsState.Ready(route)
            map = runCatching { staticMaps.render(route.path, 640, 360, routeColor) }
                .onFailure { mapFailed = true }
                .getOrNull()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            state =
                DirectionsState.Failed("Couldn't load directions: ${e.message ?: "network error"}")
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Route & Directions", fontWeight = FontWeight.Bold) },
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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = restaurant.name,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(12.dp))
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                val currentMap = map
                when {
                    currentMap != null -> Image(
                        bitmap = currentMap,
                        contentDescription = "Map of the walking route to ${restaurant.name}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    mapFailed -> Text("Map unavailable", fontSize = 16.sp)
                    state is DirectionsState.Ready || state is DirectionsState.Loading ->
                        CircularProgressIndicator()

                    else -> Text("Direction", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
            if (map != null) {
                Text(
                    text = "© OpenStreetMap contributors",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(top = 4.dp, bottom = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (val current = state) {
                is DirectionsState.Ready -> {
                    Text(
                        text = "${formatDistance(current.route.distanceMeters)} · " +
                                "${formatDuration(current.route.durationSeconds)} walk",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(current.route.steps) { _, step ->
                            val distance =
                                if (step.distanceMeters >= 1) " (${formatDistance(step.distanceMeters)})" else ""
                            Text(
                                text = "• ${step.instruction}$distance",
                                fontSize = 15.sp
                            )
                        }
                    }
                }

                is DirectionsState.Loading -> Text(current.message, fontSize = 16.sp)
                is DirectionsState.Failed -> StatusMessage(current.message, "Try Again") { attempt++ }
                DirectionsState.NeedsPermission -> StatusMessage(
                    "Location permission is needed to give directions from where you are.",
                    "Allow Location"
                ) {
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusMessage(message: String, action: String, onAction: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(top = 32.dp)
    ) {
        Text(message, fontSize = 16.sp, textAlign = TextAlign.Center)
        Button(onClick = onAction) { Text(action) }
    }
}

private fun formatDistance(meters: Double): String =
    if (meters < 1000) "${(meters / 10).roundToInt() * 10} m"
    else "%.1f km".format(meters / 1000)

private fun formatDuration(seconds: Double): String {
    val minutes = (seconds / 60).roundToInt().coerceAtLeast(1)
    return if (minutes < 60) "$minutes min" else "${minutes / 60} h ${minutes % 60} min"
}
