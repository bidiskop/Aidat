package com.ridvanosma.aidat.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ridvanosma.aidat.data.local.ExtraChargeEntity
import com.ridvanosma.aidat.data.local.ExtraChargeUnitEntity
import com.ridvanosma.aidat.data.local.UnitEntity
import com.ridvanosma.aidat.ui.ExtraChargeUiState
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ExtraChargesScreen(
    state: ExtraChargeUiState,
    units: List<UnitEntity>,
    onCreate: (String, Long, Long?, String, List<Long>) -> Unit,
    onSavePayment: (Long, Long, Long) -> Unit,
    onDelete: (ExtraChargeEntity) -> Unit
) {
    var showCreate by remember { mutableStateOf(false) }
    var selectedCharge by remember { mutableStateOf<ExtraChargeEntity?>(null) }
    var editingPayment by remember { mutableStateOf<ExtraChargeUnitEntity?>(null) }
    var deletingCharge by remember { mutableStateOf<ExtraChargeEntity?>(null) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreate = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Ek ödeme oluştur") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp, 20.dp, 20.dp, 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text("Ek Ödemeler", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "Ek ödemeler eksik, tam veya fazla tahsil edilebilir. Daireye dokunarak gerçek alınan tutarı girin.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (state.charges.isEmpty()) {
                item {
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Text("Henüz ek ödeme oluşturulmadı.", modifier = Modifier.padding(20.dp))
                    }
                }
            } else {
                items(state.charges, key = { it.id }) { charge ->
                    val chargeItems = state.items.filter { it.extraChargeId == charge.id }
                    val paid = chargeItems.count { it.paidKurus >= it.amountKurus }
                    val partial = chargeItems.count { it.paidKurus in 1 until it.amountKurus }
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { selectedCharge = charge },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Default.Payments, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column(Modifier.weight(1f)) {
                                Text(charge.title, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "Daire başına ${money(charge.amountPerUnitKurus)} • $paid/${chargeItems.size} tam ödedi" +
                                            if (partial > 0) " • $partial eksik ödedi" else "",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                charge.dueDate?.let { Text("Son tarih: ${date(it)}", style = MaterialTheme.typography.bodySmall) }
                            }
                            IconButton(onClick = { deletingCharge = charge }) {
                                Icon(Icons.Default.Delete, contentDescription = "Sil")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        CreateExtraChargeDialog(
            units = units,
            onDismiss = { showCreate = false },
            onSave = { title, amount, dueDate, description, unitIds ->
                onCreate(title, amount, dueDate, description, unitIds)
                showCreate = false
            }
        )
    }

    selectedCharge?.let { charge ->
        val chargeItems = state.items.filter { it.extraChargeId == charge.id }
        AlertDialog(
            onDismissRequest = { selectedCharge = null },
            title = { Text(charge.title) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(chargeItems, key = { it.id }) { item ->
                        val unit = units.firstOrNull { it.id == item.unitId }
                        val status = when {
                            item.paidKurus <= 0L -> "Ödenmedi"
                            item.paidKurus < item.amountKurus -> "Eksik ödendi"
                            item.paidKurus == item.amountKurus -> "Ödendi"
                            else -> "Fazla ödendi"
                        }
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { editingPayment = item },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(Modifier.fillMaxWidth().padding(12.dp)) {
                                Text(unit?.unitName ?: "Daire", fontWeight = FontWeight.SemiBold)
                                Text(
                                    "$status • Alınan ${money(item.paidKurus)} / Beklenen ${money(item.amountKurus)}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                if (item.paidKurus < item.amountKurus) {
                                    Text(
                                        "Kalan: ${money((item.amountKurus - item.paidKurus).coerceAtLeast(0L))}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text("Tutarı düzenlemek için dokunun", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { selectedCharge = null }) { Text("Kapat") } }
        )
    }

    editingPayment?.let { item ->
        val unit = units.firstOrNull { it.id == item.unitId }
        ExtraChargePaymentDialog(
            item = item,
            unitName = unit?.unitName ?: "Daire",
            onDismiss = { editingPayment = null },
            onSave = { amount, paymentDate ->
                onSavePayment(item.id, amount, paymentDate)
                editingPayment = null
            }
        )
    }

    deletingCharge?.let { charge ->
        AlertDialog(
            onDismissRequest = { deletingCharge = null },
            title = { Text("Ek ödeme silinsin mi?") },
            text = { Text("${charge.title} ve buna bağlı tahsilat kayıtları silinecek.") },
            confirmButton = {
                Button(onClick = {
                    onDelete(charge)
                    deletingCharge = null
                }) { Text("Sil") }
            },
            dismissButton = { TextButton(onClick = { deletingCharge = null }) { Text("Vazgeç") } }
        )
    }
}

@Composable
private fun ExtraChargePaymentDialog(
    item: ExtraChargeUnitEntity,
    unitName: String,
    onDismiss: () -> Unit,
    onSave: (Long, Long) -> Unit
) {
    var amountText by remember(item.id, item.paidKurus) {
        mutableStateOf(if (item.paidKurus > 0) moneyNumber(item.paidKurus) else moneyNumber(item.amountKurus))
    }
    var dateText by remember(item.id) {
        mutableStateOf(SimpleDateFormat("dd.MM.yyyy", Locale("tr", "TR")).format(Date()))
    }
    val amount = amountText.replace(',', '.').toDoubleOrNull()?.times(100)?.toLong() ?: -1L
    val paymentDate = parseDate(dateText)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("$unitName ek ödeme tahsilatı") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Beklenen: ${money(item.amountKurus)}")
                if (item.paidKurus > 0L) Text("Mevcut alınan: ${money(item.paidKurus)}")
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == ',' || ch == '.' } },
                    label = { Text("Gerçek alınan tutar") },
                    suffix = { Text("TL") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("Tahsilat tarihi (gg.aa.yyyy)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    when {
                        amount < 0 -> "Geçerli bir tutar girin."
                        amount == 0L -> "0 TL kaydedilirse tahsilat kaldırılır."
                        amount < item.amountKurus -> "Eksik ödeme: ${money(amount)} • Kalan ${money(item.amountKurus - amount)}"
                        amount == item.amountKurus -> "Tam ödeme"
                        else -> "Fazla ödeme: ${money(amount - item.amountKurus)} fazla"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                enabled = amount >= 0L && paymentDate != null,
                onClick = { onSave(amount, paymentDate!!) }
            ) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } }
    )
}

@Composable
private fun CreateExtraChargeDialog(
    units: List<UnitEntity>,
    onDismiss: () -> Unit,
    onSave: (String, Long, Long?, String, List<Long>) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var dueDateText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedIds by remember(units) { mutableStateOf(units.map { it.id }.toSet()) }
    val amount = amountText.replace(',', '.').toDoubleOrNull()?.times(100)?.toLong() ?: 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ek ödeme oluştur") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    OutlinedTextField(title, { title = it }, label = { Text("Başlık") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                item {
                    OutlinedTextField(
                        amountText,
                        { amountText = it.filter { ch -> ch.isDigit() || ch == ',' || ch == '.' } },
                        label = { Text("Daire başına tutar") },
                        suffix = { Text("TL") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(dueDateText, { dueDateText = it }, label = { Text("Son ödeme tarihi (gg.aa.yyyy)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                item {
                    OutlinedTextField(description, { description = it }, label = { Text("Açıklama") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = selectedIds.size == units.size && units.isNotEmpty(),
                            onCheckedChange = { selectedIds = if (it) units.map { u -> u.id }.toSet() else emptySet() }
                        )
                        Text("Tüm daireler", fontWeight = FontWeight.SemiBold)
                    }
                }
                items(units, key = { it.id }) { unit ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = unit.id in selectedIds,
                            onCheckedChange = { checked ->
                                selectedIds = if (checked) selectedIds + unit.id else selectedIds - unit.id
                            }
                        )
                        Text(unit.unitName)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank() && amount > 0 && selectedIds.isNotEmpty(),
                onClick = {
                    val dueDate = if (dueDateText.isBlank()) null else parseDate(dueDateText)
                    onSave(title, amount, dueDate, description, selectedIds.toList())
                }
            ) { Text("Oluştur") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } }
    )
}

private fun parseDate(text: String): Long? = runCatching {
    SimpleDateFormat("dd.MM.yyyy", Locale("tr", "TR")).apply { isLenient = false }.parse(text)?.time
}.getOrNull()

private fun moneyNumber(kurus: Long): String = String.format(Locale.US, "%.2f", kurus / 100.0)
private fun money(kurus: Long): String = NumberFormat.getCurrencyInstance(Locale("tr", "TR")).format(kurus / 100.0)
private fun date(millis: Long): String = SimpleDateFormat("dd.MM.yyyy", Locale("tr", "TR")).format(millis)
