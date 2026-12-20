package com.zeichi01.gajianku.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.zeichi01.gajianku.data.local.entity.EmergencyFund
import com.zeichi01.gajianku.data.local.entity.EmergencyFundHistory
import com.zeichi01.gajianku.ui.theme.LocalAppSemanticColors
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyFundScreen(
    emergencyFund: EmergencyFund?,
    history: List<EmergencyFundHistory>,
    onUseFund: (Long, String) -> Unit,
    onBackClick: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    val semanticColors = LocalAppSemanticColors.current
    val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tabungan Darurat") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // KARTU SALDO
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = semanticColors.expenseContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Saldo Darurat", style = MaterialTheme.typography.titleMedium, color = semanticColors.onExpenseContainer)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = formatter.format(emergencyFund?.currentBalance ?: 0L),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = semanticColors.onExpenseContainer
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { showDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = semanticColors.expense)
                        ) {
                            Text("Pakai Dana Darurat")
                        }
                    }
                }
            }

            // RIWAYAT
            item {
                Text("Riwayat Pemakaian", style = MaterialTheme.typography.titleMedium)
            }

            if (history.isEmpty()) {
                item {
                    Text("Belum ada riwayat pemakaian.", style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                items(history) { item ->
                    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("in", "ID"))
                    val dateStr = sdf.format(Date(item.createdAt))
                    val isUsage = item.type == "PAKAI"

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(item.note, style = MaterialTheme.typography.bodyLarge)
                                Text(dateStr, style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                text = if (isUsage) "- ${formatter.format(item.amount)}" else "+ ${formatter.format(item.amount)}",
                                color = if (isUsage) semanticColors.expense else semanticColors.income,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
        }
    }

    // DIALOG PAKAI DARURAT (Sama seperti di ProfileScreen sebelumnya)
    if (showDialog) {
        var amountText by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Pakai Dana Darurat") },
            text = {
                Column {
                    Text("Gunakan hanya untuk keadaan mendesak!", style = MaterialTheme.typography.bodySmall, color = semanticColors.expense)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { if (it.all { char -> char.isDigit() }) amountText = it },
                        label = { Text("Nominal (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Untuk apa? (Misal: Ban bocor)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = amountText.toLongOrNull()
                        if (amount != null && amount > 0 && note.isNotBlank()) {
                            onUseFund(amount, note)
                            showDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = semanticColors.expense)
                ) {
                    Text("Gunakan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Batal") }
            }
        )
    }
}