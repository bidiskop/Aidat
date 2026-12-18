package com.ridvanosma.aidat.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ridvanosma.aidat.data.local.CollectionEntity
import com.ridvanosma.aidat.data.local.CollectionType
import com.ridvanosma.aidat.data.local.ExpenseEntity
import com.ridvanosma.aidat.data.local.UnitEntity
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.Month
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val expenseCategories = listOf(
    "Su", "Elektrik", "Temizlik", "Bakım ve onarım",
    "Asansör", "Doğalgaz", "Personel", "Diğer"
)

@Composable
fun TransactionsScreen(
    onOpenExtraCharges: () -> Unit,
    collections: List<CollectionEntity>,
    expenses: List<ExpenseEntity>,
    units: List<UnitEntity>,
    onAddCollection: (unitId: Long?, amountKurus: Long, description: String, paymentDate: Long) -> Unit,
    onUpdateCollection: (CollectionEntity, Long?, Long, String, Long) -> Unit,
    onDeleteCollection: (CollectionEntity) -> Unit,
    onAddExpense: (unitId: Long?, amountKurus: Long, category: String, description: String, expenseDate: Long) -> Unit,
    onUpdateExpense: (ExpenseEntity, Long?, Long, String, String, Long) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingCollection by remember { mutableStateOf<CollectionEntity?>(null) }
    var deletingCollection by remember { mutableStateOf<CollectionEntity?>(null) }
    var editingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var deletingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var selectedPeriod by remember { mutableStateOf<YearMonth?>(null) }
    var selectedUnitId by remember { mutableStateOf<Long?>(null) }

    val availablePeriods = remember(collections, expenses, selectedTab) {
        val millis = if (selectedTab == 0) collections.map { it.paymentDate } else expenses.map { it.expenseDate }
        millis.map { millisToYearMonth(it) }.distinct().sortedDescending()
    }
    val filteredCollections = remember(collections, selectedPeriod, selectedUnitId) {
        collections.filter { item ->
            (selectedPeriod == null || millisToYearMonth(item.paymentDate) == selectedPeriod) &&
                    (selectedUnitId == null || item.unitId == selectedUnitId)
        }
    }
    val filteredExpenses = remember(expenses, selectedPeriod, selectedUnitId) {
        expenses.filter { item ->
            (selectedPeriod == null || millisToYearMonth(item.expenseDate) == selectedPeriod) &&
                    (selectedUnitId == null || item.unitId == selectedUnitId)
        }
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(if (selectedTab == 0) "Tahsilat ekle" else "Gider ekle") }
            )
        }
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding)) {
            Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp)) {
                Text("İşlemler", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Kasaya giren tahsilatları ve kasadan çıkan giderleri takip edin.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedButton(onClick = onOpenExtraCharges, modifier = Modifier.padding(top = 10.dp)) {
                    Text("Ek ödemeleri yönet")
                }
            }

            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Tahsilatlar") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Giderler") })
            }

            TransactionFilters(
                periods = availablePeriods,
                selectedPeriod = selectedPeriod,
                onPeriodChange = { selectedPeriod = it },
                units = units,
                selectedUnitId = selectedUnitId,
                onUnitChange = { selectedUnitId = it }
            )

            if (selectedTab == 0) {
                CollectionsList(filteredCollections, units, { editingCollection = it }) {
                    if (it.type == CollectionType.OTHER || it.type == CollectionType.EXTRA_CHARGE) deletingCollection = it
                }
            } else {
                ExpensesList(filteredExpenses, units, { editingExpense = it }, { deletingExpense = it })
            }
        }
    }

    if (showAddDialog) {
        if (selectedTab == 0) {
            CollectionEditorDialog("Tahsilat ekle", null, units, { showAddDialog = false }) { unitId, amount, description, date ->
                onAddCollection(unitId, amount, description, date); showAddDialog = false
            }
        } else {
            ExpenseEditorDialog("Gider ekle", null, units, { showAddDialog = false }) { unitId, amount, category, description, date ->
                onAddExpense(unitId, amount, category, description, date); showAddDialog = false
            }
        }
    }

    editingCollection?.let { collection ->
        CollectionEditorDialog("Tahsilatı düzenle", collection, units, { editingCollection = null }) { unitId, amount, description, date ->
            onUpdateCollection(collection, unitId, amount, description, date); editingCollection = null
        }
    }

    deletingCollection?.let { collection ->
        AlertDialog(
            onDismissRequest = { deletingCollection = null },
            icon = { Icon(Icons.Default.Delete, contentDescription = null) },
            title = { Text("Tahsilat silinsin mi?") },
            text = { Text("Bu tahsilat silinecek ve kasa bakiyesi ${formatMoney(collection.amountKurus)} azalacak.") },
            confirmButton = { Button(onClick = { onDeleteCollection(collection); deletingCollection = null }) { Text("Sil") } },
            dismissButton = { TextButton(onClick = { deletingCollection = null }) { Text("Vazgeç") } }
        )
    }

    editingExpense?.let { expense ->
        ExpenseEditorDialog("Gideri düzenle", expense, units, { editingExpense = null }) { unitId, amount, category, description, date ->
            onUpdateExpense(expense, unitId, amount, category, description, date); editingExpense = null
        }
    }

    deletingExpense?.let { expense ->
        AlertDialog(
            onDismissRequest = { deletingExpense = null },
            icon = { Icon(Icons.Default.Delete, contentDescription = null) },
            title = { Text("Gider silinsin mi?") },
            text = { Text("Gider silinecek ve ${formatMoney(expense.amountKurus)} kasaya geri eklenecek.") },
            confirmButton = { Button(onClick = { onDeleteExpense(expense); deletingExpense = null }) { Text("Sil") } },
            dismissButton = { TextButton(onClick = { deletingExpense = null }) { Text("Vazgeç") } }
        )
    }
}

