package com.ridvanosma.aidat.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ridvanosma.aidat.data.local.CollectionEntity
import com.ridvanosma.aidat.data.local.CollectionType
import com.ridvanosma.aidat.data.local.ExpenseEntity
import com.ridvanosma.aidat.data.local.UnitEntity
import com.ridvanosma.aidat.ui.HomeUiState
import com.ridvanosma.aidat.ui.DuesUiState
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.Month
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Date
import java.util.Locale

private enum class HomeDetailType { COLLECTIONS, EXPENSES, PAID_UNITS, UNPAID_UNITS }

@Composable
fun HomeScreen(
    state: HomeUiState,
    duesState: DuesUiState,
    collections: List<CollectionEntity>,
    expenses: List<ExpenseEntity>,
    units: List<UnitEntity>,
    onOpenDues: () -> Unit,
    onOpenTransactions: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val apartment = state.apartment ?: return
    var detailType by remember { mutableStateOf<HomeDetailType?>(null) }
    val monthName = Month.of(state.month)
        .getDisplayName(TextStyle.FULL, Locale("tr", "TR"))
        .replaceFirstChar { it.uppercase(Locale("tr", "TR")) }

    val monthCollections = remember(collections, state.year, state.month) {
        collections.filter { isMillisInMonth(it.paymentDate, state.year, state.month) }
            .sortedByDescending { it.paymentDate }
    }
    val monthExpenses = remember(expenses, state.year, state.month) {
        expenses.filter { isMillisInMonth(it.expenseDate, state.year, state.month) }
            .sortedByDescending { it.expenseDate }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(apartment.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("$monthName ${state.year}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Default.Settings, contentDescription = "Ayarlar")
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(22.dp)) {
                    Text("Kasa bakiyesi", color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(
                        formatMoney(state.balanceKurus),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        "Tahsilatlar − giderler + başlangıç bakiyesi",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryCard(
                    title = "Bu ay tahsil edilen",
                    value = formatMoney(state.monthCollectionsKurus),
                    modifier = Modifier.weight(1f),
                    onClick = { detailType = HomeDetailType.COLLECTIONS }
                )
                SummaryCard(
                    title = "Bu ayki gider",
                    value = formatMoney(state.monthExpensesKurus),
                    modifier = Modifier.weight(1f),
                    onClick = { detailType = HomeDetailType.EXPENSES }
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryCard("Toplam tahsilat", formatMoney(state.totalCollectionsKurus), Modifier.weight(1f))
                SummaryCard("Toplam gider", formatMoney(state.totalExpensesKurus), Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryCard(
                    "Ödeyen daire",
                    state.paidCount.toString(),
                    Modifier.weight(1f),
                    onClick = { detailType = HomeDetailType.PAID_UNITS }
                )
                SummaryCard(
                    "Ödemeyen daire",
                    state.unpaidCount.toString(),
                    Modifier.weight(1f),
                    onClick = { detailType = HomeDetailType.UNPAID_UNITS }
                )
            }
        }
        item { Text("Hızlı işlemler", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilledTonalButton(onClick = onOpenDues, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Payments, null)
                    Text(" Aidat")
                }
                FilledTonalButton(onClick = onOpenTransactions, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.ReceiptLong, null)
                    Text(" Gider")
                }
            }
        }
        item {
            FilledTonalButton(onClick = onOpenTransactions, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Add, null)
                Text(" Ek ödeme oluştur")
            }
        }
        item {
            Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.WarningAmber, null, tint = MaterialTheme.colorScheme.tertiary)
                    Column {
                        Text("Aylık aidat takibi aktif", fontWeight = FontWeight.SemiBold)
                        Text(
                            "${state.paidCount} daire tam ödedi, ${state.unpaidCount} daire eksik veya henüz ödemedi.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    detailType?.let { type ->
        val title = when (type) {
            HomeDetailType.COLLECTIONS -> "$monthName tahsilatları"
            HomeDetailType.EXPENSES -> "$monthName giderleri"
            HomeDetailType.PAID_UNITS -> "$monthName ödeyen daireler"
            HomeDetailType.UNPAID_UNITS -> "$monthName ödemeyen daireler"
        }
        AlertDialog(
            onDismissRequest = { detailType = null },
            title = { Text(title) },
            text = {
                when (type) {
                    HomeDetailType.COLLECTIONS -> {
                        if (monthCollections.isEmpty()) {
                            Text("Bu ay tahsilat bulunmuyor.")
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 460.dp)) {
                                items(monthCollections, key = { it.id }) { item ->
                                    val unitName = units.firstOrNull { it.id == item.unitId }?.unitName ?: "Genel"
                                    val typeLabel = when (item.type) {
                                        CollectionType.DUES -> "Aidat"
                                        CollectionType.EXTRA_CHARGE -> "Ek ödeme"
                                        CollectionType.OTHER -> "Diğer tahsilat"
                                    }
                                    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                                        Text("$unitName — ${formatMoney(item.amountKurus)}", fontWeight = FontWeight.SemiBold)
                                        Text(
                                            "$typeLabel • ${item.description.ifBlank { typeLabel }} • ${formatDate(item.paymentDate)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    HorizontalDivider()
                                }
                            }
                        }
                    }
                    HomeDetailType.EXPENSES -> {
                        if (monthExpenses.isEmpty()) {
                            Text("Bu ay gider bulunmuyor.")
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 460.dp)) {
                                items(monthExpenses, key = { it.id }) { item ->
                                    val unitName = units.firstOrNull { it.id == item.unitId }?.unitName
                                    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                                        Text(
                                            "${unitName?.let { "$it — " }.orEmpty()}${formatMoney(item.amountKurus)}",
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            "${item.category} • ${item.description.ifBlank { item.category }} • ${formatDate(item.expenseDate)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    HorizontalDivider()
                                }
                            }
                        }
                    }
                    HomeDetailType.PAID_UNITS, HomeDetailType.UNPAID_UNITS -> {
                        val showPaid = type == HomeDetailType.PAID_UNITS
                        val rows = duesState.rows.filter { if (showPaid) it.isPaid else !it.isPaid }
                        if (rows.isEmpty()) {
                            Text(if (showPaid) "Bu ay tam ödeme yapan daire bulunmuyor." else "Bu ay eksik veya ödenmemiş daire bulunmuyor.")
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 460.dp)) {
                                items(rows, key = { it.unit.id }) { row ->
                                    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                                        Text(row.unit.unitName, fontWeight = FontWeight.SemiBold)
                                        if (row.isPaid) {
                                            Text(
                                                "Ödenen: ${formatMoney(row.paidKurus)} • Aidat: ${formatMoney(row.amountKurus)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        } else if (row.paidKurus > 0L) {
                                            Text(
                                                "Eksik ödeme: ${formatMoney(row.paidKurus)} • Kalan: ${formatMoney(row.remainingKurus)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        } else {
                                            Text(
                                                "Ödenmedi • Borç: ${formatMoney(row.amountKurus)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    HorizontalDivider()
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { detailType = null }) { Text("Kapat") } }
        )
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val clickableModifier = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
    Card(modifier = clickableModifier, shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (onClick != null) {
                Text("Ayrıntı için dokunun", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

private fun isMillisInMonth(millis: Long, year: Int, month: Int): Boolean {
    val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
    return date.year == year && date.monthValue == month
}

private fun formatDate(millis: Long): String =
    SimpleDateFormat("dd.MM.yyyy", Locale("tr", "TR")).format(Date(millis))

private fun formatMoney(kurus: Long): String =
    NumberFormat.getCurrencyInstance(Locale("tr", "TR")).format(kurus / 100.0)
