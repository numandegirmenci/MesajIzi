package app.clearsms.ui.finance

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.clearsms.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.ROOT)

@Composable
internal fun financePeriodLabel(period: FinancePeriod): String =
    if (period.start == null || period.endExclusive == null) {
        stringResource(R.string.finance_period_all)
    } else {
        stringResource(
            R.string.finance_period_range,
            period.start.format(dateFormat),
            period.endExclusive.minusDays(1).format(dateFormat),
        )
    }

@Composable
internal fun FinancePeriodDialog(
    period: FinancePeriod,
    cycleDay: Int,
    onSelect: (FinancePeriod?) -> Unit,
    onCycleDay: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val today = LocalDate.now()
    val current = FinancePeriod.current(today, cycleDay)
    var start by remember { mutableStateOf(period.start ?: checkNotNull(current.start)) }
    var end by remember { mutableStateOf(period.endExclusive?.minusDays(1) ?: today) }
    var day by remember { mutableStateOf(cycleDay.toString()) }
    val validDay = day.toIntOrNull()?.takeIf { it in 1..31 }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.finance_period_choose)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TextButton(onClick = { onSelect(null) }) {
                    Text(stringResource(R.string.finance_period_current))
                }
                TextButton(
                    onClick = {
                        onSelect(FinancePeriod.current(checkNotNull(current.start).minusDays(1), cycleDay))
                    },
                ) {
                    Text(stringResource(R.string.finance_period_previous))
                }
                TextButton(onClick = { onSelect(FinancePeriod.ALL) }) {
                    Text(stringResource(R.string.finance_period_all))
                }
                OutlinedTextField(
                    value = day,
                    onValueChange = { day = it.filter(Char::isDigit).take(2) },
                    label = { Text(stringResource(R.string.finance_period_cycle_day)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = validDay == null,
                )
                OutlinedButton(
                    onClick = { validDay?.let(onCycleDay) },
                    enabled = validDay != null,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.finance_period_save_cycle))
                }
                FinanceDateButton(R.string.finance_period_start, start) { start = it }
                FinanceDateButton(R.string.finance_period_end, end) { end = it }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSelect(FinancePeriod.custom(start, end)) }, enabled = end >= start) {
                Text(stringResource(R.string.finance_period_apply))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@Composable
private fun FinanceDateButton(
    label: Int,
    date: LocalDate,
    onDate: (LocalDate) -> Unit,
) {
    val context = LocalContext.current
    OutlinedButton(
        onClick = {
            DatePickerDialog(
                context,
                { _, year, month, day -> onDate(LocalDate.of(year, month + 1, day)) },
                date.year,
                date.monthValue - 1,
                date.dayOfMonth,
            ).show()
        },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(stringResource(label) + ": " + date.format(dateFormat))
    }
}