@Composable
private fun TransactionFilters(
    periods: List<YearMonth>,
    selectedPeriod: YearMonth?,
    onPeriodChange: (YearMonth?) -> Unit,
    units: List<UnitEntity>,
    selectedUnitId: Long?,
    onUnitChange: (Long?) -> Unit
) {
    var periodOpen by remember { mutableStateOf(false) }
    var unitOpen by remember { mutableStateOf(false) }
    val selectedUnit = units.firstOrNull { it.id == selectedUnitId }

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.weight(1f)) {
            OutlinedButton(onClick = { periodOpen = true }, modifier = Modifier.fillMaxWidth()) {
                Text(selectedPeriod?.let { periodLabel(it) } ?: "Tüm aylar")
            }
            DropdownMenu(expanded = periodOpen, onDismissRequest = { periodOpen = false }) {
                DropdownMenuItem(text = { Text("Tüm aylar") }, onClick = { onPeriodChange(null); periodOpen = false })
                periods.forEach { period ->
                    DropdownMenuItem(text = { Text(periodLabel(period)) }, onClick = { onPeriodChange(period); periodOpen = false })
                }
            }
        }
        Box(Modifier.weight(1f)) {
            OutlinedButton(onClick = { unitOpen = true }, modifier = Modifier.fillMaxWidth()) {
                Text(selectedUnit?.unitName ?: "Tüm daireler")
            }
            DropdownMenu(expanded = unitOpen, onDismissRequest = { unitOpen = false }) {
                DropdownMenuItem(text = { Text("Tüm daireler") }, onClick = { onUnitChange(null); unitOpen = false })
                units.forEach { unit ->
                    DropdownMenuItem(text = { Text(unit.unitName) }, onClick = { onUnitChange(unit.id); unitOpen = false })
                }
            }
        }
    }
}

@Composable
private fun CollectionsList(collections: List<CollectionEntity>, units: List<UnitEntity>, onEdit: (CollectionEntity) -> Unit, onDelete: (CollectionEntity) -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp, 8.dp, 20.dp, 100.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (collections.isEmpty()) item { EmptyCard("Bu filtrede tahsilat yok", "Ay veya daire filtresini değiştirebilirsiniz.", true) }
        else items(collections, key = { it.id }) { item -> CollectionCard(item, units.firstOrNull { it.id == item.unitId }?.unitName, onEdit, onDelete) }
    }
}

@Composable
private fun ExpensesList(expenses: List<ExpenseEntity>, units: List<UnitEntity>, onEdit: (ExpenseEntity) -> Unit, onDelete: (ExpenseEntity) -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp, 8.dp, 20.dp, 100.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (expenses.isEmpty()) item { EmptyCard("Bu filtrede gider yok", "Ay veya daire filtresini değiştirebilirsiniz.", false) }
        else items(expenses, key = { it.id }) { item -> ExpenseCard(item, units.firstOrNull { it.id == item.unitId }?.unitName, { onEdit(item) }, { onDelete(item) }) }
    }
}

