package app.clearsms.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.clearsms.R
import app.clearsms.domain.categorizer.InsightKind
import app.clearsms.domain.categorizer.InsightPriority
import app.clearsms.domain.categorizer.MessageInsight

/** The label describes content; the tone and text independently convey urgency. */
@Composable
fun MessageInsightBadge(insight: MessageInsight) {
    val kind =
        when (insight.kind) {
            InsightKind.ACTION_REQUIRED -> R.string.insight_action
            InsightKind.PAYMENT -> R.string.insight_payment
            InsightKind.FINANCE -> R.string.insight_finance
            InsightKind.SECURITY -> R.string.insight_security
            InsightKind.OUTAGE -> R.string.insight_outage
            InsightKind.SURVEY -> R.string.insight_survey
            InsightKind.INFORMATION -> R.string.insight_information
            InsightKind.VERIFICATION -> R.string.insight_verification
        }
    val (priority, container, content) =
        when (insight.priority) {
            InsightPriority.HIGH -> {
                Triple(
                    R.string.insight_high,
                    MaterialTheme.colorScheme.errorContainer,
                    MaterialTheme.colorScheme.onErrorContainer,
                )
            }

            InsightPriority.NORMAL -> {
                Triple(
                    R.string.insight_normal,
                    MaterialTheme.colorScheme.primaryContainer,
                    MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }

            InsightPriority.LOW -> {
                Triple(
                    R.string.insight_low,
                    MaterialTheme.colorScheme.secondaryContainer,
                    MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }
    Text(
        text = stringResource(R.string.insight_label, stringResource(kind), stringResource(priority)),
        style = MaterialTheme.typography.labelSmall,
        color = content,
        modifier =
            Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(container)
                .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}
