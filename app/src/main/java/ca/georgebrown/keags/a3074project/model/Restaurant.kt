package ca.georgebrown.keags.a3074project.model

data class Restaurant(
    val id: Int,
    val name: String,
    val location: String,
    val rating: String,
    val notes: String = "",
)

private val ratingPattern = Regex("""^\s*([0-5])\s*(/\s*5)?\s*$""")

/** True for "", "4" or "4/5" (0–5). */
fun isValidRating(input: String): Boolean = input.isBlank() || ratingPattern.matches(input)

/** Normalizes "4" or "4 / 5" to "4/5"; blank stays blank. Call only on valid input. */
fun normalizeRating(input: String): String =
    ratingPattern.matchEntire(input)?.let { "${it.groupValues[1]}/5" } ?: input.trim()

/**
 * Seed data: real Toronto restaurants with addresses from OpenStreetMap.
 * Ratings and notes start empty for the user to fill in.
 */
val sampleRestaurants = listOf(
    Restaurant(1, "Pai Northern Thai Kitchen", "18 Duncan St", ""),
    Restaurant(2, "Canoe", "66 Wellington St W", ""),
    Restaurant(3, "Richmond Station", "1 Richmond St W", ""),
    Restaurant(4, "Alo", "163 Spadina Ave", ""),
    Restaurant(5, "Banh Mi Boys", "392 Queen St W", ""),
    Restaurant(6, "Bar Isabel", "797 College St", ""),
    Restaurant(7, "Byblos", "11 Duncan St", ""),
    Restaurant(8, "Khao San Road", "11 Charlotte St", ""),
    Restaurant(9, "Mother's Dumplings", "421 Spadina Ave", ""),
    Restaurant(10, "Ramen Isshin", "421 College St", ""),
    Restaurant(11, "Sukho Thai", "52 Wellington St E", ""),
    Restaurant(12, "Terroni", "57 Adelaide St E", ""),
    Restaurant(13, "The Senator", "249 Victoria St", ""),
    Restaurant(14, "Mamakas Taverna", "80 Ossington Ave", ""),
    Restaurant(15, "Kalyvia", "420 Danforth Ave", ""),
    Restaurant(16, "Patois", "794 Dundas St W", ""),
)
