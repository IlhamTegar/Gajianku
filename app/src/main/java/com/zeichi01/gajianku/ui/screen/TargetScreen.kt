package com.zeichi01.gajianku.ui.screen

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import kotlin.math.abs
import com.zeichi01.gajianku.data.local.entity.SavingsTarget
import com.zeichi01.gajianku.ui.theme.LocalAppSemanticColors
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TargetScreen(
    targets: List<SavingsTarget>,
    totalCollected: Long,
    onAddTarget: (String, Long, String) -> Unit,
    onDeleteTarget: (SavingsTarget) -> Unit,
    onReorder: (List<SavingsTarget>) -> Unit,
    onMarkAsBought: (SavingsTarget, Long) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    val semanticColors = LocalAppSemanticColors.current
    var buyingTarget by remember { mutableStateOf<SavingsTarget?>(null) }
    val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))

    val localTargets = remember(targets) { targets.toMutableStateList() }
    val lazyListState = rememberLazyListState()

    var draggingItemIndex by remember { mutableStateOf<Int?>(null) }
    var draggingItemOffset by remember { mutableStateOf(0f) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Target Tabungan") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Target")
            }
        }
    ) { padding ->
        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Total Dana Terkumpul (Semua Target)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = formatter.format(totalCollected),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            if (localTargets.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("Belum ada target tabungan. Klik + untuk menambah.")
                    }
                }
            } else {
                itemsIndexed(
                    items = localTargets,
                    key = { _, target -> target.id }
                ) { index, target ->
                    val isDragging = draggingItemIndex == index
                    val elevation = if (isDragging) 8.dp else 2.dp

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .zIndex(if (isDragging) 1f else 0f)
                            .graphicsLayer {
                                if (isDragging) translationY = draggingItemOffset
                            }
                            .pointerInput(target.id, localTargets.size) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        draggingItemIndex = index
                                        draggingItemOffset = 0f
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        draggingItemOffset += dragAmount.y
                                        val currentIndex = draggingItemIndex
                                            ?: return@detectDragGesturesAfterLongPress
                                        val currentTarget = localTargets.getOrNull(currentIndex)
                                            ?: return@detectDragGesturesAfterLongPress
                                        val currentInfo = lazyListState.layoutInfo.visibleItemsInfo
                                            .firstOrNull { it.key == currentTarget.id }
                                            ?: return@detectDragGesturesAfterLongPress
                                        val draggedCenter = currentInfo.offset +
                                            currentInfo.size / 2f + draggingItemOffset
                                        val nearestTargetInfo = lazyListState.layoutInfo.visibleItemsInfo
                                            .filter { info -> localTargets.any { it.id == info.key } }
                                            .minByOrNull { info ->
                                                abs(info.offset + info.size / 2f - draggedCenter)
                                            } ?: return@detectDragGesturesAfterLongPress
                                        val newIndex = localTargets.indexOfFirst {
                                            it.id == nearestTargetInfo.key
                                        }
                                        if (newIndex >= 0 && newIndex != currentIndex) {
                                            val fromPriority = localTargets[currentIndex].priority
                                            val toPriority = localTargets[newIndex].priority
                                            if (fromPriority == toPriority) {
                                                localTargets.add(newIndex, localTargets.removeAt(currentIndex))
                                                draggingItemIndex = newIndex
                                                draggingItemOffset = 0f
                                            }
                                        }
                                    },
                                    onDragEnd = {
                                        draggingItemIndex = null
                                        draggingItemOffset = 0f
                                        onReorder(localTargets.toList())
                                    },
                                    onDragCancel = {
                                        draggingItemIndex = null
                                        draggingItemOffset = 0f
                                    }
                                )
                            },
                        elevation = CardDefaults.cardElevation(defaultElevation = elevation)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    target.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f)
                                )

                                val priorityColor = when (target.priority) {
                                    "TINGGI" -> semanticColors.expense
                                    "SEDANG" -> semanticColors.warning
                                    else -> MaterialTheme.colorScheme.primary
                                }
                                Text(
                                    text = target.priority,
                                    color = priorityColor,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(end = 8.dp)
                                )

                                IconButton(onClick = { onDeleteTarget(target) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                                }

                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Terkumpul: ${formatter.format(target.currentAmount)}", style = MaterialTheme.typography.bodyMedium)
                            Text("Target: ${formatter.format(target.targetAmount)}", style = MaterialTheme.typography.bodySmall)

                            val progress = (target.currentAmount.toFloat() / target.targetAmount.toFloat()).coerceIn(0f, 1f)
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                            )

                            // Tombol "Tandai Sudah Dibeli" untuk target SIAP_DIBELI
                            if (target.status == "SIAP_DIBELI") {
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { buyingTarget = target },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Text("Tandai Sudah Dibeli")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog "Tandai Sudah Dibeli"
    if (buyingTarget != null) {
        var actualPriceText by remember { mutableStateOf("") }
        val target = buyingTarget!!

        AlertDialog(
            onDismissRequest = { buyingTarget = null },
            title = { Text("Tandai Sudah Dibeli") },
            text = {
                Column {
                    Text("Target: ${target.name}", style = MaterialTheme.typography.bodyMedium)
                    Text("Terkumpul: ${formatter.format(target.currentAmount)}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = actualPriceText,
                        onValueChange = { if (it.all { char -> char.isDigit() }) actualPriceText = it },
                        label = { Text("Harga Aktual (Rp)") },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val actualPrice = actualPriceText.toLongOrNull()
                    if (actualPrice != null && actualPrice > 0) {
                        onMarkAsBought(target, actualPrice)
                        buyingTarget = null
                    }
                }) {
                    Text("Konfirmasi")
                }
            },
            dismissButton = {
                TextButton(onClick = { buyingTarget = null }) { Text("Batal") }
            }
        )
    }

    if (showDialog) {
        var name by remember { mutableStateOf("") }
        var amountText by remember { mutableStateOf("") }
        var priority by remember { mutableStateOf("SEDANG") }
        val amount = amountText.toLongOrNull()
        val canSave = name.isNotBlank() && amount != null && amount > 0

        Dialog(onDismissRequest = { showDialog = false }) {
            Surface(
                modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .heightIn(max = 650.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("TARGET BARU", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                        Text("Apa yang ingin kamu capai?", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "Tentukan nama, dana yang dibutuhkan, dan tingkat prioritas.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama target") },
                        placeholder = { Text("Contoh: Laptop baru") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { input -> if (input.all(Char::isDigit)) amountText = input },
                        label = { Text("Dana yang dibutuhkan (Rp)") },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Prioritas", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("RENDAH" to "Rendah", "SEDANG" to "Sedang", "TINGGI" to "Tinggi").forEach { (value, label) ->
                                FilterChip(
                                    selected = priority == value,
                                    onClick = { priority = value },
                                    label = { Text(label) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showDialog = false },
                            modifier = Modifier.weight(1f)
                        ) { Text("Batal") }
                        Button(
                            onClick = {
                                if (canSave) {
                                    onAddTarget(name.trim(), amount!!, priority)
                                    showDialog = false
                                }
                            },
                            enabled = canSave,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Simpan target", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}