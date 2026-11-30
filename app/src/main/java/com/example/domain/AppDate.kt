package com.example.domain

import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

enum class DaySlot(
    val shortLabel: String,
    val fullName: String,
    val calendarDayOfWeek: Int,
    val isoIndex: Int // 1 = Mon .. 7 = Sun
) {
    MONDAY("M", "Monday", Calendar.MONDAY, 1),
    TUESDAY("T", "Tuesday", Calendar.TUESDAY, 2),
    WEDNESDAY("W", "Wednesday", Calendar.WEDNESDAY, 3),
    THURSDAY("T", "Thursday", Calendar.THURSDAY, 4),
    FRIDAY("F", "Friday", Calendar.FRIDAY, 5),
    SATURDAY("S", "Saturday", Calendar.SATURDAY, 6),
    SUNDAY("S", "Sunday", Calendar.SUNDAY, 7);

    val isTrainingDay: Boolean
        get() = this == MONDAY || this == TUESDAY || this == SATURDAY || this == SUNDAY

    companion object {
        fun fromCalendarDay(calendarDay: Int): DaySlot {
            return entries.firstOrNull { it.calendarDayOfWeek == calendarDay } ?: MONDAY
        }
    }
}

data class DateInfo(
    val epochDay: Long,
    val year: Int,
    val month: Int, // 1..12
    val dayOfMonth: Int,
    val daySlot: DaySlot,
    val hourOfDay: Int, // 0..23
    val minute: Int // 0..59
) {
    fun formattedShort(): String {
        val monthNames = arrayOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        )
        return "${monthNames[(month - 1).coerceIn(0, 11)]} $dayOfMonth"
    }

    fun formattedFull(): String {
        return "${daySlot.fullName}, ${formattedShort()}, $year"
    }

    fun formattedIso(): String {
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, dayOfMonth)
    }

    companion object {
        fun now(): DateInfo {
            val cal = Calendar.getInstance()
            return fromCalendar(cal)
        }

        fun fromEpochDay(epochDay: Long): DateInfo {
            val cal = Calendar.getInstance().apply {
                timeInMillis = TimeUnit.DAYS.toMillis(epochDay)
                // Normalize to local noon to avoid DST boundary drift
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return DateInfo(
                epochDay = epochDay,
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
                daySlot = DaySlot.fromCalendarDay(cal.get(Calendar.DAY_OF_WEEK)),
                hourOfDay = 18,
                minute = 30
            )
        }

        fun fromYmd(year: Int, month: Int, dayOfMonth: Int): DateInfo {
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, dayOfMonth)
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return fromCalendar(cal)
        }

        fun fromCalendar(cal: Calendar): DateInfo {
            val localCal = cal.clone() as Calendar
            val year = localCal.get(Calendar.YEAR)
            val month = localCal.get(Calendar.MONTH) + 1
            val day = localCal.get(Calendar.DAY_OF_MONTH)
            val hour = localCal.get(Calendar.HOUR_OF_DAY)
            val minute = localCal.get(Calendar.MINUTE)
            val daySlot = DaySlot.fromCalendarDay(localCal.get(Calendar.DAY_OF_WEEK))
            val utcCal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(year, month - 1, day, 0, 0, 0)
            }
            val epochDay = TimeUnit.MILLISECONDS.toDays(utcCal.timeInMillis)
            return DateInfo(
                epochDay = epochDay,
                year = year,
                month = month,
                dayOfMonth = day,
                daySlot = daySlot,
                hourOfDay = hour,
                minute = minute
            )
        }
    }
}

fun getWeekStartEpochDay(date: DateInfo): Long {
    val offsetFromMonday = date.daySlot.isoIndex - 1
    return date.epochDay - offsetFromMonday
}
