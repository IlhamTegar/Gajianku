package com.zeichi01.gajianku.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zeichi01.gajianku.data.local.entity.User
import com.zeichi01.gajianku.domain.AllocationResult
import com.zeichi01.gajianku.ui.theme.LocalAppSemanticColors
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    user: User,
    allocation: AllocationResult?,
    remainingLivingCost: Long,
    emergencyBalance: Long,
    targetBalance: Long,
    monthlyIncome: Long,
    monthlyExpenses: Long,
    mandatorySavingsBalance: Long,
    deficitBalance: Long,
    activeTargetCount: Int,
    pendingIncomeCount: Int,
    onChangePresetClick: () -> Unit,
    onOpenIncomeInbox: () -> Unit
) {
    val semanticColors = LocalAppSemanticColors.current
    val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Keuangan") }) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    Text(
                        "Halo, ${user.name}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        "Atur uangmu dengan lebih jelas.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Gaji bulanan", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            TextButton(onClick = onOpenIncomeInbox) {
                                Text(if (pendingIncomeCount > 0) "Inbox · ${pendingIncomeCount}" else "Inbox")
                            }
                        }
                        Text(
                            formatter.format(user.monthlySalary),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text("Nominal gaji yang tersimpan pada profil", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }

            item {
                AllocationCard(
                    allocation = allocation,
                    formatter = formatter,
                    onChangePresetClick = onChangePresetClick,
                    onOpenIncomeInbox = onOpenIncomeInbox
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Total", style = MaterialTheme.typography.titleLarge)
                    Text("Arus uang bulan ini", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SummaryCard("Pemasukan", formatter.format(monthlyIncome), Modifier.weight(1f), MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, semanticColors.income)
                        SummaryCard("Pengeluaran", formatter.format(monthlyExpenses), Modifier.weight(1f), valueColor = semanticColors.expense)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SummaryCard("Dialokasikan", formatter.format(allocation?.salaryAmount ?: 0L), Modifier.weight(1f))
                        SummaryCard("Defisit", formatter.format(deficitBalance), Modifier.weight(1f), semanticColors.expenseContainer, semanticColors.onExpenseContainer, semanticColors.expense)
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Posisi keuangan", style = MaterialTheme.typography.titleLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SummaryCard(
                            "Sisa biaya hidup",
                            if (allocation == null) "Belum ada alokasi" else formatter.format(remainingLivingCost),
                            Modifier.weight(1f)
                        )
                        SummaryCard("Dana darurat", formatter.format(emergencyBalance), Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SummaryCard("Terkumpul untuk target", formatter.format(targetBalance), Modifier.weight(1f))
                        SummaryCard("Tabungan wajib belum tersalur", formatter.format(mandatorySavingsBalance), Modifier.weight(1f))
                    }
                    SummaryCard("Target aktif", activeTargetCount.toString(), Modifier.fillMaxWidth())
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun AllocationCard(
    allocation: AllocationResult?,
    formatter: NumberFormat,
    onChangePresetClick: () -> Unit,
    onOpenIncomeInbox: () -> Unit
) {
    val semanticColors = LocalAppSemanticColors.current
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        if (allocation == null) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Alokasi bulan ini", style = MaterialTheme.typography.titleMedium)
                Text("Terapkan pemasukan sebagai gaji dari Inbox untuk membuat alokasi.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = onOpenIncomeInbox) { Text("Tinjau Inbox") }
            }
        } else {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Alokasi bulan ini", style = MaterialTheme.typography.titleMedium)
                        Text(formatter.format(allocation.salaryAmount), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = onChangePresetClick) { Text("Ganti preset") }
                }
                allocation.items.forEach { item ->
                    val fraction = if (allocation.salaryAmount > 0) {
                        (item.amount.toFloat() / allocation.salaryAmount).coerceIn(0f, 1f)
                    } else 0f
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(item.categoryName, style = MaterialTheme.typography.bodyMedium)
                            Text(formatter.format(item.amount), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }
                        Box(
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50))
                                .background(semanticColors.savingsTrack)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth(fraction).height(7.dp).clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    containerColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.surfaceVariant,
    titleColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurfaceVariant,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Card(modifier = modifier.height(100.dp), colors = CardDefaults.cardColors(containerColor = containerColor)) {
        Column(modifier = Modifier.fillMaxSize().padding(13.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = titleColor, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
