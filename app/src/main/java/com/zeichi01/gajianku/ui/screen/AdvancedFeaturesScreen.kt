package com.zeichi01.gajianku.ui.screen

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.zeichi01.gajianku.data.backup.DatabaseBackupManager
import com.zeichi01.gajianku.notification.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AdvancedFeaturesScreen(
    onOpenStatistics: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val activity = context.findActivity()
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var reminderEnabled by remember { mutableStateOf(ReminderScheduler.isEnabled(context)) }
    var confirmRestore by remember { mutableStateOf(false) }

    fun afterDatabaseOperation() {
        activity?.recreate()
    }

    fun enableReminder() {
        ReminderScheduler.setEnabled(context, true)
        reminderEnabled = true
    }

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) enableReminder()
        else scope.launch { snackbar.showSnackbar("Izin notifikasi diperlukan untuk menampilkan ringkasan.") }
    }
    val backupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/vnd.sqlite3")
    ) { uri ->
        if (uri != null) scope.launch {
            val result = DatabaseBackupManager.export(context, uri)
            snackbar.showSnackbar(
                if (result.isSuccess) "Backup berhasil disimpan." else "Backup gagal: ${result.exceptionOrNull()?.message}"
            )
            if (result.isSuccess) afterDatabaseOperation()
        }
    }
    val restoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) scope.launch {
            val result = DatabaseBackupManager.restore(context, uri)
            snackbar.showSnackbar(
                if (result.isSuccess) "Pemulihan berhasil. Aplikasi memuat data backup." else "Pemulihan gagal: ${result.exceptionOrNull()?.message}"
            )
            if (result.isSuccess) afterDatabaseOperation()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Fitur Lanjutan") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Statistik dan ekspor", style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                    Text(
                        "Lihat tren enam bulan dan pengeluaran per kategori. Simpan laporan sebagai CSV atau PDF.",
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(onClick = onOpenStatistics, modifier = Modifier.fillMaxWidth()) {
                        Text("Buka statistik")
                    }
                }
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Backup dan pemulihan", style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                    Text(
                        "Backup menyimpan salinan database ke lokasi pilihanmu. Pemulihan akan mengganti semua data lokal dengan isi backup.",
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { backupLauncher.launch("gajianku-backup.db") },
                            modifier = Modifier.weight(1f)
                        ) { Text("Buat backup") }
                        Button(
                            onClick = { confirmRestore = true },
                            modifier = Modifier.weight(1f)
                        ) { Text("Pulihkan") }
                    }
                }
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Pengingat ringkasan harian", style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                        Text(
                            "Setiap hari sekitar pukul 20.00, tampilkan total pengeluaran bulan ini dan jumlah target aktif.",
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = { enabled ->
                            if (!enabled) {
                                ReminderScheduler.setEnabled(context, false)
                                reminderEnabled = false
                            } else if (
                                Build.VERSION.SDK_INT >= 33 &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                enableReminder()
                            }
                        }
                    )
                }
            }
        }
    }

    if (confirmRestore) {
        AlertDialog(
            onDismissRequest = { confirmRestore = false },
            title = { Text("Pulihkan backup?") },
            text = { Text("Semua data lokal saat ini akan diganti oleh isi file backup. Pilih file backup GajianKu yang valid.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmRestore = false
                        restoreLauncher.launch(arrayOf("application/vnd.sqlite3", "application/octet-stream", "*/*"))
                    }
                ) { Text("Pilih file") }
            },
            dismissButton = {
                TextButton(onClick = { confirmRestore = false }) { Text("Batal") }
            }
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is android.content.ContextWrapper -> baseContext.findActivity()
    else -> null
}
