package com.zeichi01.gajianku.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zeichi01.gajianku.data.local.entity.IncomingNotification
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class IncomeAction {
    SALARY,
    OTHER,
    IGNORE
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun IncomeInboxScreen(
    incoming: List<IncomingNotification>,
    message: String?,
    onApplyAsSalary: (Long) -> Unit,
    onApplyAsOther: (Long) -> Unit,
    onIgnore: (Long) -> Unit,
    onMessageShown: () -> Unit,
    onBackClick: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedItem by remember { mutableStateOf<IncomingNotification?>(null) }
    var selectedAction by remember { mutableStateOf<IncomeAction?>(null) }
    val pending = incoming.filter { it.status == "PENDING" }
    val history = incoming.filter { it.status != "PENDING" }
    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    }
    val dateFormatter = remember {
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
    }

    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inbox Pemasukan") },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text("Kembali")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Text(
                        text = "Perlu ditinjau (${pending.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Pilih jenis pemasukan sebelum saldo dan target diperbarui.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (pending.isEmpty()) {
                item {
                    Text(
                        text = "Belum ada pemasukan yang menunggu tinjauan.",
                        modifier = Modifier.padding(vertical = 12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            items(pending, key = { it.id }) { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = currencyFormatter.format(item.parsedAmount ?: 0L),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = item.rawText,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = dateFormatter.format(Date(item.createdAt)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    selectedItem = item
                                    selectedAction = IncomeAction.SALARY
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Gaji")
                            }
                            Button(
                                onClick = {
                                    selectedItem = item
                                    selectedAction = IncomeAction.OTHER
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Pemasukan lain")
                            }
                        }
                        TextButton(
                            onClick = {
                                selectedItem = item
                                selectedAction = IncomeAction.IGNORE
                            }
                        ) {
                            Text("Abaikan transaksi")
                        }
                    }
                }
            }

            if (history.isNotEmpty()) {
                item {
                    Text(
                        text = "Riwayat terbaru",
                        modifier = Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(history, key = { it.id }) { item ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = currencyFormatter.format(item.parsedAmount ?: 0L),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = when (item.status) {
                                    "PROCESSED" -> if (item.parsedType == "GAJI") "Diproses sebagai gaji" else "Diproses sebagai pemasukan lain"
                                    "IGNORED" -> "Diabaikan"
                                    else -> item.status
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (item.unallocatedAmount > 0) {
                                Text(
                                    text = "${currencyFormatter.format(item.unallocatedAmount)} belum masuk ke target karena target aktif belum tersedia atau sudah terpenuhi.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = dateFormatter.format(Date(item.createdAt)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    val item = selectedItem
    val action = selectedAction
    if (item != null && action != null) {
        val description = when (action) {
            IncomeAction.SALARY -> "Pemasukan ini akan ditambahkan ke alokasi gaji bulan berjalan."
            IncomeAction.OTHER -> "Separuh pemasukan masuk Dana Darurat dan sisanya dibagikan ke target."
            IncomeAction.IGNORE -> "Transaksi ini ditandai diabaikan dan tidak mengubah saldo."
        }
        AlertDialog(
            onDismissRequest = {
                selectedItem = null
                selectedAction = null
            },
            title = { Text("Konfirmasi pemasukan") },
            text = {
                Text("${currencyFormatter.format(item.parsedAmount ?: 0L)}\n$description")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        when (action) {
                            IncomeAction.SALARY -> onApplyAsSalary(item.id)
                            IncomeAction.OTHER -> onApplyAsOther(item.id)
                            IncomeAction.IGNORE -> onIgnore(item.id)
                        }
                        selectedItem = null
                        selectedAction = null
                    }
                ) {
                    Text(if (action == IncomeAction.IGNORE) "Abaikan" else "Terapkan")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        selectedItem = null
                        selectedAction = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}
