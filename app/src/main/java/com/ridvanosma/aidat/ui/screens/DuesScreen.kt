package com.ridvanosma.aidat.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ridvanosma.aidat.ui.DuesRowUi
import com.ridvanosma.aidat.ui.DuesUiState
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.time.Month
import java.time.format.TextStyle
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun DuesScreen(
    state: DuesUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onCurrentMonth: () -> Unit,
    onSavePayment: (unitId: Long, amountKurus: Long, paymentDate: Long) -> Unit,
    onUndoPayment: (unitId: Long) -> Unit
) {
    var paymentRow by remember { mutableStateOf<DuesRowUi?>(null) }
    var pendingUndo by remember { mutableStateOf<DuesRowUi?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = state.apartment?.name.orEmpty(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            MonthSelector(
                year = state.year,
                month = state.month,
                onPrevious = onPreviousMonth,
                onNext = onNextMonth,
                onCurrent = onCurrentMonth
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatusCard("Tam ödeyen", state.paidCount.toString(), Modifier.weight(1f))
                StatusCard("Eksik/ödemeyen", state.unpaidCount.toString(), Modifier.weight(1f))
                StatusCard("Toplanan", formatMoney(state.collectedKurus), Modifier.weight(1.35f))
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Payments, contentDescription = null)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Standart aylık aidat", style = MaterialTheme.typography.bodySmall)
                        Text(
                            formatMoney(state.monthlyDuesKurus),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Daire sakininin gerçekten ödediği tutarı ayrıca girebilirsiniz.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(state.rows, key = { it.unit.id }) { row ->
            DueRow(
                row = row,
                onCheckedChange = { checked ->
                    if (checked) paymentRow = row else if (row.paidKurus > 0L) pendingUndo = row
                },
                onEditPayment = { paymentRow = row }
            )
        }
    }

    paymentRow?.let { row ->
        DuePaymentDialog(
            row = row,
            year = state.year,
            month = state.month,
            onDismiss = { paymentRow = null },
            onSave = { amount, date ->
                onSavePayment(row.unit.id, amount, date)
                paymentRow = null
            }
        )
    }

    pendingUndo?.let { row ->
        AlertDialog(
            onDismissRequest = { pendingUndo = null },
            title = { Text("Ödemeyi geri al") },
            text = {
                Text(
                    "${row.unit.unitName} için ${monthName(state.month)} ${state.year} aidat tahsilatı " +
                            "(${formatMoney(row.paidKurus)}) tamamen geri alınacak. Devam edilsin mi?"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onUndoPayment(row.unit.id)
                    pendingUndo = null
                }) { Text("Geri al") }
            },
            dismissButton = { TextButton(onClick = { pendingUndo = null }) { Text("Vazgeç") } }
        )
    }
}

@Composable
private fun DuePaymentDialog(
    row: DuesRowUi,
    year: Int,
    month: Int,
    onDismiss: () -> Unit,
    onSave: (Long, Long) -> Unit
) {
    val context = LocalContext.current
    var amountText by remember(row.unit.id, row.paidKurus) {
        mutableStateOf(formatAmountForInput(if (row.paidKurus > 0L) row.paidKurus else row.amountKurus))
    }
    var paymentDate by remember(row.unit.id) { mutableStateOf(System.currentTimeMillis()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${row.unit.unitName} aidat ödemesi") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("${monthName(month)} $year standart aidat: ${formatMoney(row.amountKurus)}")
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it; error = null },
                    label = { Text("Gerçek ödenen tutar") },
                    suffix = { Text("TL") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    isError = error != null,
                    supportingText = { error?.let { Text(it) } }
                )
                OutlinedButton(
                    onClick = { showDuesDatePicker(context, paymentDate) { paymentDate = it } },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.DateRange, contentDescription = null)
                    Text("  Ödeme tarihi: ${formatDate(paymentDate)}")
                }
                Text(
                    "Örneğin standart aidat 350 TL iken 250 TL girerseniz kasa 250 TL artar ve 100 TL eksik görünür. 450 TL girerseniz kasa 450 TL artar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val amount = amountText.toKurusOrNull()
                if (amount == null || amount <= 0L) error = "Geçerli bir tutar girin."
                else onSave(amount, paymentDate)
            }) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } }
    )
}

@Composable
private fun MonthSelector(
    year: Int,
    month: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onCurrent: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onPrevious) { Icon(Icons.Default.ChevronLeft, contentDescription = "Önceki ay") }
                Text(
                    "${monthName(month)} $year",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(onClick = onNext) { Icon(Icons.Default.ChevronRight, contentDescription = "Sonraki ay") }
            }
            FilledTonalButton(onClick = onCurrent) { Text("Bu aya dön") }
        }
    }
}

@Composable
private fun StatusCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun DueRow(
    row: DuesRowUi,
    onCheckedChange: (Boolean) -> Unit,
    onEditPayment: () -> Unit
) {
    val statusText = when {
        row.paidKurus <= 0L -> "Ödenmedi"
        row.paidKurus < row.amountKurus -> "Eksik ödendi: ${formatMoney(row.paidKurus)} / ${formatMoney(row.amountKurus)}"
        row.paidKurus == row.amountKurus -> "Ödendi: ${formatMoney(row.paidKurus)}"
        else -> "Fazla ödendi: ${formatMoney(row.paidKurus)} (standart ${formatMoney(row.amountKurus)})"
    }
    val statusColor = when {
        row.paidKurus <= 0L -> MaterialTheme.colorScheme.error
        row.paidKurus < row.amountKurus -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (row.paidKurus > 0L) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = row.isPaid,
                onCheckedChange = { checked ->
                    if (checked || row.paidKurus > 0L) onCheckedChange(checked)
                }
            )
            Column(Modifier.weight(1f)) {
                Text(row.unit.unitName, fontWeight = FontWeight.SemiBold)
                Text(statusText, style = MaterialTheme.typography.bodySmall, color = statusColor)
                if (row.remainingKurus > 0L && row.paidKurus > 0L) {
                    Text("Kalan: ${formatMoney(row.remainingKurus)}", style = MaterialTheme.typography.labelSmall)
                }
            }
            TextButton(onClick = onEditPayment) { Text(if (row.paidKurus > 0L) "Düzenle" else "Öde") }
        }
    }
}

private fun showDuesDatePicker(context: android.content.Context, initialMillis: Long, onDateSelected: (Long) -> Unit) {
    val calendar = Calendar.getInstance().apply { timeInMillis = initialMillis }
    android.app.DatePickerDialog(
        context,
        { _, year, month, day ->
            val selected = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            onDateSelected(selected.timeInMillis)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).show()
}

private fun String.toKurusOrNull(): Long? {
    val normalized = trim().replace(".", "").replace(',', '.')
    return normalized.toDoubleOrNull()?.let { (it * 100.0).toLong() }
}

private fun formatAmountForInput(kurus: Long): String =
    if (kurus % 100L == 0L) (kurus / 100L).toString() else String.format(Locale("tr", "TR"), "%.2f", kurus / 100.0)

private fun formatDate(millis: Long): String = SimpleDateFormat("dd.MM.yyyy", Locale("tr", "TR")).format(Date(millis))

private fun monthName(month: Int): String =
    Month.of(month).getDisplayName(TextStyle.FULL, Locale("tr", "TR"))
        .replaceFirstChar { it.uppercase(Locale("tr", "TR")) }

private fun formatMoney(kurus: Long): String =
    NumberFormat.getCurrencyInstance(Locale("tr", "TR")).format(kurus / 100.0)
