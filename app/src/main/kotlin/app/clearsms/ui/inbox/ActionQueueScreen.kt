package app.clearsms.ui.inbox

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.clearsms.R
import app.clearsms.data.db.MessageEntity
import app.clearsms.ui.common.RelativeTime
import app.clearsms.ui.common.rememberRelativeTimeStrings
import app.clearsms.ui.components.TooltipIconButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActionQueueScreen(
    onBack: () -> Unit,
    onOpenMessage: (Long, Long) -> Unit,
    viewModel: ActionQueueViewModel = hiltViewModel(),
) {
    val queue by viewModel.queue.collectAsStateWithLifecycle()
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var reminder by remember { mutableStateOf<MessageEntity?>(null) }
    val dates = rememberRelativeTimeStrings()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val reportRows = actionReportRows(queue)
    val export =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
            if (uri != null) {
                scope.launch {
                    val success =
                        withContext(Dispatchers.IO) {
                            try {
                                context.contentResolver.openOutputStream(uri)?.use { output ->
                                    ActionReport.writeCsv(output, reportRows, dates.is24Hour, dates.locale)
                                    true
                                } ?: false
                            } catch (_: IOException) {
                                false
                            } catch (_: SecurityException) {
                                false
                            }
                        }
                    val result = if (success) R.string.action_queue_export_ok else R.string.action_queue_export_error
                    Toast.makeText(context, result, Toast.LENGTH_SHORT).show()
                }
            }
        }
    val exportPdf =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
            if (uri != null) {
                scope.launch {
                    val success =
                        withContext(Dispatchers.IO) {
                            try {
                                context.contentResolver.openOutputStream(uri)?.use { output ->
                                    ActionReport.writePdf(output, reportRows, dates.is24Hour, dates.locale)
                                    true
                                } ?: false
                            } catch (_: IOException) {
                                false
                            } catch (_: SecurityException) {
                                false
                            }
                        }
                    val result = if (success) R.string.action_queue_export_ok else R.string.action_queue_export_error
                    Toast.makeText(context, result, Toast.LENGTH_SHORT).show()
                }
            }
        }
    val groups = listOf(queue.pending, queue.deferred, queue.completed)
    val labels = listOf(R.string.action_queue_pending, R.string.action_queue_deferred, R.string.action_queue_completed)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.action_queue_title)) },
                navigationIcon = {
                    TooltipIconButton(
                        label = stringResource(R.string.action_queue_back),
                        onClick = onBack,
                        icon = Icons.AutoMirrored.Outlined.ArrowBack,
                    )
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            ElevatedCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                Column(Modifier.padding(12.dp)) {
                    Text(stringResource(R.string.action_queue_today), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.action_queue_summary, summary.payment, summary.outage, summary.security))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { export.launch("MesajIzi-rapor.csv") }) {
                            Text(stringResource(R.string.action_queue_csv))
                        }
                        TextButton(onClick = { exportPdf.launch("MesajIzi-rapor.pdf") }) {
                            Text(stringResource(R.string.action_queue_pdf))
                        }
                    }
                }
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(labels.indices.toList()) { index ->
                    FilterChip(
                        selected = tab == index,
                        onClick = { tab = index },
                        label = { Text(stringResource(labels[index]) + " " + groups[index].size) },
                    )
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (groups[tab].isEmpty()) {
                    item { Text(stringResource(R.string.action_queue_empty)) }
                }
                items(groups[tab], key = { it.id }) { message ->
                    ElevatedCard {
                        Column(Modifier.fillMaxWidth().padding(12.dp)) {
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenMessage(message.threadId, message.id) },
                            ) {
                                Text(message.sender, style = MaterialTheme.typography.titleMedium)
                                Text(RelativeTime.dateLabel(message.timestamp, dates), style = MaterialTheme.typography.labelSmall)
                                Text(message.body, style = MaterialTheme.typography.bodyMedium)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (tab == 0) {
                                    TextButton(onClick = { viewModel.complete(message) }) {
                                        Text(stringResource(R.string.action_queue_done))
                                    }
                                    TextButton(onClick = { reminder = message }) {
                                        Text(stringResource(R.string.action_queue_remind))
                                    }
                                } else {
                                    TextButton(onClick = { viewModel.reopen(message) }) {
                                        Text(stringResource(R.string.action_queue_reopen))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    reminder?.let { message ->
        AlertDialog(
            onDismissRequest = { reminder = null },
            title = { Text(stringResource(R.string.action_queue_remind)) },
            text = {
                Column {
                    TextButton(
                        onClick = {
                            viewModel.remindLater(message, 1)
                            reminder = null
                        },
                    ) {
                        Text(stringResource(R.string.action_queue_hour))
                    }
                    TextButton(
                        onClick = {
                            viewModel.remindLater(message, 24)
                            reminder = null
                        },
                    ) {
                        Text(stringResource(R.string.action_queue_day))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { reminder = null }) {
                    Text(stringResource(R.string.action_queue_cancel))
                }
            },
        )
    }
}
