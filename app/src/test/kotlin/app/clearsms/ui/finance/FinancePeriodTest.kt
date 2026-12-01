package app.clearsms.ui.finance

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class FinancePeriodTest {
    private val zone = ZoneId.of("Europe/Istanbul")

    @Test
    fun `fifth day cycle includes previous month until next boundary`() {
        val period = FinancePeriod.current(LocalDate.of(2026, 12, 1), 5)
        assertThat(period.start).isEqualTo(LocalDate.of(2026, 11, 5))
        assertThat(period.endExclusive).isEqualTo(LocalDate.of(2026, 12, 5))
        assertThat(period.contains(at(2026, 11, 5), zone)).isTrue()
        assertThat(period.contains(at(2026, 12, 4), zone)).isTrue()
        assertThat(period.contains(at(2026, 12, 5), zone)).isFalse()
    }

    @Test
    fun `short months clamp the cycle day without skipping days`() {
        val period = FinancePeriod.current(LocalDate.of(2027, 2, 28), 31)
        assertThat(period.start).isEqualTo(LocalDate.of(2027, 2, 28))
        assertThat(period.endExclusive).isEqualTo(LocalDate.of(2027, 3, 31))
    }

    @Test
    fun `custom end date is inclusive and all history is unbounded`() {
        val date = LocalDate.of(2026, 11, 30)
        val period = FinancePeriod.custom(date, date)
        assertThat(period.contains(at(2026, 11, 30), zone)).isTrue()
        assertThat(period.contains(at(2026, 12, 1), zone)).isFalse()
        assertThat(FinancePeriod.ALL.contains(at(2020, 1, 1), zone)).isTrue()
    }

    private fun at(
        year: Int,
        month: Int,
        day: Int,
    ): Long =
        LocalDate
            .of(year, month, day)
            .atStartOfDay(zone)
            .toInstant()
            .toEpochMilli()
}
