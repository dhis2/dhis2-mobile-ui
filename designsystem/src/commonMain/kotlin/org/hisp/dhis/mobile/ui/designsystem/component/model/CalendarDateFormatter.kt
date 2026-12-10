package org.hisp.dhis.mobile.ui.designsystem.component.model

/**
 * Converts between the values DHIS2 stores (ISO 8601 Gregorian `yyyy-MM-dd`, optionally followed
 * by `THH:mm…`) and text in any [CalendarSystem]. Use it to show dates outside of the inputs
 * (lists, cards, headers) exactly as [InputDateTime] shows them.
 *
 * Supported pattern tokens: `yyyy` (year), `MMMM` (month name), `MM` / `M` (month number),
 * `dd` / `d` (day). Any other character is copied literally.
 */
object CalendarDateFormatter {
    const val DEFAULT_PATTERN = "dd/MM/yyyy"

    private val ISO_DATE = Regex("""^(\d{4})-(\d{2})-(\d{2})""")

    /** UTC millis of an ISO `yyyy-MM-dd` date (anything after the date is ignored). */
    fun isoToEpochMillis(isoDate: String): Long? {
        val match = ISO_DATE.find(isoDate) ?: return null
        val (year, month, day) = match.destructured
        return CalendarMath.gregorianToMillis(year.toInt(), month.toInt(), day.toInt())
    }

    /** ISO `yyyy-MM-dd` of the UTC day containing [millis]. */
    fun epochMillisToIso(millis: Long): String {
        val date = CalendarMath.millisToGregorian(millis)
        return "${date.year.toString().padStart(4, '0')}-${date.month.pad2()}-${date.day.pad2()}"
    }

    /** The date in [calendar] of an ISO value, or null if it cannot be parsed or represented. */
    fun fromIso(
        isoDate: String,
        calendar: CalendarSystem,
    ): CalendarDate? = isoToEpochMillis(isoDate)?.let(calendar::fromEpochMillis)

    /** ISO `yyyy-MM-dd` of [date] in [calendar], or null if [date] is not valid there. */
    fun toIso(
        date: CalendarDate,
        calendar: CalendarSystem,
    ): String? = calendar.toEpochMillis(date.year, date.month, date.day)?.let(::epochMillisToIso)

    /** Formats [date] of [calendar] with [pattern]. */
    fun format(
        date: CalendarDate,
        calendar: CalendarSystem,
        pattern: String = DEFAULT_PATTERN,
    ): String =
        buildString {
            tokenize(pattern).forEach { token ->
                when (token) {
                    "yyyy" -> append(calendar.formatNumber(date.year, 4))
                    "MMMM" -> append(calendar.monthName(date.year, date.month))
                    "MM" -> append(calendar.formatNumber(date.month, 2))
                    "M" -> append(calendar.formatNumber(date.month))
                    "dd" -> append(calendar.formatNumber(date.day, 2))
                    "d" -> append(calendar.formatNumber(date.day))
                    else -> append(token)
                }
            }
        }

    /** Formats an ISO value in [calendar], or returns null if it cannot be converted. */
    fun formatIso(
        isoDate: String,
        calendar: CalendarSystem,
        pattern: String = DEFAULT_PATTERN,
    ): String? = fromIso(isoDate, calendar)?.let { format(it, calendar, pattern) }

    /**
     * Parses [text] written with [pattern] in [calendar]. Accepts any decimal digits (Latin,
     * Devanagari…). Returns null when the text does not match or the date does not exist.
     */
    fun parse(
        text: String,
        calendar: CalendarSystem,
        pattern: String = DEFAULT_PATTERN,
    ): CalendarDate? {
        val input = CalendarMath.normalizeDigits(text)
        var position = 0
        var year: Int? = null
        var month: Int? = null
        var day: Int? = null

        fun readNumber(
            minLength: Int,
            maxLength: Int,
        ): Int? {
            var end = position
            while (end < input.length && end - position < maxLength && input[end] in '0'..'9') end++
            if (end - position < minLength) return null
            return input.substring(position, end).toInt().also { position = end }
        }

        for (token in tokenize(pattern)) {
            when (token) {
                "yyyy" -> year = readNumber(4, 4) ?: return null
                "MM" -> month = readNumber(2, 2) ?: return null
                "M" -> month = readNumber(1, 2) ?: return null
                "dd" -> day = readNumber(2, 2) ?: return null
                "d" -> day = readNumber(1, 2) ?: return null
                "MMMM" -> {
                    // Month names do not depend on the year in the bundled calendars
                    val y = year ?: calendar.yearRange.first
                    val index =
                        (1..calendar.monthsPerYear).firstOrNull { m ->
                            input.startsWith(calendar.monthName(y, m), position, ignoreCase = true)
                        } ?: return null
                    position += calendar.monthName(y, index).length
                    month = index
                }

                else -> {
                    if (!input.startsWith(token, position)) return null
                    position += token.length
                }
            }
        }
        if (position != input.length) return null
        val date = CalendarDate(year ?: return null, month ?: return null, day ?: return null)
        return date.takeIf { calendar.isValidDate(it.year, it.month, it.day) }
    }

    private fun tokenize(pattern: String): List<String> {
        val tokens = mutableListOf<String>()
        var i = 0
        while (i < pattern.length) {
            val token = TOKENS.firstOrNull { pattern.startsWith(it, i) } ?: pattern[i].toString()
            tokens += token
            i += token.length
        }
        return tokens
    }

    private val TOKENS = listOf("yyyy", "MMMM", "MM", "M", "dd", "d")

    private fun Int.pad2() = toString().padStart(2, '0')
}
