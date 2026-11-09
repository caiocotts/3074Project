package ca.georgebrown.keags.a3074project.directions

import android.content.Context
import android.location.Geocoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.URLEncoder

// Restaurant addresses are stored without a city ("200 King St W"), so lookups are biased to the GTA.
private const val GTA_SOUTH = 43.58
private const val GTA_WEST = -79.64
private const val GTA_NORTH = 43.86
private const val GTA_EAST = -79.11

/** Uses the platform Geocoder when the device has one, otherwise (or on failure) falls back to [fallback]. */
class AndroidGeocodingService(
    context: Context,
    private val fallback: GeocodingService = NominatimGeocodingService(),
) : GeocodingService {
    private val appContext = context.applicationContext

    override suspend fun geocode(address: String): LatLng? {
        val platform = if (Geocoder.isPresent()) {
            runCatching {
                withContext(Dispatchers.IO) {
                    @Suppress("DEPRECATION") // The async overload needs API 33; minSdk is 28.
                    Geocoder(appContext).getFromLocationName(
                        address, 1, GTA_SOUTH, GTA_WEST, GTA_NORTH, GTA_EAST,
                    )?.firstOrNull()?.let { LatLng(it.latitude, it.longitude) }
                }
            }.getOrNull()
        } else null
        return platform ?: fallback.geocode(address)
    }
}

/** Free OpenStreetMap geocoder (https://nominatim.org). Max 1 request/second per usage policy. */
class NominatimGeocodingService : GeocodingService {
    override suspend fun geocode(address: String): LatLng? = withContext(Dispatchers.IO) {
        val url = "https://nominatim.openstreetmap.org/search?format=jsonv2&limit=1&countrycodes=ca" +
            "&viewbox=$GTA_WEST,$GTA_NORTH,$GTA_EAST,$GTA_SOUTH" +
            "&q=" + URLEncoder.encode(address, "UTF-8")
        val results = JSONArray(Http.getString(url))
        if (results.length() == 0) return@withContext null
        val first = results.getJSONObject(0)
        LatLng(first.getString("lat").toDouble(), first.getString("lon").toDouble())
    }
}
