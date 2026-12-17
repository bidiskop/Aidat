package com.ridvanosma.aidat.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import com.ridvanosma.aidat.data.local.CollectionEntity
import com.ridvanosma.aidat.data.local.CollectionType
import com.ridvanosma.aidat.data.local.ExpenseEntity
import com.ridvanosma.aidat.data.local.UnitEntity
import com.ridvanosma.aidat.ui.DuesUiState
import com.ridvanosma.aidat.ui.HomeUiState
import java.io.OutputStream
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private enum class ExportKind { EXCEL, JPEG }
private enum class ReportMode { MONTHLY, YEARLY }

private data class YearMonthSummary(
    val month: Int,
    val collectionsKurus: Long,
    val expensesKurus: Long
) {
    val netKurus: Long get() = collectionsKurus - expensesKurus
}

private data class ExpenseCategorySummary(
    val category: String,
    val totalKurus: Long,
    val count: Int
)

@Composable
fun ReportsScreen(
    homeState: HomeUiState,
    duesState: DuesUiState,
    units: List<UnitEntity>,
    collections: List<CollectionEntity>,
    expenses: List<ExpenseEntity>,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onCurrentMonth: () -> Unit
) {
    val context = LocalContext.current
    var pendingExport by remember { mutableStateOf<ExportKind?>(null) }
    var reportMode by remember { mutableStateOf(ReportMode.MONTHLY) }
    var selectedYear by remember(duesState.year) { mutableIntStateOf(duesState.year) }

    val apartment = homeState.apartment
    val yearMonth = YearMonth.of(duesState.year, duesState.month)
    val unitById = remember(units) { units.associateBy { it.id } }

    val monthCollections = remember(collections, yearMonth) {
        collections.filter { millisToYearMonth(it.paymentDate) == yearMonth }
    }
    val monthExpenses = remember(expenses, yearMonth) {
        expenses.filter { millisToYearMonth(it.expenseDate) == yearMonth }
    }
    val unpaidRows = duesState.rows.filterNot { it.isPaid }

    val yearStartMillis = remember(selectedYear) { yearStartMillis(selectedYear) }
    val nextYearStartMillis = remember(selectedYear) { yearStartMillis(selectedYear + 1) }
    val yearCollections = remember(collections, selectedYear) {
        collections.filter { it.paymentDate >= yearStartMillis && it.paymentDate < nextYearStartMillis }
    }
    val yearExpenses = remember(expenses, selectedYear) {
        expenses.filter { it.expenseDate >= yearStartMillis && it.expenseDate < nextYearStartMillis }
    }

    val annualCollectionTotal = remember(yearCollections) { yearCollections.sumOf { it.amountKurus } }
    val annualExpenseTotal = remember(yearExpenses) { yearExpenses.sumOf { it.amountKurus } }
    val annualNet = annualCollectionTotal - annualExpenseTotal
    val annualDuesTotal = remember(yearCollections) {
        yearCollections.filter { it.type == CollectionType.DUES }.sumOf { it.amountKurus }
    }
    val annualExtraTotal = remember(yearCollections) {
        yearCollections.filter { it.type == CollectionType.EXTRA_CHARGE }.sumOf { it.amountKurus }
    }
    val annualOtherTotal = remember(yearCollections) {
        yearCollections.filter { it.type == CollectionType.OTHER }.sumOf { it.amountKurus }
    }

    val monthlySummaries = remember(yearCollections, yearExpenses, selectedYear) {
        (1..12).map { month ->
            YearMonthSummary(
                month = month,
                collectionsKurus = yearCollections
                    .filter { millisToYearMonth(it.paymentDate) == YearMonth.of(selectedYear, month) }
                    .sumOf { it.amountKurus },
                expensesKurus = yearExpenses
                    .filter { millisToYearMonth(it.expenseDate) == YearMonth.of(selectedYear, month) }
                    .sumOf { it.amountKurus }
            )
        }
    }

    val expenseCategories = remember(yearExpenses) {
        yearExpenses
            .groupBy { it.category.ifBlank { "Diğer" } }
            .map { (category, rows) ->
                ExpenseCategorySummary(
                    category = category,
                    totalKurus = rows.sumOf { it.amountKurus },
                    count = rows.size
                )
            }
            .sortedByDescending { it.totalKurus }
    }

    val createExcel = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.ms-excel")
    ) { uri ->
        if (uri != null && pendingExport == ExportKind.EXCEL && apartment != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { output ->
                    val xml = if (reportMode == ReportMode.MONTHLY) {
                        buildMonthlyExcelXml(
                            apartmentName = apartment.name,
                            homeState = homeState,
                            duesState = duesState,
                            units = units,
                            collections = monthCollections,
                            expenses = monthExpenses
                        )
                    } else {
                        buildYearlyExcelXml(
                            apartmentName = apartment.name,
                            year = selectedYear,
                            units = units,
                            collections = yearCollections,
                            expenses = yearExpenses,
                            monthlySummaries = monthlySummaries,
                            expenseCategories = expenseCategories
                        )
                    }
                    output.write(xml.toByteArray(Charsets.UTF_8))
                } ?: error("Dosya açılamadı")
            }.onSuccess {
                Toast.makeText(context, "Excel raporu kaydedildi", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, "Excel oluşturulamadı: ${it.message}", Toast.LENGTH_LONG).show()
            }
        }
        pendingExport = null
    }

    val createJpeg = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("image/jpeg")
    ) { uri ->
        if (uri != null && pendingExport == ExportKind.JPEG && apartment != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { output ->
                    if (reportMode == ReportMode.MONTHLY) {
                        createMonthlySummaryJpeg(
                            output = output,
                            apartmentName = apartment.name,
                            yearMonth = yearMonth,
                            homeState = homeState,
                            duesState = duesState,
                            unpaidUnits = unpaidRows.map { it.unit }
                        )
                    } else {
                        createYearlySummaryJpeg(
                            output = output,
                            apartmentName = apartment.name,
                            year = selectedYear,
                            annualCollectionsKurus = annualCollectionTotal,
                            annualExpensesKurus = annualExpenseTotal,
                            annualNetKurus = annualNet,
                            monthlySummaries = monthlySummaries,
                            expenseCategories = expenseCategories
                        )
                    }
                } ?: error("Dosya açılamadı")
            }.onSuccess {
                Toast.makeText(context, "JPEG raporu kaydedildi", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, "JPEG oluşturulamadı: ${it.message}", Toast.LENGTH_LONG).show()
            }
        }
        pendingExport = null
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(4.dp))
            Text("Raporlar", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                apartment?.name.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            TabRow(selectedTabIndex = if (reportMode == ReportMode.MONTHLY) 0 else 1) {
                Tab(
                    selected = reportMode == ReportMode.MONTHLY,
                    onClick = { reportMode = ReportMode.MONTHLY },
                    text = { Text("Aylık") }
                )
                Tab(
                    selected = reportMode == ReportMode.YEARLY,
                    onClick = {
                        reportMode = ReportMode.YEARLY
                        selectedYear = duesState.year
                    },
                    text = { Text("Yıllık") }
                )
            }
        }

        if (reportMode == ReportMode.MONTHLY) {
            item {
                MonthSelector(
                    yearMonth = yearMonth,
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth,
                    onCurrentMonth = onCurrentMonth
                )
            }

            item { MonthlySummaryCard(homeState = homeState, duesState = duesState) }
        } else {
            item {
                YearSelector(
                    year = selectedYear,
                    onPreviousYear = { selectedYear-- },
                    onNextYear = { selectedYear++ },
                    onCurrentYear = { selectedYear = LocalDate.now().year }
                )
            }

            item {
                YearlySummaryCard(
                    year = selectedYear,
                    totalCollectionsKurus = annualCollectionTotal,
                    totalExpensesKurus = annualExpenseTotal,
                    netKurus = annualNet,
                    duesCollectionsKurus = annualDuesTotal,
                    extraCollectionsKurus = annualExtraTotal,
                    otherCollectionsKurus = annualOtherTotal
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    modifier = Modifier.weight(1f),
                    enabled = apartment != null,
                    onClick = {
                        pendingExport = ExportKind.EXCEL
                        val name = if (reportMode == ReportMode.MONTHLY) {
                            "Aidat_Raporu_${yearMonth.year}_${yearMonth.monthValue}.xls"
                        } else {
                            "Aidat_Yillik_Rapor_$selectedYear.xls"
                        }
                        createExcel.launch(name)
                    }
                ) {
                    Icon(Icons.Default.TableChart, contentDescription = null)
                    Text(" Excel")
                }
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    enabled = apartment != null,
                    onClick = {
                        pendingExport = ExportKind.JPEG
                        val name = if (reportMode == ReportMode.MONTHLY) {
                            "Aidat_Ozet_${yearMonth.year}_${yearMonth.monthValue}.jpg"
                        } else {
                            "Aidat_Yillik_Ozet_$selectedYear.jpg"
                        }
                        createJpeg.launch(name)
                    }
                ) {
                    Icon(Icons.Default.Image, contentDescription = null)
                    Text(" JPEG")
                }
            }
        }

        if (reportMode == ReportMode.MONTHLY) {
            item { SectionTitle("Aidat durumu") }
            if (duesState.rows.isEmpty()) {
                item { EmptyCard("Bu ay için daire kaydı bulunamadı.") }
            } else {
                items(duesState.rows, key = { it.unit.id }) { row ->
                    ReportLine(
                        title = row.unit.unitName,
                        subtitle = if (row.isPaid) "Ödendi" else "Ödenmedi",
                        amountKurus = row.paidKurus,
                        positive = row.paidKurus > 0
                    )
                }
            }

            item { SectionTitle("Bu ayki tahsilatlar") }
            if (monthCollections.isEmpty()) {
                item { EmptyCard("Bu ay tahsilat bulunmuyor.") }
            } else {
                items(monthCollections.sortedByDescending { it.paymentDate }, key = { "c${it.id}" }) { collection ->
                    val unitName = collection.unitId?.let { unitById[it]?.unitName }
                    ReportLine(
                        title = collection.description.ifBlank { collectionTypeName(collection.type) },
                        subtitle = listOfNotNull(unitName, formatDate(collection.paymentDate)).joinToString(" • "),
                        amountKurus = collection.amountKurus,
                        positive = true
                    )
                }
            }

            item { SectionTitle("Bu ayki giderler") }
            if (monthExpenses.isEmpty()) {
                item { EmptyCard("Bu ay gider bulunmuyor.") }
            } else {
                items(monthExpenses.sortedByDescending { it.expenseDate }, key = { "e${it.id}" }) { expense ->
                    ReportLine(
                        title = expense.category,
                        subtitle = listOf(expense.description, formatDate(expense.expenseDate))
                            .filter { it.isNotBlank() }
                            .joinToString(" • "),
                        amountKurus = expense.amountKurus,
                        positive = false
                    )
                }
            }
        } else {
            item { SectionTitle("Ocak–Aralık aylık özet") }
            items(monthlySummaries, key = { "m${it.month}" }) { summary ->
                AnnualMonthCard(year = selectedYear, summary = summary)
            }

            item { SectionTitle("Gider kategorileri") }
            if (expenseCategories.isEmpty()) {
                item { EmptyCard("$selectedYear yılında gider bulunmuyor.") }
            } else {
                items(expenseCategories, key = { "cat_${it.category}" }) { category ->
                    ReportLine(
                        title = category.category,
                        subtitle = "${category.count} gider kaydı",
                        amountKurus = category.totalKurus,
                        positive = false
                    )
                }
            }

            item { SectionTitle("$selectedYear yılı tahsilatları") }
            if (yearCollections.isEmpty()) {
                item { EmptyCard("$selectedYear yılında tahsilat bulunmuyor.") }
            } else {
                items(yearCollections.sortedByDescending { it.paymentDate }, key = { "yc${it.id}" }) { collection ->
                    val unitName = collection.unitId?.let { unitById[it]?.unitName }
                    ReportLine(
                        title = collection.description.ifBlank { collectionTypeName(collection.type) },
                        subtitle = listOfNotNull(
                            unitName,
                            collectionTypeName(collection.type),
                            formatDate(collection.paymentDate)
                        ).joinToString(" • "),
                        amountKurus = collection.amountKurus,
                        positive = true
                    )
                }
            }

            item { SectionTitle("$selectedYear yılı giderleri") }
            if (yearExpenses.isEmpty()) {
                item { EmptyCard("$selectedYear yılında gider bulunmuyor.") }
            } else {
                items(yearExpenses.sortedByDescending { it.expenseDate }, key = { "ye${it.id}" }) { expense ->
                    ReportLine(
                        title = expense.category,
                        subtitle = listOf(expense.description, formatDate(expense.expenseDate))
                            .filter { it.isNotBlank() }
                            .joinToString(" • "),
                        amountKurus = expense.amountKurus,
                        positive = false
                    )
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun MonthSelector(
    yearMonth: YearMonth,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onCurrentMonth: () -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onPreviousMonth) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Önceki ay")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(monthTitle(yearMonth), fontWeight = FontWeight.Bold)
                Text(
                    "Bugüne dön",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .clickable(onClick = onCurrentMonth)
                )
            }
            IconButton(onClick = onNextMonth) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Sonraki ay")
            }
        }
    }
}

