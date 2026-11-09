package ca.georgebrown.keags.a3074project.directions

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException

// FOSSGIS instance: unlike the OSRM demo server, it has real foot and bike profiles.
class OsrmDirectionsService(
    private val baseUrl: String = "https://routing.openstreetmap.de",
) : DirectionsService {

    override suspend fun route(from: LatLng, to: LatLng, mode: TravelMode): Route =
        withContext(Dispatchers.IO) {
            val profile = when (mode) {
                TravelMode.WALKING -> "foot"
                TravelMode.DRIVING -> "car"
                TravelMode.CYCLING -> "bike"
            }
            val url = "$baseUrl/routed-$profile/route/v1/$profile/" +
                    "${from.lng},${from.lat};${to.lng},${to.lat}" +
                    "?overview=full&geometries=geojson&steps=true"
            val json = JSONObject(Http.getString(url))
            if (json.optString("code") != "Ok") {
                throw IOException(json.optString("message").ifBlank { "No route found" })
            }
            val route = json.getJSONArray("routes").getJSONObject(0)

            val coords = route.getJSONObject("geometry").getJSONArray("coordinates")
            val path = List(coords.length()) { i ->
                val point = coords.getJSONArray(i)
                LatLng(lat = point.getDouble(1), lng = point.getDouble(0))
            }

            val steps = buildList {
                val legs = route.getJSONArray("legs")
                for (l in 0 until legs.length()) {
                    val legSteps = legs.getJSONObject(l).getJSONArray("steps")
                    for (s in 0 until legSteps.length()) {
                        val step = legSteps.getJSONObject(s)
                        add(RouteStep(describe(step), step.optDouble("distance", 0.0)))
                    }
                }
            }

            Route(
                path = path,
                steps = steps,
                distanceMeters = route.getDouble("distance"),
                durationSeconds = route.getDouble("duration"),
            )
        }

    private fun describe(step: JSONObject): String {
        val maneuver = step.getJSONObject("maneuver")
        val type = maneuver.getString("type")
        val modifier = maneuver.optString("modifier")
        val name = step.optString("name").ifBlank { null }
        val onto = name?.let { " onto $it" }.orEmpty()

        return when (type) {
            "depart" -> "Head ${compass(maneuver.optDouble("bearing_after", 0.0))}" +
                    name?.let { " on $it" }.orEmpty()

            "arrive" -> when (modifier) {
                "left" -> "Arrive at the restaurant, on your left"
                "right" -> "Arrive at the restaurant, on your right"
                else -> "Arrive at the restaurant"
            }

            "turn", "end of road" -> when (modifier) {
                "straight" -> "Continue straight$onto"
                "uturn" -> "Make a U-turn$onto"
                "" -> "Turn$onto"
                else -> "Turn $modifier$onto"
            }

            "fork" -> "Keep ${
                modifier.removePrefix("slight ").ifBlank { "straight" }
            } at the fork$onto"

            "roundabout", "rotary" -> maneuver.optInt("exit", 0).let { exit ->
                if (exit > 0) "At the roundabout, take exit $exit$onto" else "Go through the roundabout$onto"
            }

            "merge" -> "Merge$onto"
            else -> when (modifier) {
                "", "straight" -> "Continue$onto"
                else -> "Keep $modifier$onto"
            }
        }
    }

    private fun compass(bearing: Double): String {
        val names = listOf(
            "north",
            "northeast",
            "east",
            "southeast",
            "south",
            "southwest",
            "west",
            "northwest"
        )
        return names[(((bearing % 360) + 360) % 360 / 45.0 + 0.5).toInt() % 8]
    }
}
