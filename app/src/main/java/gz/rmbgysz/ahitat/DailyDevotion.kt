package gz.rmbgysz.ahitat

data class DailyDevotion(
    val id: Int,
    val dailyDevotionDate: String,
    private val amTitle: String,
    private val amVerse: String,
    private val amDailyDevotion: String,
    private val amDailyDevotionAuthor: String,
    private val pmTitle: String,
    private val pmVerse: String,
    private val pmDailyDevotion: String,
    private val pmDailyDevotionAuthor: String,
    private val bibleLecture: String,
    private val prayer: String
) {
    private fun changeLineBreak(input: String): String {
        return input.replace("<br>", "\n\n")
    }

    val formattedAmTitle: String
        get() = changeLineBreak(amTitle)

    val formattedAmVerse: String
        get() = changeLineBreak(amVerse)

    val formattedAmDailyDevotion: String
        get() = changeLineBreak(amDailyDevotion)

    val formattedAmDailyDevotionAuthor: String
        get() = changeLineBreak(amDailyDevotionAuthor)

    val formattedPmTitle: String
        get() = changeLineBreak(pmTitle)

    val formattedPmVerse: String
        get() = changeLineBreak(pmVerse)

    val formattedPmDailyDevotion: String
        get() = changeLineBreak(pmDailyDevotion)

    val formattedPmDailyDevotionAuthor: String
        get() = changeLineBreak(pmDailyDevotionAuthor)

    val formattedBibleLecture: String
        get() = changeLineBreak(bibleLecture)

    val formattedPrayer: String
        get() = changeLineBreak(prayer)
}