@Composable
private fun EmptyCard(title: String, description: String, collection: Boolean) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(if (collection) Icons.Default.Payments else Icons.Default.ReceiptLong, null, tint = MaterialTheme.colorScheme.primary)
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun CollectionCard(collection: CollectionEntity, unitName: String?, onEdit: (CollectionEntity) -> Unit, onDelete: (CollectionEntity) -> Unit) {
    val deletable = collection.type == CollectionType.OTHER || collection.type == CollectionType.EXTRA_CHARGE
    val typeLabel = when (collection.type) {
        CollectionType.DUES -> "Aidat"
        CollectionType.EXTRA_CHARGE -> "Ek ödeme"
        CollectionType.OTHER -> "Diğer tahsilat"
    }
    Card(Modifier.fillMaxWidth().clickable { onEdit(collection) }, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Default.Payments, null, tint = MaterialTheme.colorScheme.primary)
            Column(Modifier.weight(1f)) {
                Text(collection.description.ifBlank { typeLabel }, fontWeight = FontWeight.SemiBold)
                Text(listOfNotNull(typeLabel, unitName, formatDate(collection.paymentDate)).joinToString(" • "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("+${formatMoney(collection.amountKurus)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Row {
                    IconButton(onClick = { onEdit(collection) }) { Icon(Icons.Default.Edit, "Düzenle") }
                    if (deletable) IconButton(onClick = { onDelete(collection) }) { Icon(Icons.Default.Delete, "Sil") }
                }
            }
        }
    }
}

@Composable
private fun ExpenseCard(expense: ExpenseEntity, unitName: String?, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onEdit), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Default.ReceiptLong, null, tint = MaterialTheme.colorScheme.error)
            Column(Modifier.weight(1f)) {
                Text(expense.description.ifBlank { expense.category }, fontWeight = FontWeight.SemiBold)
                Text(listOfNotNull(expense.category, unitName, formatDate(expense.expenseDate)).joinToString(" • "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("−${formatMoney(expense.amountKurus)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                Row {
                    IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Düzenle") }
                    IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Sil") }
                }
            }
        }
    }
}

@Composable
private fun CollectionEditorDialog(title: String, initialCollection: CollectionEntity?, units: List<UnitEntity>, onDismiss: () -> Unit, onSave: (Long?, Long, String, Long) -> Unit) {
    var amountText by remember(initialCollection?.id) { mutableStateOf(initialCollection?.let { formatAmountForInput(it.amountKurus) }.orEmpty()) }
    var description by remember(initialCollection?.id) { mutableStateOf(initialCollection?.description.orEmpty()) }
    var selectedUnitId by remember(initialCollection?.id) { mutableStateOf(initialCollection?.unitId) }
    var unitMenuOpen by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var paymentDate by remember(initialCollection?.id) { mutableStateOf(initialCollection?.paymentDate ?: System.currentTimeMillis()) }
    val selectedUnit = units.firstOrNull { it.id == selectedUnitId }
    val detailsEditable = initialCollection == null || initialCollection.type == CollectionType.OTHER
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = amountText, onValueChange = { amountText = it; error = null }, label = { Text("Tutar") }, suffix = { Text("TL") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), isError = error != null, enabled = detailsEditable, supportingText = { error?.let { Text(it) } })
                Box(Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { unitMenuOpen = true }, modifier = Modifier.fillMaxWidth(), enabled = detailsEditable) { Text(selectedUnit?.unitName ?: "Daire seçilmedi") }
                    DropdownMenu(expanded = unitMenuOpen, onDismissRequest = { unitMenuOpen = false }) {
                        DropdownMenuItem(text = { Text("Daire seçilmedi") }, onClick = { selectedUnitId = null; unitMenuOpen = false })
                        units.forEach { unit -> DropdownMenuItem(text = { Text(unit.unitName) }, onClick = { selectedUnitId = unit.id; unitMenuOpen = false }) }
                    }
                }
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Açıklama") }, placeholder = { Text("Ör. Anahtar ücreti") }, minLines = 2, maxLines = 4, modifier = Modifier.fillMaxWidth(), enabled = detailsEditable)
                OutlinedButton(onClick = { showTransactionDatePicker(context, paymentDate) { paymentDate = it } }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.DateRange, contentDescription = null); Text("  Tahsilat tarihi: ${formatDate(paymentDate)}")
                }
                Text(if (detailsEditable) "Tahsilat, seçtiğiniz tarihin ait olduğu ayın hesabına dahil edilir." else "Bu kayıt aidat/ek ödeme kaynağına bağlıdır; burada yalnızca tarih değiştirilebilir.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = { Button(onClick = { val amount = amountText.toKurusOrNull(); if (amount == null || amount <= 0) error = "Geçerli bir tutar girin." else onSave(selectedUnitId, amount, description.trim(), paymentDate) }) { Text("Kaydet") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } }
    )
}

