package ca.georgebrown.keags.a3074project.directions

import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.createBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.tan

// OSM tile usage requires showing "© OpenStreetMap contributors" with the map.
class OsmStaticMapRenderer(
    private val tileUrl: String = "https://tile.openstreetmap.org/{z}/{x}/{y}.png",
) : StaticMapRenderer {

    override suspend fun render(
        path: List<LatLng>,
        widthPx: Int,
        heightPx: Int,
        routeColor: Int,
    ): ImageBitmap = withContext(Dispatchers.IO) {
        require(path.isNotEmpty()) { "Route has no points" }
        val padding = 32.0

        // Largest zoom at which the route fits inside the padded image.
        var zoom = MAX_ZOOM
        while (zoom > 1) {
            val xs = path.map { worldX(it.lng, zoom) }
            val ys = path.map { worldY(it.lat, zoom) }
            if (xs.max() - xs.min() <= widthPx - 2 * padding &&
                ys.max() - ys.min() <= heightPx - 2 * padding
            ) break
            zoom--
        }

        val xs = path.map { worldX(it.lng, zoom) }
        val ys = path.map { worldY(it.lat, zoom) }
        val originX = (xs.min() + xs.max()) / 2 - widthPx / 2.0
        val originY = (ys.min() + ys.max()) / 2 - heightPx / 2.0

        val bitmap = createBitmap(widthPx, heightPx)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.rgb(230, 230, 230))

        val tilesPerSide = 1 shl zoom
        val tileXs = floor(originX / TILE).toInt()..floor((originX + widthPx - 1) / TILE).toInt()
        val tileYs = floor(originY / TILE).toInt()..floor((originY + heightPx - 1) / TILE).toInt()
        val tiles = coroutineScope {
            tileXs.flatMap { tx -> tileYs.map { ty -> tx to ty } }
                .filter { (_, ty) -> ty in 0 until tilesPerSide }
                .map { (tx, ty) ->
                    async {
                        val wrappedX = ((tx % tilesPerSide) + tilesPerSide) % tilesPerSide
                        val url = tileUrl.replace("{z}", "$zoom")
                            .replace("{x}", "$wrappedX").replace("{y}", "$ty")
                        val bytes = runCatching { Http.get(url) }.getOrNull()
                        Triple(tx, ty, bytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size) })
                    }
                }.awaitAll()
        }
        for ((tx, ty, tile) in tiles) {
            tile ?: continue
            canvas.drawBitmap(
                tile,
                (tx * TILE - originX).toFloat(),
                (ty * TILE - originY).toFloat(),
                null
            )
        }

        val line = Path().apply {
            path.forEachIndexed { i, p ->
                val x = (xs[i] - originX).toFloat()
                val y = (ys[i] - originY).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
        }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        canvas.drawPath(line, stroke.apply { color = Color.WHITE; strokeWidth = 9f })
        canvas.drawPath(line, stroke.apply { color = routeColor; strokeWidth = 5f })

        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        fun marker(index: Int, color: Int) {
            val x = (xs[index] - originX).toFloat()
            val y = (ys[index] - originY).toFloat()
            canvas.drawCircle(x, y, 9f, fill.apply { this.color = Color.WHITE })
            canvas.drawCircle(x, y, 6f, fill.apply { this.color = color })
        }
        marker(0, routeColor)
        marker(path.lastIndex, Color.rgb(211, 47, 47))

        bitmap.asImageBitmap()
    }

    // Web Mercator projection to world pixel coordinates at [zoom].
    private fun worldX(lng: Double, zoom: Int) = (lng + 180.0) / 360.0 * TILE * 2.0.pow(zoom)

    private fun worldY(lat: Double, zoom: Int): Double {
        val rad = Math.toRadians(lat)
        return (1.0 - ln(tan(rad) + 1.0 / kotlin.math.cos(rad)) / PI) / 2.0 * TILE * 2.0.pow(zoom)
    }

    private companion object {
        const val TILE = 256.0
        const val MAX_ZOOM = 18
    }
}
