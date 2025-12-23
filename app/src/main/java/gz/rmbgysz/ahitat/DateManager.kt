package gz.rmbgysz.ahitat

import android.annotation.SuppressLint
import android.content.Context
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*

object DateManager {

    private const val MIN_DAY = 1
    private const val MAX_DAY = 31

    private const val TIMEZONE_STRING = "Europe/Bucharest"
    private var calendar: Calendar
    @SuppressLint("SimpleDateFormat")
    private val simpleDateFormat = SimpleDateFormat("yyyy-MM-dd")

    init {
        calendar = Calendar.getInstance(TimeZone.getTimeZone(TIMEZONE_STRING))
    }

    private fun isValidDate(year: Int, month: Int, day: Int): Boolean {
        val publicationYear = 2017
        val minMonth = 0
        return year >= publicationYear && month >= minMonth && day >= MIN_DAY && day <= MAX_DAY
    }

    @Throws(ParseException::class)
    fun getMinDate(): Long {
        val minDateString = "2019-01-01"
        return simpleDateFormat.parse(minDateString)!!.time
    }

    @Throws(ParseException::class)
    fun getMaxDate(): Long {
        val maxDateString = "2027-01-02"
        return simpleDateFormat.parse(maxDateString)!!.time
    }

    fun setActualDate() {
        calendar = Calendar.getInstance(TimeZone.getTimeZone(TIMEZONE_STRING))
    }

    @Throws(ParseException::class)
    fun setDate(dateString: String) {
        val result = dateString.split("-")
        val year = result[0].toInt()
        val month = result[1].toInt() - 1
        val day = result[2].toInt()

        if (isValidDate(year, month, day)) {
            setDate(year, month, day)
        }
    }

    @Throws(ParseException::class)
    fun setDate(year: Int, month: Int, day: Int) {
        calendar.set(Calendar.YEAR, year)
        calendar.set(Calendar.MONTH, month)
        calendar.set(Calendar.DAY_OF_MONTH, day)
        //setting default time
        val defaultHour = 11
        calendar.set(Calendar.HOUR, defaultHour)
        val getDefaultMin = 11
        calendar.set(Calendar.MINUTE, getDefaultMin)
    }

    fun getDateString(): String {
        val formattedMonth = String.format(Locale.ROOT, "%02d", calendar.get(Calendar.MONTH) + 1)
        val formattedDay = String.format(Locale.ROOT, "%02d", calendar.get(Calendar.DAY_OF_MONTH))
        return "${calendar.get(Calendar.YEAR)}-$formattedMonth-$formattedDay"
    }

    fun stepToNextDay() {
        calendar.add(Calendar.DAY_OF_YEAR, 1)
    }

    fun stepToPreviousDay() {
        calendar.add(Calendar.DAY_OF_YEAR, -1)
    }

    fun getFormattedDateWithDayName(context: Context): String {
        return "${calendar.get(Calendar.YEAR)}. " +
                "${context.resources.getStringArray(R.array.hungarian_month_names)[calendar.get(Calendar.MONTH)]} " +
                "${calendar.get(Calendar.DAY_OF_MONTH)}., " +
                context.resources.getStringArray(R.array.hungarian_day_names)[calendar.get(Calendar.DAY_OF_WEEK) - 1]
    }

    fun getYear(): Int {
        return calendar.get(Calendar.YEAR)
    }

    fun getMonth(): Int {
        return calendar.get(Calendar.MONTH)
    }

    fun getDay(): Int {
        return calendar.get(Calendar.DAY_OF_MONTH)
    }
}