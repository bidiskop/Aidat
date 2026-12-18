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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ridvanosma.aidat.data.local.CollectionEntity
import com.ridvanosma.aidat.data.local.CollectionType
import com.ridvanosma.aidat.data.local.ExtraChargeEntity
import com.ridvanosma.aidat.data.local.ExtraChargeUnitEntity
import com.ridvanosma.aidat.data.local.MonthlyDueEntity
import com.ridvanosma.aidat.data.local.UnitEntity
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun UnitsScreen(
    units: List<UnitEntity>,
    monthlyDues: List<MonthlyDueEntity>,
    collections: List<CollectionEntity>,
    extraCharges: List<ExtraChargeEntity>,
    extraChargeItems: List<ExtraChargeUnitEntity>,
    onUpdateUnit: (
        unit: UnitEntity,
        unitName: String,
        ownerName: String,
        tenantName: String,
        phone: String,
        note: String
    ) -> Unit
) {
    var selectedUnit by remember { mutableStateOf<UnitEntity?>(null) }
    var editingUnit by remember { mutableStateOf<UnitEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Daireler", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    "Daire bilgilerini, borçlarını ve ödeme geçmişini görüntüleyebilirsiniz.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(units, key = { it.id }) { unit ->
            val debtKurus = calculateUnitDebt(
                unitId = unit.id,
                monthlyDues = monthlyDues,
                extraChargeItems = extraChargeItems
            )
            UnitCard(unit = unit, debtKurus = debtKurus, onClick = { selectedUnit = unit })
        }
    }

    selectedUnit?.let { unit ->
        UnitDetailDialog(
            unit = unit,
            monthlyDues = monthlyDues.filter { it.unitId == unit.id },
            collections = collections.filter { it.unitId == unit.id },
            extraCharges = extraCharges,
            extraChargeItems = extraChargeItems.filter { it.unitId == unit.id },
            onDismiss = { selectedUnit = null },
            onEdit = {
                selectedUnit = null
                editingUnit = unit
            }
        )
    }

    editingUnit?.let { unit ->
        EditUnitDialog(
            unit = unit,
            onDismiss = { editingUnit = null },
            onSave = { unitName, ownerName, tenantName, phone, note ->
                onUpdateUnit(unit, unitName, ownerName, tenantName, phone, note)
                editingUnit = null
            }
        )
    }
}

