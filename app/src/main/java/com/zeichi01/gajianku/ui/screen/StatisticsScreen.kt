package com.zeichi01.gajianku.ui.screen

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zeichi01.gajianku.ui.viewmodel.MonthSpending
import com.zeichi01.gajianku.ui.viewmodel.StatisticsUiState
import java.text.NumberFormat
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    state: StatisticsUiState,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var message by remember { mutableStateOf<String?>(null) }
    val csvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> if (uri != null) scope.launch { message = writeExport(context, uri, state, false) } }
    val pdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri -> if (uri != null) scope.launch { message = writeExport(context, uri, state, true) } }
    val currency = remember {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }
    }
    val monthFormatter = remember { DateTimeFormatter.ofPattern("MMM yy", Locale("id", "ID")) }
    val maxMonthly = state.months.maxOfOrNull(MonthSpending::total)?.coerceAtLeast(1L) ?: 1L
    val maxCategory = state.categoryTotals.values.maxOrNull()?.coerceAtLeast(1L) ?: 1L
    val reportMessage = message

    androidx.compose.runtime.LaunchedEffect(reportMessage) {
        if (reportMessage != null) snackbar.showSnackbar(reportMessage)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Statistik & Ekspor") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Ekspor data", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { csvLauncher.launch("gajianku-statistik.csv") },
                                modifier = Modifier.weight(1f)
                            ) { Text("CSV") }
                            Button(
                                onClick = { pdfLauncher.launch("gajianku-statistik.pdf") },
                                modifier = Modifier.weight(1f)
                            ) { Text("PDF") }
                        }
                    }
                }
            }
            item { Text("Tren pengeluaran · 6 bulan", style = MaterialTheme.typography.titleLarge) }
            items(state.months, key = MonthSpending::month) { month ->
                val label = runCatching { YearMonth.parse(month.month).format(monthFormatter) }.getOrDefault(month.month)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(label, style = MaterialTheme.typography.bodyMedium)
                        Text(currency.format(month.total), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                    LinearProgressIndicator(
                        progress = { month.total.toFloat() / maxMonthly },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
            item { Text("Pengeluaran per kategori", style = MaterialTheme.typography.titleLarge) }
            if (state.categoryTotals.isEmpty()) {
                item {
                    Text(
                        "Belum ada data pengeluaran. Catat pengeluaran untuk mulai melihat statistik.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(state.categoryTotals.toList(), key = { it.first }) { (name, amount) ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(name, style = MaterialTheme.typography.titleSmall)
                                Text(currency.format(amount), fontWeight = FontWeight.SemiBold)
                            }
                            LinearProgressIndicator(
                                progress = { amount.toFloat() / maxCategory },
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.secondary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

private suspend fun writeExport(
    context: Context,
    uri: Uri,
    state: StatisticsUiState,
    asPdf: Boolean
): String = withContext(Dispatchers.IO) {
    runCatching {
        val resolver = context.contentResolver
        if (asPdf) {
            val document = PdfDocument()
            try {
                val page = document.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 12f }
                var y = 48f
                page.canvas.drawText("GajianKu · Statistik Pengeluaran", 40f, y, paint.apply { textSize = 18f })
                paint.textSize = 12f
                y += 34f
                page.canvas.drawText("Tren pengeluaran enam bulan", 40f, y, paint)
                y += 24f
                state.months.forEach { month ->
                    page.canvas.drawText("${month.month}: Rp${month.total}", 40f, y, paint)
                    y += 20f
                }
                y += 16f
                page.canvas.drawText("Pengeluaran per kategori", 40f, y, paint)
                y += 24f
                state.categoryTotals.forEach { (name, amount) ->
                    if (y <= 800f) {
                        page.canvas.drawText("$name: Rp$amount", 40f, y, paint)
                        y += 20f
                    }
                }
                document.finishPage(page)
                resolver.openOutputStream(uri)?.use(document::writeTo)
                    ?: error("Lokasi tujuan tidak bisa dibuka")
            } finally {
                document.close()
            }
        } else {
            val rows = buildList {
                add("Jenis;Bulan;Kategori;Total (IDR)")
                state.months.forEach { add("Tren;${it.month};;${it.total}") }
                state.categoryTotals.forEach { (name, amount) ->
                    add("Kategori;;${csvCell(name)};$amount")
                }
            }
            resolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use {
                it.write(rows.joinToString("\n"))
            } ?: error("Lokasi tujuan tidak bisa dibuka")
        }
        "Ekspor berhasil disimpan."
    }.getOrElse { "Ekspor gagal: ${it.message ?: "kesalahan berkas"}" }
}

private fun csvCell(value: String): String = "\"${value.replace("\"", "\"\"")}\""
