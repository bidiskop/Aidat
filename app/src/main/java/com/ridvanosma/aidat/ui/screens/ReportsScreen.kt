package com.ridvanosma.aidat.ui.screens

import android.content.Context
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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

    val apartment = homeState.apartment
    val yearMonth = YearMonth.of(duesState.year, duesState.month)
    val monthCollections = remember(collections, yearMonth) {
        collections.filter { millisToYearMonth(it.paymentDate) == yearMonth }
    }
    val monthExpenses = remember(expenses, yearMonth) {
        expenses.filter { millisToYearMonth(it.expenseDate) == yearMonth }
    }
    val unitById = remember(units) { units.associateBy { it.id } }
    val unpaidRows = duesState.rows.filterNot { it.isPaid }

    val createExcel = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.ms-excel")
    ) { uri ->
        if (uri != null && pendingExport == ExportKind.EXCEL && apartment != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { output ->
                    output.write(
                        buildExcelXml(
                            apartmentName = apartment.name,
                            homeState = homeState,
                            duesState = duesState,
                            units = units,
                            collections = monthCollections,
                            expenses = monthExpenses
                        ).toByteArray(Charsets.UTF_8)
                    )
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
                    createSummaryJpeg(
                        output = output,
                        apartmentName = apartment.name,
                        yearMonth = yearMonth,
                        homeState = homeState,
                        duesState = duesState,
                        unpaidUnits = unpaidRows.map { it.unit }
                    )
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
            MonthSelector(
                yearMonth = yearMonth,
                onPreviousMonth = onPreviousMonth,
                onNextMonth = onNextMonth,
                onCurrentMonth = onCurrentMonth
            )
        }

        item {
            SummaryCard(homeState = homeState, duesState = duesState)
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
                        createExcel.launch("Aidat_Raporu_${yearMonth.year}_${yearMonth.monthValue}.xls")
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
                        createJpeg.launch("Aidat_Ozet_${yearMonth.year}_${yearMonth.monthValue}.jpg")
                    }
                ) {
                    Icon(Icons.Default.Image, contentDescription = null)
                    Text(" JPEG")
                }
            }
        }

        item { SectionTitle("Aidat durumu") }
        if (duesState.rows.isEmpty()) {
            item { EmptyCard("Bu ay için daire kaydı bulunamadı.") }
        } else {
            items(duesState.rows, key = { it.unit.id }) { row ->
                ReportLine(
                    title = row.unit.unitName,
                    subtitle = if (row.isPaid) "Ödendi" else "Ödenmedi",
                    amountKurus = row.amountKurus,
                    positive = row.isPaid
                )
            }
        }

        item { SectionTitle("Bu ayki tahsilatlar") }
        if (monthCollections.isEmpty()) {
            item { EmptyCard("Bu ay tahsilat bulunmuyor.") }
        } else {
            items(monthCollections, key = { "c${it.id}" }) { collection ->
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
            items(monthExpenses, key = { "e${it.id}" }) { expense ->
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
                        .then(Modifier.clickable(onClick = onCurrentMonth))
                )
            }
            IconButton(onClick = onNextMonth) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Sonraki ay")
            }
        }
    }
}

@Composable
private fun SummaryCard(homeState: HomeUiState, duesState: DuesUiState) {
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

private fun buildExcelXml(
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
        append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
        append("<?mso-application progid=\"Excel.Sheet\"?>")
        append("<Workbook xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\" ")
        append("xmlns:ss=\"urn:schemas-microsoft-com:office:spreadsheet\">")
        append("<Styles><Style ss:ID=\"Header\"><Font ss:Bold=\"1\"/><Interior ss:Color=\"#D9EAD3\" ss:Pattern=\"Solid\"/></Style></Styles>")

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
            add(listOf("Daire", "Durum", "Tutar"))
            duesState.rows.forEach { row ->
                add(listOf(row.unit.unitName, if (row.isPaid) "Ödendi" else "Ödenmedi", excelMoney(row.amountKurus)))
            }
        })

        worksheet("Borçlu Daireler", buildList {
            add(listOf("Daire", "Dönem", "Borç"))
            duesState.rows.filterNot { it.isPaid }.forEach { row ->
                add(listOf(row.unit.unitName, monthTitle(yearMonth), excelMoney(row.amountKurus)))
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

private fun createSummaryJpeg(
    output: OutputStream,
    apartmentName: String,
    yearMonth: YearMonth,
    homeState: HomeUiState,
    duesState: DuesUiState,
    unpaidUnits: List<UnitEntity>
) {
    val width = 1200
    val baseHeight = 1160
    val extraHeight = (unpaidUnits.size.coerceAtMost(12) * 58)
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

private fun millisToYearMonth(millis: Long): YearMonth =
    YearMonth.from(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))

private fun monthTitle(yearMonth: YearMonth): String {
    val month = yearMonth.month.getDisplayName(TextStyle.FULL, Locale("tr", "TR"))
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("tr", "TR")) else it.toString() }
    return "$month ${yearMonth.year}"
}

private fun formatDate(millis: Long): String =
    Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))

private fun formatMoney(kurus: Long): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("tr", "TR"))
    return formatter.format(kurus / 100.0)
}

private fun excelMoney(kurus: Long): String = String.format(Locale("tr", "TR"), "%.2f TL", kurus / 100.0)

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