@Composable
private fun UnitCard(unit: UnitEntity, debtKurus: Long, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(Icons.Default.Apartment, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(Modifier.weight(1f)) {
                Text(unit.unitName, fontWeight = FontWeight.SemiBold)
                val person = unit.tenantName.ifBlank { unit.ownerName }
                Text(
                    person.ifBlank { "Kişi bilgisi eklenmedi" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    if (debtKurus > 0) "Güncel borç: ${formatMoney(debtKurus)}" else "Borç görünmüyor",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (debtKurus > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            }
            Icon(Icons.Default.ChevronRight, contentDescription = "Daireyi aç")
        }
    }
}

@Composable
private fun UnitDetailDialog(
    unit: UnitEntity,
    monthlyDues: List<MonthlyDueEntity>,
    collections: List<CollectionEntity>,
    extraCharges: List<ExtraChargeEntity>,
    extraChargeItems: List<ExtraChargeUnitEntity>,
    onDismiss: () -> Unit,
    onEdit: () -> Unit
) {
    val chargeById = extraCharges.associateBy { it.id }
    val unpaidDues = monthlyDues.filter { it.paidKurus < it.amountKurus }
        .sortedWith(compareByDescending<MonthlyDueEntity> { it.year }.thenByDescending { it.month })
    val unpaidExtras = extraChargeItems.filter { it.paidKurus < it.amountKurus }
    val paymentHistory = collections.sortedByDescending { it.paymentDate }
    val totalDuesPaid = collections.filter { it.type == CollectionType.DUES }.sumOf { it.amountKurus }
    val totalExtraPaid = collections.filter { it.type == CollectionType.EXTRA_CHARGE }.sumOf { it.amountKurus }
    val totalOtherPaid = collections.filter { it.type == CollectionType.OTHER }.sumOf { it.amountKurus }
    val totalPaid = totalDuesPaid + totalExtraPaid + totalOtherPaid
    val debtKurus = unpaidDues.sumOf { (it.amountKurus - it.paidKurus).coerceAtLeast(0) } +
            unpaidExtras.sumOf { (it.amountKurus - it.paidKurus).coerceAtLeast(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Apartment, contentDescription = null) },
        title = { Text(unit.unitName) },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        DetailLine(Icons.Default.Person, "Ev sahibi", unit.ownerName.ifBlank { "Eklenmedi" })
                        DetailLine(Icons.Default.Person, "Kiracı", unit.tenantName.ifBlank { "Eklenmedi" })
                        DetailLine(Icons.Default.Phone, "Telefon", unit.phone.ifBlank { "Eklenmedi" })
                        if (unit.note.isNotBlank()) {
                            Text("Not", style = MaterialTheme.typography.labelMedium)
                            Text(unit.note)
                        }
                    }
                }

                item { HorizontalDivider() }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Hesap özeti", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        SummaryLine("Güncel toplam borç", formatMoney(debtKurus), debtKurus > 0)
                        SummaryLine("Toplam ödeme", formatMoney(totalPaid))
                        SummaryLine("Aidat ödemeleri", formatMoney(totalDuesPaid))
                        SummaryLine("Ek ödemeler", formatMoney(totalExtraPaid))
                        if (totalOtherPaid > 0) SummaryLine("Diğer tahsilatlar", formatMoney(totalOtherPaid))
                    }
                }

                item { HorizontalDivider() }

                item {
                    SectionTitle(Icons.Default.EventBusy, "Ödenmeyen aidatlar")
                }
                if (unpaidDues.isEmpty()) {
                    item { EmptyText("Kayıtlı aylarda ödenmemiş aidat bulunmuyor.") }
                } else {
                    items(unpaidDues, key = { "due-${it.id}" }) { due ->
                        DetailCard(
                            title = monthYearText(due.month, due.year),
                            subtitle = "Kalan: ${formatMoney((due.amountKurus - due.paidKurus).coerceAtLeast(0))}"
                        )
                    }
                }

                item { SectionTitle(Icons.Default.WarningAmber, "Ödenmemiş ek ödemeler") }
                if (unpaidExtras.isEmpty()) {
                    item { EmptyText("Ödenmemiş ek ödeme bulunmuyor.") }
                } else {
                    items(unpaidExtras, key = { "extra-${it.id}" }) { item ->
                        val charge = chargeById[item.extraChargeId]
                        DetailCard(
                            title = charge?.title ?: "Ek ödeme",
                            subtitle = "Kalan: ${formatMoney((item.amountKurus - item.paidKurus).coerceAtLeast(0))}"
                        )
                    }
                }

                item { SectionTitle(Icons.Default.History, "Ödeme geçmişi") }
                if (paymentHistory.isEmpty()) {
                    item { EmptyText("Bu daireye ait tahsilat kaydı bulunmuyor.") }
                } else {
                    items(paymentHistory, key = { "payment-${it.id}" }) { payment ->
                        val typeText = when (payment.type) {
                            CollectionType.DUES -> "Aidat"
                            CollectionType.EXTRA_CHARGE -> "Ek ödeme"
                            CollectionType.OTHER -> "Diğer tahsilat"
                        }
                        DetailCard(
                            title = "$typeText • ${formatMoney(payment.amountKurus)}",
                            subtitle = "${formatDate(payment.paymentDate)}${payment.description.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""}"
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = null)
                Text(" Düzenle")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Kapat") } }
    )
}

@Composable
private fun SectionTitle(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SummaryLine(label: String, value: String, isWarning: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            fontWeight = FontWeight.SemiBold,
            color = if (isWarning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun DetailCard(title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun EmptyText(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun DetailLine(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null)
        Column {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(value)
        }
    }
}

@Composable
private fun EditUnitDialog(
    unit: UnitEntity,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var unitName by remember(unit.id) { mutableStateOf(unit.unitName) }
    var ownerName by remember(unit.id) { mutableStateOf(unit.ownerName) }
    var tenantName by remember(unit.id) { mutableStateOf(unit.tenantName) }
    var phone by remember(unit.id) { mutableStateOf(unit.phone) }
    var note by remember(unit.id) { mutableStateOf(unit.note) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Daire bilgilerini düzenle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(unitName, { unitName = it }, label = { Text("Daire adı") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(ownerName, { ownerName = it }, label = { Text("Ev sahibi") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(tenantName, { tenantName = it }, label = { Text("Kiracı") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    phone,
                    { phone = it },
                    label = { Text("Telefon") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(note, { note = it }, label = { Text("Not") }, minLines = 2, maxLines = 4, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { Button(onClick = { onSave(unitName, ownerName, tenantName, phone, note) }) { Text("Kaydet") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } }
    )
}

private fun calculateUnitDebt(
    unitId: Long,
    monthlyDues: List<MonthlyDueEntity>,
    extraChargeItems: List<ExtraChargeUnitEntity>
): Long = monthlyDues.asSequence()
    .filter { it.unitId == unitId }
    .sumOf { (it.amountKurus - it.paidKurus).coerceAtLeast(0) } +
        extraChargeItems.asSequence()
            .filter { it.unitId == unitId }
            .sumOf { (it.amountKurus - it.paidKurus).coerceAtLeast(0) }

private fun formatMoney(kurus: Long): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("tr", "TR"))
    return formatter.format(kurus / 100.0)
}

private fun formatDate(millis: Long): String {
    val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
    return date.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("tr", "TR")))
}

private fun monthYearText(month: Int, year: Int): String {
    val date = java.time.LocalDate.of(year, month, 1)
    return date.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale("tr", "TR")))
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("tr", "TR")) else it.toString() }
}
