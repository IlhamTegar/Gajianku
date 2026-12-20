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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.zeichi01.gajianku.ui.theme.LocalAppSemanticColors
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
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
    IGNORE,
    UNDO
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun IncomeInboxScreen(
    incoming: List<IncomingNotification>,
    message: String?,
    onApplyAsSalary: (Long) -> Unit,
    onApplyAsOther: (Long) -> Unit,
    onIgnore: (Long) -> Unit,
    onUndo: (Long) -> Unit,
    onAddManualIncome: (Long) -> Unit,
    onCorrectParserFailure: (Long, Long) -> Unit,
    onMessageShown: () -> Unit,
    onBackClick: () -> Unit
) {
    val semanticColors = LocalAppSemanticColors.current
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedItem by remember { mutableStateOf<IncomingNotification?>(null) }
    var selectedAction by remember { mutableStateOf<IncomeAction?>(null) }
    var manualDialogOpen by remember { mutableStateOf(false) }
    var manualTargetId by remember { mutableStateOf<Long?>(null) }
    var manualAmountText by remember { mutableStateOf("") }
    val pending = incoming.filter { it.status == "PENDING" }
    val parseFailures = incoming.filter { it.status == "PARSE_FAILED" }
    val history = incoming.filter { it.status != "PENDING" && it.status != "PARSE_FAILED" }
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
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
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
                    OutlinedButton(
                        onClick = {
                            manualTargetId = null
                            manualAmountText = ""
                            manualDialogOpen = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Text("Catat pemasukan manual")
                    }
                }
            }

            if (pending.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        colors = androidx.compose.material3.CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                "Inbox sedang kosong",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Pemasukan yang dikenali akan muncul di sini. Anda juga bisa mencatatnya sendiri.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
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

            if (parseFailures.isNotEmpty()) {
                item {
                    Text(
                        text = "Perlu dilengkapi (" + parseFailures.size + ")",
                        modifier = Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(parseFailures, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = androidx.compose.material3.CardDefaults.cardColors(
                            containerColor = semanticColors.expenseContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                item.rawText,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                item.parseError ?: "Nominal transaksi belum dapat dikenali.",
                                style = MaterialTheme.typography.bodySmall
                            )
                            TextButton(
                                onClick = {
                                    manualTargetId = item.id
                                    manualAmountText = ""
                                    manualDialogOpen = true
                                }
                            ) {
                                Text("Isi nominal")
                            }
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
                            if (item.status == "PROCESSED" && item.undoAvailable) {
                                TextButton(
                                    onClick = {
                                        selectedItem = item
                                        selectedAction = IncomeAction.UNDO
                                    }
                                ) {
                                    Text("Batalkan dan tinjau ulang")
                                }
                            }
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
            IncomeAction.UNDO -> "Perubahan saldo terkait akan dibalik. Jika saldo terkait sudah berubah sejak transaksi diterapkan, pembatalan akan ditolak. Transaksi akan kembali ke tinjauan."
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
                            IncomeAction.UNDO -> onUndo(item.id)
                        }
                        selectedItem = null
                        selectedAction = null
                    }
                ) {
                    Text(
                        when (action) {
                            IncomeAction.IGNORE -> "Abaikan"
                            IncomeAction.UNDO -> "Batalkan"
                            else -> "Terapkan"
                        }
                    )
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

    if (manualDialogOpen) {
        val amount = manualAmountText.toLongOrNull()
        AlertDialog(
            onDismissRequest = { manualDialogOpen = false },
            title = {
                Text(if (manualTargetId == null) "Catat pemasukan manual" else "Lengkapi nominal pemasukan")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (manualTargetId == null) {
                            "Masukkan nominal yang diterima. Transaksi akan masuk ke Inbox untuk ditinjau sebelum saldo berubah."
                        } else {
                            "Masukkan nominal dari notifikasi ini. Pemasukan akan kembali ke daftar tinjauan tanpa mengubah saldo."
                        }
                    )
                    OutlinedTextField(
                        value = manualAmountText,
                        onValueChange = { input ->
                            if (input.all(Char::isDigit)) manualAmountText = input
                        },
                        label = { Text("Nominal (Rp)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        supportingText = {
                            if (manualAmountText.isNotEmpty() && (amount == null || amount <= 0)) {
                                Text("Masukkan nominal lebih dari nol.")
                            }
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = amount != null && amount > 0,
                    onClick = {
                        amount?.let { value ->
                            val targetId = manualTargetId
                            if (targetId == null) {
                                onAddManualIncome(value)
                            } else {
                                onCorrectParserFailure(targetId, value)
                            }
                        }
                        manualTargetId = null
                        manualDialogOpen = false
                    }
                ) {
                    Text("Simpan ke Inbox")
                }
            },
            dismissButton = {
                TextButton(onClick = { manualDialogOpen = false }) {
                    Text("Batal")
                }
            }
        )
    }
}
