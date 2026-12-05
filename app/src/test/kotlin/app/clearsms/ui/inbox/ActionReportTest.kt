package app.clearsms.ui.inbox

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ActionReportTest {
    @Test
    fun `spreadsheet formula prefixes are neutralized`() {
        assertThat(ActionReport.csvCell("=1+1")).isEqualTo("\"'=1+1\"")
        assertThat(ActionReport.csvCell("Normal")).isEqualTo("\"Normal\"")
        assertThat(ActionReport.csvCell("A\"B")).isEqualTo("\"A\"\"B\"")
    }
}