@Composable
private fun YearSelector(
    year: Int,
    onPreviousYear: () -> Unit,
    onNextYear: () -> Unit,
    onCurrentYear: () -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onPreviousYear) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Önceki yıl")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$year Yıllık Rapor", fontWeight = FontWeight.Bold)
                Text(
                    "1 Ocak $year – 31 Aralık $year",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Bu yıla dön",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .clickable(onClick = onCurrentYear)
                )
            }
            IconButton(onClick = onNextYear) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Sonraki yıl")
            }
        }
    }
}

@Composable
private fun MonthlySummaryCard(homeState: HomeUiState, duesState: DuesUiState) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text("Aylık özet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            SummaryRow("Kasa bakiyesi", formatMoney(homeState.balanceKurus), true)
            HorizontalDivider()
            SummaryRow("Bu ay tahsil edilen", formatMoney(homeState.monthCollectionsKurus))
            SummaryRow("Bu ayki gider", formatMoney(homeState.monthExpensesKurus))
            SummaryRow("Ödeyen daire", duesState.paidCount.toString())
            SummaryRow("Ödemeyen daire", duesState.unpaidCount.toString())
        }
    }
}

@Composable
private fun YearlySummaryCard(
    year: Int,
    totalCollectionsKurus: Long,
    totalExpensesKurus: Long,
    netKurus: Long,
    duesCollectionsKurus: Long,
    extraCollectionsKurus: Long,
    otherCollectionsKurus: Long
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text("$year yıllık özet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            SummaryRow("Yıl içi tahsilat", formatMoney(totalCollectionsKurus), true)
            SummaryRow("Yıl içi gider", formatMoney(totalExpensesKurus), true)
            HorizontalDivider()
            SummaryRow("Yıllık net", signedMoney(netKurus), true)
            HorizontalDivider()
            SummaryRow("Aidat tahsilatı", formatMoney(duesCollectionsKurus))
            SummaryRow("Ek ödeme tahsilatı", formatMoney(extraCollectionsKurus))
            SummaryRow("Diğer tahsilatlar", formatMoney(otherCollectionsKurus))
        }
    }
}

