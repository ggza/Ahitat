package gz.rmbgysz.ahitat;

/*
  Created by gz on 2017.02.07..
 */

import android.annotation.SuppressLint;
import android.content.Context;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Objects;
import java.util.TimeZone;


public class DateManager {

    private static final int publicationYear = 2017;
    private static final int minMonth = 0;
    private static final int minDay = 1;
    private static final int maxDay = 31;
    private static final int defaultHour = 11;
    private static final int getDefaultMin = 11;

    private final String timezoneString = "Europe/Budapest";
    private Calendar calendar;
    private final SimpleDateFormat simpleDateFormat;

    private static DateManager instance = null;

    @SuppressLint("SimpleDateFormat")
    private DateManager() {
        this.simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        calendar = Calendar.getInstance(TimeZone.getTimeZone(timezoneString));
    }

    private boolean isValidDate(int year, int month, int day) {
        return (year >= publicationYear) && (month >= minMonth) && (day >= minDay) && (day <= maxDay);
    }

    public static DateManager getInstance() {
        if (instance == null)
            instance = new DateManager();
        return instance;
    }

    public long getMinDate() throws ParseException {
        //TODO: ezekkel lehet megadni, hogy a datepicker milyen tartományt jelenítsen meg most 2018 végére van állítva a vége,
        //TODO: ha kiadjuk a 2019-est akkor ezt át kell írni, esetleg valami konfigba ki lehet tenni
        String minDateString = "2019-01-01";
        return Objects.requireNonNull(simpleDateFormat.parse(minDateString)).getTime();
    }

    public long getMaxDate() throws ParseException {
        String maxDateString = "2027-01-02";
        return Objects.requireNonNull(simpleDateFormat.parse(maxDateString)).getTime();
    }

    public void setActualDate() {
        calendar = Calendar.getInstance(TimeZone.getTimeZone(timezoneString));
    }

    public void setDate(String dateString) throws ParseException {

        String[] result = dateString.split("-");
        int year = Integer.parseInt(result[0]);
        int month = Integer.parseInt(result[1]) - 1;
        int day = Integer.parseInt(result[2]);

        if (isValidDate(year, month, day))
            this.setDate(year, month, day);
    }

    public void setDate(int year, int month, int day) throws ParseException {
        calendar.set(Calendar.YEAR, year);
        calendar.set(Calendar.MONTH, month);
        calendar.set(Calendar.DAY_OF_MONTH, day);
        //setting default time
        calendar.set(Calendar.HOUR,defaultHour);
        calendar.set(Calendar.MINUTE,getDefaultMin);
    }

    public String getDateString() {

        @SuppressLint("DefaultLocale") String formattedMonth = String.format("%02d",calendar.get(Calendar.MONTH) +1);
        @SuppressLint("DefaultLocale") String formattedDay = String.format("%02d",calendar.get(Calendar.DAY_OF_MONTH));

        return calendar.get(Calendar.YEAR) + "-" +
                formattedMonth + "-" + formattedDay;
    }

    public void stepToNextDay() {
        calendar.add(Calendar.DAY_OF_YEAR,1);
    }

    public void stepToPreviousDay() {
        calendar.add(Calendar.DAY_OF_YEAR,-1);
    }

    public String getFormattedDateWithDayName(Context context) {
        return calendar.get(Calendar.YEAR) + ". " +
                context.getResources()
                        .getStringArray(R.array.hungarian_month_names)
                        [calendar.get(Calendar.MONTH)] + " " +
                calendar.get(Calendar.DAY_OF_MONTH) + "., " +
                context.getResources()
                .getStringArray(R.array.hungarian_day_names)
                [calendar.get(Calendar.DAY_OF_WEEK) - 1];

    }

    public int getYear() {
        return calendar.get(Calendar.YEAR);
    }

    public int getMonth() {
        return calendar.get(Calendar.MONTH);
    }

    public int getDay() {
        return calendar.get(Calendar.DAY_OF_MONTH);
    }
}