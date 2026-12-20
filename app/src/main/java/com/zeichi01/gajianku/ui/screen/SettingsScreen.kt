package com.zeichi01.gajianku.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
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
import com.zeichi01.gajianku.data.local.entity.Category
import com.zeichi01.gajianku.ui.theme.AppThemeMode
import com.zeichi01.gajianku.data.local.entity.Preset
import com.zeichi01.gajianku.data.local.entity.User
import com.zeichi01.gajianku.domain.SupportedBanks

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    user: User,
    presets: List<Preset>,
    categories: List<Category>,
    themeMode: AppThemeMode,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onBankChange: (String) -> Unit,
    onPaydayChange: (Int?) -> Unit,
    onActivePresetChange: (Long) -> Unit,
    onCreatePreset: (String, Map<Long, Float>) -> Unit,
    onOtherIncomeEmergencyPercentChange: (Int) -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var notificationAccessEnabled by remember {
        mutableStateOf(NotificationUtils.isNotificationServiceEnabled(context))
    }
    var bankMenuExpanded by remember { mutableStateOf(false) }
    var themeMenuExpanded by remember { mutableStateOf(false) }
    var paydayMenuExpanded by remember { mutableStateOf(false) }
    var presetMenuExpanded by remember { mutableStateOf(false) }
    var showPresetEditor by remember { mutableStateOf(false) }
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
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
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
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Tema aplikasi", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Pilih Perangkat, Light, Dark, Persona 3 Reload, atau Pikachu. Perangkat mengikuti mode terang atau gelap sistem.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Box {
                        OutlinedButton(
                            onClick = { themeMenuExpanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(themeMode.displayName)
                        }
                        DropdownMenu(
                            expanded = themeMenuExpanded,
                            onDismissRequest = { themeMenuExpanded = false }
                        ) {
                            AppThemeMode.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.displayName) },
                                    onClick = {
                                        themeMenuExpanded = false
                                        onThemeModeChange(option)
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
                        "Tanggal ini hanya menjadi referensi. Transaksi tetap perlu dipilih sebagai gaji atau pemasukan lain di Inbox.",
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
                    Text(
                        "${presets.count { it.isDefault }} preset bawaan · ${presets.count { !it.isDefault }} preset buatan · Maksimal 5",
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
                                    text = {
                                        Text(if (preset.isDefault) "${preset.name} · Bawaan" else preset.name)
                                    },
                                    onClick = {
                                        presetMenuExpanded = false
                                        onActivePresetChange(preset.id)
                                    }
                                )
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = { showPresetEditor = true },
                        enabled = presets.size < 5 && categories.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (presets.size >= 5) "Batas 5 preset tercapai" else "Buat preset sendiri")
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

    if (showPresetEditor) {
        PresetEditorDialog(
            categories = categories,
            onDismiss = { showPresetEditor = false },
            onSave = { name, percentages ->
                onCreatePreset(name, percentages)
                showPresetEditor = false
            }
        )
    }
}

@Composable
private fun PresetEditorDialog(
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (String, Map<Long, Float>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    val initialValues = remember(categories) {
        val base = if (categories.isEmpty()) 0 else 100 / categories.size
        var remainder = if (categories.isEmpty()) 0 else 100 % categories.size
        categories.associate { category ->
            val value = base + if (remainder-- > 0) 1 else 0
            category.id to value.toString()
        }
    }
    var values by remember(categories) { mutableStateOf(initialValues) }
    val total = values.values.sumOf { it.toIntOrNull() ?: 0 }
    val valid = name.isNotBlank() && total == 100

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().widthIn(max = 540.dp),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier
                    .heightIn(max = 700.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("PRESET BARU", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                Text("Bagi gajimu sesuai caramu", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Atur persentase tiap kategori. Jumlah seluruh bagian harus tepat 100%.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                androidx.compose.material3.OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama preset") },
                    placeholder = { Text("Contoh: Fokus investasi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                categories.forEach { category ->
                    androidx.compose.material3.OutlinedTextField(
                        value = values[category.id] ?: "0",
                        onValueChange = { input ->
                            if (input.isEmpty() || input.all(Char::isDigit)) {
                                values = values + (category.id to input)
                            }
                        },
                        label = { Text(category.name) },
                        suffix = { Text("%") },
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Text(
                    "Total: ${total}%",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (total == 100) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Batal")
                    }
                    Button(
                        onClick = {
                            if (valid) {
                                onSave(name.trim(), values.mapValues { (_, value) -> value.toFloatOrNull() ?: 0f })
                            }
                        },
                        enabled = valid,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Simpan preset")
                    }
                }
            }
        }
    }
}