@Composable
private fun AnnualMonthCard(year: Int, summary: YearMonthSummary) {
    val monthName = monthName(summary.month)
    Card {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("$monthName $year", fontWeight = FontWeight.Bold)
            SummaryRow("Tahsilat", formatMoney(summary.collectionsKurus))
            SummaryRow("Gider", formatMoney(summary.expensesKurus))
            SummaryRow("Net", signedMoney(summary.netKurus), true)
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, strong: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontWeight = if (strong) FontWeight.Bold else FontWeight.Normal)
        Text(value, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun EmptyCard(message: String) {
    Card {
        Text(
            message,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ReportLine(
    title: String,
    subtitle: String,
    amountKurus: Long,
    positive: Boolean
) {
    Card {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                if (subtitle.isNotBlank()) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                (if (positive) "+" else "−") + formatMoney(amountKurus),
                fontWeight = FontWeight.Bold,
                color = if (positive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
        }
    }
}

private fun buildMonthlyExcelXml(
    apartmentName: String,
    homeState: HomeUiState,
    duesState: DuesUiState,
    units: List<UnitEntity>,
    collections: List<CollectionEntity>,
    expenses: List<ExpenseEntity>
): String {
    val unitById = units.associateBy { it.id }
    val yearMonth = YearMonth.of(duesState.year, duesState.month)
    return buildString {
        appendWorkbookStart()

        worksheet("Özet", listOf(
            listOf("Alan", "Değer"),
            listOf("Apartman", apartmentName),
            listOf("Dönem", monthTitle(yearMonth)),
            listOf("Toplam tahsilat", excelMoney(homeState.totalCollectionsKurus)),
            listOf("Bu ay tahsil edilen", excelMoney(homeState.monthCollectionsKurus)),
            listOf("Toplam gider", excelMoney(homeState.totalExpensesKurus)),
            listOf("Bu ayki gider", excelMoney(homeState.monthExpensesKurus)),
            listOf("Kasa bakiyesi", excelMoney(homeState.balanceKurus)),
            listOf("Ödeyen daire", duesState.paidCount.toString()),
            listOf("Ödemeyen daire", duesState.unpaidCount.toString())
        ))

        worksheet("Aidat Durumu", buildList {
            add(listOf("Daire", "Durum", "Beklenen", "Ödenen", "Kalan"))
            duesState.rows.forEach { row ->
                add(listOf(
                    row.unit.unitName,
                    if (row.isPaid) "Ödendi" else if (row.paidKurus > 0) "Eksik ödendi" else "Ödenmedi",
                    excelMoney(row.amountKurus),
                    excelMoney(row.paidKurus),
                    excelMoney((row.amountKurus - row.paidKurus).coerceAtLeast(0))
                ))
            }
        })

        worksheet("Tahsilatlar", buildList {
            add(listOf("Tarih", "Daire", "Tür", "Açıklama", "Tutar"))
            collections.forEach { collection ->
                add(listOf(
                    formatDate(collection.paymentDate),
                    collection.unitId?.let { unitById[it]?.unitName }.orEmpty(),
                    collectionTypeName(collection.type),
                    collection.description,
                    excelMoney(collection.amountKurus)
                ))
            }
        })

        worksheet("Giderler", buildList {
            add(listOf("Tarih", "Kategori", "Açıklama", "Tutar"))
            expenses.forEach { expense ->
                add(listOf(formatDate(expense.expenseDate), expense.category, expense.description, excelMoney(expense.amountKurus)))
            }
        })
        append("</Workbook>")
    }
}

private fun buildYearlyExcelXml(
    apartmentName: String,
    year: Int,
    units: List<UnitEntity>,
    collections: List<CollectionEntity>,
    expenses: List<ExpenseEntity>,
    monthlySummaries: List<YearMonthSummary>,
    expenseCategories: List<ExpenseCategorySummary>
): String {
    val unitById = units.associateBy { it.id }
    val totalCollections = collections.sumOf { it.amountKurus }
    val totalExpenses = expenses.sumOf { it.amountKurus }
    val duesTotal = collections.filter { it.type == CollectionType.DUES }.sumOf { it.amountKurus }
    val extraTotal = collections.filter { it.type == CollectionType.EXTRA_CHARGE }.sumOf { it.amountKurus }
    val otherTotal = collections.filter { it.type == CollectionType.OTHER }.sumOf { it.amountKurus }

    return buildString {
        appendWorkbookStart()

        worksheet("Yıllık Özet", listOf(
            listOf("Alan", "Değer"),
            listOf("Apartman", apartmentName),
            listOf("Dönem", "1 Ocak $year - 31 Aralık $year"),
            listOf("Yıllık tahsilat", excelMoney(totalCollections)),
            listOf("Yıllık gider", excelMoney(totalExpenses)),
            listOf("Yıllık net", excelMoney(totalCollections - totalExpenses)),
            listOf("Aidat tahsilatı", excelMoney(duesTotal)),
            listOf("Ek ödeme tahsilatı", excelMoney(extraTotal)),
            listOf("Diğer tahsilatlar", excelMoney(otherTotal))
        ))

        worksheet("Aylık Özet", buildList {
            add(listOf("Ay", "Tahsilat", "Gider", "Net"))
            monthlySummaries.forEach { summary ->
                add(listOf(
                    monthName(summary.month),
                    excelMoney(summary.collectionsKurus),
                    excelMoney(summary.expensesKurus),
                    excelMoney(summary.netKurus)
                ))
            }
        })

        worksheet("Gider Kategorileri", buildList {
            add(listOf("Kategori", "İşlem Sayısı", "Toplam"))
            expenseCategories.forEach { category ->
                add(listOf(category.category, category.count.toString(), excelMoney(category.totalKurus)))
            }
        })

        worksheet("Tahsilatlar", buildList {
            add(listOf("Tarih", "Daire", "Tür", "Açıklama", "Tutar"))
            collections.sortedBy { it.paymentDate }.forEach { collection ->
                add(listOf(
                    formatDate(collection.paymentDate),
                    collection.unitId?.let { unitById[it]?.unitName }.orEmpty(),
                    collectionTypeName(collection.type),
                    collection.description,
                    excelMoney(collection.amountKurus)
                ))
            }
        })

        worksheet("Giderler", buildList {
            add(listOf("Tarih", "Kategori", "Açıklama", "Tutar"))
            expenses.sortedBy { it.expenseDate }.forEach { expense ->
                add(listOf(
                    formatDate(expense.expenseDate),
                    expense.category,
                    expense.description,
                    excelMoney(expense.amountKurus)
                ))
            }
        })

        append("</Workbook>")
    }
}

private fun StringBuilder.appendWorkbookStart() {
    append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
    append("<?mso-application progid=\"Excel.Sheet\"?>")
    append("<Workbook xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\" ")
    append("xmlns:ss=\"urn:schemas-microsoft-com:office:spreadsheet\">")
    append("<Styles><Style ss:ID=\"Header\"><Font ss:Bold=\"1\"/><Interior ss:Color=\"#D9EAD3\" ss:Pattern=\"Solid\"/></Style></Styles>")
}

private fun StringBuilder.worksheet(name: String, rows: List<List<String>>) {
    append("<Worksheet ss:Name=\"").append(xmlEscape(name.take(31))).append("\"><Table>")
    rows.forEachIndexed { index, row ->
        append("<Row>")
        row.forEach { value ->
            append("<Cell")
            if (index == 0) append(" ss:StyleID=\"Header\"")
            append("><Data ss:Type=\"String\">")
            append(xmlEscape(value))
            append("</Data></Cell>")
        }
        append("</Row>")
    }
    append("</Table></Worksheet>")
}

private fun createMonthlySummaryJpeg(
    output: OutputStream,
    apartmentName: String,
    yearMonth: YearMonth,
    homeState: HomeUiState,
    duesState: DuesUiState,
    unpaidUnits: List<UnitEntity>
) {
    val width = 1200
    val baseHeight = 1160
    val extraHeight = unpaidUnits.size.coerceAtMost(12) * 58
    val bitmap = Bitmap.createBitmap(width, baseHeight + extraHeight, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(android.graphics.Color.WHITE)

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(22, 101, 52)
        textSize = 58f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(31, 41, 55)
        textSize = 38f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(55, 65, 81)
        textSize = 34f
    }
    val strongPaint = Paint(bodyPaint).apply { typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
    val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(229, 231, 235)
        strokeWidth = 3f
    }

    var y = 100f
    canvas.drawText(apartmentName, 70f, y, titlePaint)
    y += 65f
    canvas.drawText("${monthTitle(yearMonth)} Aidat ve Kasa Özeti", 70f, y, headingPaint)
    y += 70f
    canvas.drawLine(70f, y, width - 70f, y, linePaint)
    y += 75f

    fun row(label: String, value: String) {
        canvas.drawText(label, 70f, y, bodyPaint)
        val valueWidth = strongPaint.measureText(value)
        canvas.drawText(value, width - 70f - valueWidth, y, strongPaint)
        y += 66f
    }

    row("Kasa bakiyesi", formatMoney(homeState.balanceKurus))
    row("Toplam tahsilat", formatMoney(homeState.totalCollectionsKurus))
    row("Bu ay tahsil edilen", formatMoney(homeState.monthCollectionsKurus))
    row("Toplam gider", formatMoney(homeState.totalExpensesKurus))
    row("Bu ayki gider", formatMoney(homeState.monthExpensesKurus))
    row("Ödeyen daire", duesState.paidCount.toString())
    row("Ödemeyen daire", duesState.unpaidCount.toString())

    y += 20f
    canvas.drawLine(70f, y, width - 70f, y, linePaint)
    y += 70f
    canvas.drawText("Borçlu daireler", 70f, y, headingPaint)
    y += 62f

    if (unpaidUnits.isEmpty()) {
        canvas.drawText("Bu ay borçlu daire bulunmuyor.", 70f, y, bodyPaint)
    } else {
        unpaidUnits.take(12).forEach { unit ->
            canvas.drawText("• ${unit.unitName} — ${formatMoney(duesState.monthlyDuesKurus)}", 85f, y, bodyPaint)
            y += 58f
        }
        if (unpaidUnits.size > 12) {
            canvas.drawText("… ve ${unpaidUnits.size - 12} daire daha", 85f, y, bodyPaint)
        }
    }

    bitmap.compress(Bitmap.CompressFormat.JPEG, 92, output)
    bitmap.recycle()
}

private fun createYearlySummaryJpeg(
    output: OutputStream,
    apartmentName: String,
    year: Int,
    annualCollectionsKurus: Long,
    annualExpensesKurus: Long,
    annualNetKurus: Long,
    monthlySummaries: List<YearMonthSummary>,
    expenseCategories: List<ExpenseCategorySummary>
) {
    val width = 1400
    val height = 2050 + expenseCategories.take(8).size * 55
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(android.graphics.Color.WHITE)

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(22, 101, 52)
        textSize = 60f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(31, 41, 55)
        textSize = 38f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(55, 65, 81)
        textSize = 31f
    }
    val strongPaint = Paint(bodyPaint).apply { typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
    val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(229, 231, 235)
        strokeWidth = 3f
    }

    var y = 95f
    canvas.drawText(apartmentName, 70f, y, titlePaint)
    y += 66f
    canvas.drawText("$year Yıllık Rapor", 70f, y, headingPaint)
    y += 48f
    canvas.drawText("1 Ocak $year – 31 Aralık $year", 70f, y, bodyPaint)
    y += 60f
    canvas.drawLine(70f, y, width - 70f, y, linePaint)
    y += 65f

    fun row(label: String, value: String) {
        canvas.drawText(label, 70f, y, bodyPaint)
        val valueWidth = strongPaint.measureText(value)
        canvas.drawText(value, width - 70f - valueWidth, y, strongPaint)
        y += 55f
    }

    row("Yıllık tahsilat", formatMoney(annualCollectionsKurus))
    row("Yıllık gider", formatMoney(annualExpensesKurus))
    row("Yıllık net", signedMoney(annualNetKurus))

    y += 20f
    canvas.drawLine(70f, y, width - 70f, y, linePaint)
    y += 60f
    canvas.drawText("Aylık özet", 70f, y, headingPaint)
    y += 55f

    monthlySummaries.forEach { summary ->
        val line = "${monthName(summary.month)}:  Tahsilat ${formatMoney(summary.collectionsKurus)}   •   Gider ${formatMoney(summary.expensesKurus)}   •   Net ${signedMoney(summary.netKurus)}"
        canvas.drawText(line, 85f, y, bodyPaint)
        y += 52f
    }

    y += 15f
    canvas.drawLine(70f, y, width - 70f, y, linePaint)
    y += 60f
    canvas.drawText("Gider kategorileri", 70f, y, headingPaint)
    y += 55f

    if (expenseCategories.isEmpty()) {
        canvas.drawText("Bu yıl gider bulunmuyor.", 85f, y, bodyPaint)
    } else {
        expenseCategories.take(8).forEach { category ->
            canvas.drawText("• ${category.category} (${category.count}): ${formatMoney(category.totalKurus)}", 85f, y, bodyPaint)
            y += 55f
        }
    }

    bitmap.compress(Bitmap.CompressFormat.JPEG, 92, output)
    bitmap.recycle()
}

private fun yearStartMillis(year: Int): Long =
    LocalDate.of(year, 1, 1)
        .atStartOfDay(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()

private fun millisToYearMonth(millis: Long): YearMonth =
    YearMonth.from(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))

private fun monthTitle(yearMonth: YearMonth): String =
    "${monthName(yearMonth.monthValue)} ${yearMonth.year}"

private fun monthName(month: Int): String =
    java.time.Month.of(month)
        .getDisplayName(TextStyle.FULL, Locale("tr", "TR"))
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("tr", "TR")) else it.toString() }

private fun formatDate(millis: Long): String =
    Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))

private fun formatMoney(kurus: Long): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("tr", "TR"))
    return formatter.format(kurus / 100.0)
}

private fun signedMoney(kurus: Long): String =
    if (kurus >= 0) "+${formatMoney(kurus)}" else "−${formatMoney(-kurus)}"

private fun excelMoney(kurus: Long): String =
    String.format(Locale("tr", "TR"), "%.2f TL", kurus / 100.0)

private fun collectionTypeName(type: CollectionType): String = when (type) {
    CollectionType.DUES -> "Aidat"
    CollectionType.EXTRA_CHARGE -> "Ek ödeme"
    CollectionType.OTHER -> "Diğer tahsilat"
}

private fun xmlEscape(value: String): String = value
    .replace("&", "&amp;")
    .replace("<", "&lt;")
    .replace(">", "&gt;")
    .replace("\"", "&quot;")
    .replace("'", "&apos;")
