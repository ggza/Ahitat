package gz.rmbgysz.ahitat

data class Favorite(
    val date: String,
    val amTitle: String,
    val pmTitle: String
) {
    val formattedDatum: String
        get() = date.replace('-', '.') + '.'
}