package app.clearsms.ui.finance

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/** Half-open local date interval: the boundary day belongs to the next cycle. */
data class FinancePeriod(
    val start: LocalDate?,
    val endExclusive: LocalDate?,
) {
    init {
        require(
            (start == null && endExclusive == null) ||
                (start != null && endExclusive != null && start < endExclusive),
        )
    }

    fun contains(
        timestamp: Long,
        zone: ZoneId,
    ): Boolean {
        val date = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        return start == null || (date >= start && date < checkNotNull(endExclusive))
    }

    companion object {
        val ALL = FinancePeriod(null, null)

        fun current(
            today: LocalDate,
            day: Int,
        ): FinancePeriod {
            require(day in 1..31)
            val month = YearMonth.from(today)
            val boundary = month.atDay(day.coerceAtMost(month.lengthOfMonth()))
            val startMonth = if (today < boundary) month.minusMonths(1) else month
            val endMonth = startMonth.plusMonths(1)
            return FinancePeriod(
                startMonth.atDay(day.coerceAtMost(startMonth.lengthOfMonth())),
                endMonth.atDay(day.coerceAtMost(endMonth.lengthOfMonth())),
            )
        }

        fun custom(
            start: LocalDate,
            endInclusive: LocalDate,
        ): FinancePeriod = FinancePeriod(start, endInclusive.plusDays(1))
    }
}