@Composable
private fun ExpenseEditorDialog(title: String, initialExpense: ExpenseEntity?, units: List<UnitEntity>, onDismiss: () -> Unit, onSave: (Long?, Long, String, String, Long) -> Unit) {
    var amountText by remember(initialExpense?.id) { mutableStateOf(initialExpense?.let { formatAmountForInput(it.amountKurus) }.orEmpty()) }
    var category by remember(initialExpense?.id) { mutableStateOf(initialExpense?.category ?: expenseCategories.first()) }
    var description by remember(initialExpense?.id) { mutableStateOf(initialExpense?.description.orEmpty()) }
    var selectedUnitId by remember(initialExpense?.id) { mutableStateOf(initialExpense?.unitId) }
    var categoryMenuOpen by remember { mutableStateOf(false) }
    var unitMenuOpen by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var expenseDate by remember(initialExpense?.id) { mutableStateOf(initialExpense?.expenseDate ?: System.currentTimeMillis()) }
    val selectedUnit = units.firstOrNull { it.id == selectedUnitId }
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = amountText, onValueChange = { amountText = it; error = null }, label = { Text("Tutar") }, suffix = { Text("TL") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), isError = error != null, supportingText = { error?.let { Text(it) } })
                Box(Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { categoryMenuOpen = true }, modifier = Modifier.fillMaxWidth()) { Text("Kategori: $category") }
                    DropdownMenu(expanded = categoryMenuOpen, onDismissRequest = { categoryMenuOpen = false }) {
                        expenseCategories.forEach { item -> DropdownMenuItem(text = { Text(item) }, onClick = { category = item; categoryMenuOpen = false }) }
                    }
                }
                Box(Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { unitMenuOpen = true }, modifier = Modifier.fillMaxWidth()) { Text(selectedUnit?.unitName ?: "Genel gider / daire yok") }
                    DropdownMenu(expanded = unitMenuOpen, onDismissRequest = { unitMenuOpen = false }) {
                        DropdownMenuItem(text = { Text("Genel gider / daire yok") }, onClick = { selectedUnitId = null; unitMenuOpen = false })
                        units.forEach { unit -> DropdownMenuItem(text = { Text(unit.unitName) }, onClick = { selectedUnitId = unit.id; unitMenuOpen = false }) }
                    }
                }
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Açıklama") }, placeholder = { Text("Ör. Ortak su faturası") }, minLines = 2, maxLines = 4, modifier = Modifier.fillMaxWidth())
                OutlinedButton(onClick = { showTransactionDatePicker(context, expenseDate) { expenseDate = it } }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.DateRange, contentDescription = null); Text("  Gider tarihi: ${formatDate(expenseDate)}")
                }
                Text("Daire seçerseniz gideri daha sonra o daireye göre filtreleyebilirsiniz. Genel apartman giderlerinde daire seçmeyin.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = { Button(onClick = { val amount = amountText.toKurusOrNull(); if (amount == null || amount <= 0) error = "Geçerli bir tutar girin." else onSave(selectedUnitId, amount, category, description.trim(), expenseDate) }) { Text("Kaydet") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } }
    )
}

private fun showTransactionDatePicker(context: android.content.Context, initialMillis: Long, onDateSelected: (Long) -> Unit) {
    val calendar = Calendar.getInstance().apply { timeInMillis = initialMillis }
    android.app.DatePickerDialog(
        context,
        { _, year, month, day ->
            val selected = Calendar.getInstance().apply {
                set(Calendar.YEAR, year); set(Calendar.MONTH, month); set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, 12); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }
            onDateSelected(selected.timeInMillis)
        },
        calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)
    ).show()
}

private fun millisToYearMonth(millis: Long): YearMonth = YearMonth.from(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))

private fun periodLabel(period: YearMonth): String {
    val month = Month.of(period.monthValue).getDisplayName(TextStyle.FULL, Locale("tr", "TR")).replaceFirstChar { it.uppercase(Locale("tr", "TR")) }
    return "$month ${period.year}"
}

private fun String.toKurusOrNull(): Long? {
    val normalized = trim().replace(".", "").replace(',', '.')
    return normalized.toDoubleOrNull()?.let { (it * 100.0).toLong() }
}

private fun formatAmountForInput(kurus: Long): String = if (kurus % 100L == 0L) (kurus / 100L).toString() else String.format(Locale("tr", "TR"), "%.2f", kurus / 100.0)
private fun formatDate(millis: Long): String = SimpleDateFormat("dd.MM.yyyy", Locale("tr", "TR")).format(Date(millis))
private fun formatMoney(kurus: Long): String = NumberFormat.getCurrencyInstance(Locale("tr", "TR")).format(kurus / 100.0)
