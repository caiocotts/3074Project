package ca.georgebrown.keags.a3074project.directions

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** Minimal blocking HTTP GET. Call from Dispatchers.IO. */
internal object Http {
    // OpenStreetMap services (Nominatim, tiles, routing.openstreetmap.de) require an identifying User-Agent.
    private const val USER_AGENT = "3074Project/1.0 (George Brown College COMP3074 student project)"

    fun get(url: String): ByteArray {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 10_000
            connection.readTimeout = 15_000
            connection.setRequestProperty("User-Agent", USER_AGENT)
            val code = connection.responseCode
            if (code !in 200..299) throw IOException("HTTP $code from ${connection.url.host}")
            return connection.inputStream.use { it.readBytes() }
        } finally {
            connection.disconnect()
        }
    }

    fun getString(url: String): String = get(url).decodeToString()
}
