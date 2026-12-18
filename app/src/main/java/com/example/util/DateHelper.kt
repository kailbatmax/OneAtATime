package com.example.util

import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone

data class YearMonthKey(
    val year: Int,
    val month: Int, // 1..12
) {
    fun plusMonths(delta: Int): YearMonthKey {
        val totalMonths = year * 12 + (month - 1) + delta
        val newYear = Math.floorDiv(totalMonths, 12)
        val newMonth = Math.floorMod(totalMonths, 12) + 1
        return YearMonthKey(newYear, newMonth)
    }
}

object DateHelper {
    private const val MILLIS_PER_DAY = 86_400_000L
    private val utcTz: TimeZone = TimeZone.getTimeZone("UTC")

    fun todayEpochDay(): Long {
        val local = Calendar.getInstance()
        return toEpochDay(
            year = local.get(Calendar.YEAR),
            month = local.get(Calendar.MONTH) + 1,
            day = local.get(Calendar.DAY_OF_MONTH),
        )
    }

    fun currentYearMonth(): YearMonthKey {
        val local = Calendar.getInstance()
        return YearMonthKey(
            year = local.get(Calendar.YEAR),
            month = local.get(Calendar.MONTH) + 1,
        )
    }

    fun toEpochDay(year: Int, month: Int, day: Int): Long {
        val cal = GregorianCalendar(utcTz).apply {
            clear()
            set(year, month - 1, day, 0, 0, 0)
        }
        return cal.timeInMillis / MILLIS_PER_DAY
    }

    private fun utcCalFromEpochDay(epochDay: Long): GregorianCalendar {
        return GregorianCalendar(utcTz).apply {
            timeInMillis = epochDay * MILLIS_PER_DAY
        }
    }

    fun dayOfMonth(epochDay: Long): Int =
        utcCalFromEpochDay(epochDay).get(Calendar.DAY_OF_MONTH)

    fun monthOfYear(epochDay: Long): Int =
        utcCalFromEpochDay(epochDay).get(Calendar.MONTH) + 1

    fun yearOf(epochDay: Long): Int =
        utcCalFromEpochDay(epochDay).get(Calendar.YEAR)

    fun yearMonthOf(epochDay: Long): YearMonthKey {
        val cal = utcCalFromEpochDay(epochDay)
        return YearMonthKey(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
        )
    }

    /** Returns 1 for Monday .. 7 for Sunday. */
    fun isoDayOfWeek(epochDay: Long): Int {
        return when (utcCalFromEpochDay(epochDay).get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }
    }

    /** Returns epochDay of the Monday starting the ISO week containing [epochDay]. */
    fun startOfWeekEpochDay(epochDay: Long): Long {
        return epochDay - (isoDayOfWeek(epochDay) - 1)
    }

    fun daysInMonth(ym: YearMonthKey): Int {
        val cal = GregorianCalendar(utcTz).apply {
            clear()
            set(ym.year, ym.month - 1, 1, 0, 0, 0)
        }
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun firstDayOfMonthEpochDay(ym: YearMonthKey): Long =
        toEpochDay(ym.year, ym.month, 1)

    /** Returns all weeks for a month grid, where each week is 7 entries (epochDay or null for padding). */
    fun monthCalendarWeeks(ym: YearMonthKey): List<List<Long?>> {
        val firstDay = firstDayOfMonthEpochDay(ym)
        val leadingEmpty = isoDayOfWeek(firstDay) - 1
        val totalDays = daysInMonth(ym)
        val cells = ArrayList<Long?>(leadingEmpty + totalDays + 7)
        repeat(leadingEmpty) { cells.add(null) }
        for (d in 0 until totalDays) {
            cells.add(firstDay + d)
        }
        while (cells.size % 7 != 0) {
            cells.add(null)
        }
        return cells.chunked(7)
    }

    /** Returns the 7 epochDays (Mon..Sun) for the week containing [epochDay]. */
    fun weekEpochDays(epochDay: Long): List<Long> {
        val monday = startOfWeekEpochDay(epochDay)
        return (0L..6L).map { monday + it }
    }

    private val monthNamesEs = listOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre",
    )

    private val shortMonthNamesEs = listOf(
        "ene", "feb", "mar", "abr", "may", "jun",
        "jul", "ago", "sep", "oct", "nov", "dic",
    )

    val weekdayInitialsEs = listOf("L", "M", "X", "J", "V", "S", "D")

    private val weekdayNamesEs = listOf(
        "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo",
    )

    fun formatMonthYear(ym: YearMonthKey): String =
        "${monthNamesEs[ym.month - 1]} ${ym.year}"

    fun formatFullDate(epochDay: Long): String {
        val dow = weekdayNamesEs[isoDayOfWeek(epochDay) - 1]
        val day = dayOfMonth(epochDay)
        val month = shortMonthNamesEs[monthOfYear(epochDay) - 1]
        return "$dow, $day $month"
    }

    fun formatShortDayMonth(epochDay: Long): String {
        val day = dayOfMonth(epochDay)
        val month = shortMonthNamesEs[monthOfYear(epochDay) - 1]
        return "$day $month"
    }
}
