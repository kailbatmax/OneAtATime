package com.example.util

import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale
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

    fun isEnglish(): Boolean = Locale.getDefault().language.startsWith("en", ignoreCase = true)

    fun toIsoDate(epochDay: Long): String {
        val cal = utcCalFromEpochDay(epochDay)
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
    }

    fun greetingForCurrentHour(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return if (isEnglish()) {
            when {
                hour in 5..11 -> "Good morning"
                hour in 12..19 -> "Good afternoon"
                else -> "Good evening"
            }
        } else {
            when {
                hour in 5..11 -> "Buenos días"
                hour in 12..19 -> "Buenas tardes"
                else -> "Buenas noches"
            }
        }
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

    /** Returns 0..6 offset within the week depending on [startsOnSunday]. */
    fun dayOffsetInWeek(epochDay: Long, startsOnSunday: Boolean = false): Int {
        val iso = isoDayOfWeek(epochDay) // 1=Mon .. 7=Sun
        return if (startsOnSunday) {
            if (iso == 7) 0 else iso
        } else {
            iso - 1
        }
    }

    fun startOfWeekEpochDay(epochDay: Long, startsOnSunday: Boolean = false): Long {
        return epochDay - dayOffsetInWeek(epochDay, startsOnSunday)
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

    fun monthCalendarWeeks(ym: YearMonthKey, startsOnSunday: Boolean = false): List<List<Long?>> {
        val firstDay = firstDayOfMonthEpochDay(ym)
        val leadingEmpty = dayOffsetInWeek(firstDay, startsOnSunday)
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

    fun weekEpochDays(epochDay: Long, startsOnSunday: Boolean = false): List<Long> {
        val start = startOfWeekEpochDay(epochDay, startsOnSunday)
        return (0L..6L).map { start + it }
    }

    private val monthNamesEs = listOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre",
    )

    private val monthNamesEn = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December",
    )

    private val shortMonthNamesEs = listOf(
        "ene", "feb", "mar", "abr", "may", "jun",
        "jul", "ago", "sep", "oct", "nov", "dic",
    )

    private val shortMonthNamesEn = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
    )

    private val weekdayInitialsMonEs = listOf("L", "M", "X", "J", "V", "S", "D")
    private val weekdayInitialsSunEs = listOf("D", "L", "M", "X", "J", "V", "S")
    private val weekdayInitialsMonEn = listOf("M", "T", "W", "T", "F", "S", "S")
    private val weekdayInitialsSunEn = listOf("S", "M", "T", "W", "T", "F", "S")

    private val weekdayShortMonEs = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
    private val weekdayShortMonEn = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    private val weekdayNamesEs = listOf(
        "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo",
    )
    private val weekdayNamesEn = listOf(
        "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday",
    )

    private fun activeMonthNames(): List<String> = if (isEnglish()) monthNamesEn else monthNamesEs
    private fun activeShortMonths(): List<String> = if (isEnglish()) shortMonthNamesEn else shortMonthNamesEs
    private fun activeWeekdays(): List<String> = if (isEnglish()) weekdayNamesEn else weekdayNamesEs
    private fun activeShortWeekdays(): List<String> = if (isEnglish()) weekdayShortMonEn else weekdayShortMonEs

    fun weekdayInitials(startsOnSunday: Boolean = false): List<String> =
        if (isEnglish()) {
            if (startsOnSunday) weekdayInitialsSunEn else weekdayInitialsMonEn
        } else {
            if (startsOnSunday) weekdayInitialsSunEs else weekdayInitialsMonEs
        }

    fun shortWeekdayName(epochDay: Long): String =
        activeShortWeekdays()[isoDayOfWeek(epochDay) - 1]

    fun formatMonthYear(ym: YearMonthKey): String =
        "${activeMonthNames()[ym.month - 1]} ${ym.year}"

    fun formatFullDate(epochDay: Long): String {
        val dow = activeWeekdays()[isoDayOfWeek(epochDay) - 1]
        val day = dayOfMonth(epochDay)
        val month = activeShortMonths()[monthOfYear(epochDay) - 1]
        return if (isEnglish()) "$dow, $month $day" else "$dow, $day $month"
    }

    fun formatShortDayMonth(epochDay: Long): String {
        val day = dayOfMonth(epochDay)
        val month = activeShortMonths()[monthOfYear(epochDay) - 1]
        return if (isEnglish()) "$month $day" else "$day $month"
    }

    fun shortMonthAbbrev(epochDay: Long): String {
        val raw = activeShortMonths()[monthOfYear(epochDay) - 1]
        return raw.replaceFirstChar { it.uppercaseChar() }
    }

    fun fullWeekdayName(isoDay: Int): String =
        activeWeekdays()[(isoDay - 1).coerceIn(0, 6)]

    fun formatWeekRange(weekStartEpochDay: Long): String {
        val weekEndEpochDay = weekStartEpochDay + 6L
        val startDay = dayOfMonth(weekStartEpochDay)
        val endDay = dayOfMonth(weekEndEpochDay)
        val months = activeShortMonths()
        val startMonth = months[monthOfYear(weekStartEpochDay) - 1]
        val endMonth = months[monthOfYear(weekEndEpochDay) - 1]
        return if (isEnglish()) {
            if (startMonth == endMonth) "$startMonth $startDay – $endDay" else "$startMonth $startDay – $endMonth $endDay"
        } else {
            if (startMonth == endMonth) "$startDay – $endDay $endMonth" else "$startDay $startMonth – $endDay $endMonth"
        }
    }

    fun monthName(month: Int): String =
        activeMonthNames()[(month - 1).coerceIn(0, 11)]
}
