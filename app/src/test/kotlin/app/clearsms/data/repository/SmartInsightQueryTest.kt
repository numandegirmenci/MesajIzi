package app.clearsms.data.repository

import app.clearsms.domain.categorizer.InsightKind
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.util.concurrent.TimeUnit

class SmartInsightQueryTest {
    @Test
    fun `natural Turkish action search matches stored intent`() {
        assertThat(SmartInsightQuery.parse("İşlem yapmam gereken mesajlar")?.kind).isEqualTo(InsightKind.ACTION_REQUIRED)
        assertThat(SmartInsightQuery.parse("BEDAŞ")).isNull()
    }

    @Test
    fun `relative period respects narrower manual date filter`() {
        val search = requireNotNull(SmartInsightQuery.parse("Son bir aydaki elektrik kesintileri"))
        val now = TimeUnit.DAYS.toMillis(100)
        val cutoff = now - TimeUnit.DAYS.toMillis(7)
        assertThat(search.cutoff(now, cutoff)).isEqualTo(cutoff)
    }
}
