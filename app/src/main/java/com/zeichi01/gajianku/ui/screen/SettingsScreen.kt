package com.zeichi01.gajianku.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.zeichi01.gajianku.NotificationUtils
import com.zeichi01.gajianku.data.local.entity.Preset
import com.zeichi01.gajianku.data.local.entity.User
import com.zeichi01.gajianku.domain.SupportedBanks

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    user: User,
    presets: List<Preset>,
    onBankChange: (String) -> Unit,
    onPaydayChange: (Int?) -> Unit,
    onActivePresetChange: (Long) -> Unit,
    onOtherIncomeEmergencyPercentChange: (Int) -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var notificationAccessEnabled by remember {
        mutableStateOf(NotificationUtils.isNotificationServiceEnabled(context))
    }
    var bankMenuExpanded by remember { mutableStateOf(false) }
    var paydayMenuExpanded by remember { mutableStateOf(false) }
    var presetMenuExpanded by remember { mutableStateOf(false) }
    var emergencyPercent by remember(user.otherIncomeEmergencyPercent) {
        mutableStateOf(user.otherIncomeEmergencyPercent.toFloat())
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationAccessEnabled =
                    NotificationUtils.isNotificationServiceEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pengaturan") },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text("Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Bank atau e-wallet", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Inbox hanya menerima notifikasi dari sumber yang didukung dan dipilih di sini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Box {
                        OutlinedButton(
                            onClick = { bankMenuExpanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(user.bankName)
                        }
                        DropdownMenu(
                            expanded = bankMenuExpanded,
                            onDismissRequest = { bankMenuExpanded = false }
                        ) {
                            SupportedBanks.all.forEach { bank ->
                                DropdownMenuItem(
                                    text = { Text(bank.displayName) },
                                    onClick = {
                                        bankMenuExpanded = false
                                        onBankChange(bank.displayName)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Tanggal gajian", style = MaterialTheme.typography.titleMedium)
                    Text(
                        user.payday?.let { "Tanggal $it setiap bulan" } ?: "Belum diatur",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        "Tanggal ini disimpan untuk pengaturan alur mendatang. Saat ini pemasukan tetap perlu diklasifikasikan di Inbox.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Box {
                        OutlinedButton(
                            onClick = { paydayMenuExpanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(user.payday?.let { "Ubah tanggal ($it)" } ?: "Pilih tanggal")
                        }
                        DropdownMenu(
                            expanded = paydayMenuExpanded,
                            onDismissRequest = { paydayMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Belum diatur") },
                                onClick = {
                                    paydayMenuExpanded = false
                                    onPaydayChange(null)
                                }
                            )
                            (1..31).forEach { day ->
                                DropdownMenuItem(
                                    text = { Text("Tanggal $day") },
                                    onClick = {
                                        paydayMenuExpanded = false
                                        onPaydayChange(day)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Preset aktif", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Preset ini dipakai untuk gaji pertama pada bulan baru. Gaji tambahan tetap memakai preset alokasi yang sudah berjalan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Box {
                        OutlinedButton(
                            onClick = { presetMenuExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = presets.isNotEmpty()
                        ) {
                            Text(presets.firstOrNull { it.id == user.activePresetId }?.name ?: "Pilih preset")
                        }
                        DropdownMenu(
                            expanded = presetMenuExpanded,
                            onDismissRequest = { presetMenuExpanded = false }
                        ) {
                            presets.forEach { preset ->
                                DropdownMenuItem(
                                    text = { Text(preset.name) },
                                    onClick = {
                                        presetMenuExpanded = false
                                        onActivePresetChange(preset.id)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Pembagian pemasukan lain", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Pemasukan lain dibagi antara Dana Darurat dan Tabungan Wajib. Bagian Tabungan Wajib masuk ke target aktif; sisa yang belum tersalurkan tetap dicatat di Inbox.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text("Dana Darurat: ${emergencyPercent.toInt()}%")
                    Slider(
                        value = emergencyPercent,
                        onValueChange = { emergencyPercent = it },
                        onValueChangeFinished = {
                            onOtherIncomeEmergencyPercentChange(emergencyPercent.toInt())
                        },
                        valueRange = 0f..100f,
                        steps = 19
                    )
                    Text("Tabungan Wajib: ${100 - emergencyPercent.toInt()}%")
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Akses notifikasi", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (notificationAccessEnabled) {
                            "Aktif — Gajianku dapat menerima notifikasi pemasukan dari bank yang dipilih."
                        } else {
                            "Nonaktif — kandidat pemasukan otomatis tidak akan masuk ke Inbox."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (notificationAccessEnabled) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                    Text(
                        "Android menampilkan izin khusus Notification Access. Gajianku menyimpan ringkasan sumber dan nominal, bukan teks asli notifikasi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { NotificationUtils.openNotificationSettings(context) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (notificationAccessEnabled) "Kelola akses" else "Buka pengaturan akses")
                    }
                }
            }
        }
    }
}
