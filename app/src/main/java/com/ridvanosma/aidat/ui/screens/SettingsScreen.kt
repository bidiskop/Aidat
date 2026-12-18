package com.ridvanosma.aidat.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Button
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ridvanosma.aidat.data.local.ApartmentEntity
import com.ridvanosma.aidat.ui.theme.ThemeMode
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    apartment: ApartmentEntity,
    currentDuesKurus: Long,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onUpdateApartment: (String, Long) -> Unit,
    onChangeDues: (Long, Int, Int) -> Unit,
    onExportBackup: suspend (android.net.Uri) -> Result<Unit>,
    onRestoreBackup: suspend (android.net.Uri) -> Result<Unit>
) {
    var showApartmentDialog by remember { mutableStateOf(false) }
    var showDuesDialog by remember { mutableStateOf(false) }
    var pendingRestoreUri by remember { mutableStateOf<android.net.Uri?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val createBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                onExportBackup(uri).fold(
                    onSuccess = { snackbarHostState.showSnackbar("Yedek başarıyla oluşturuldu.") },
                    onFailure = { snackbarHostState.showSnackbar(it.message ?: "Yedek oluşturulamadı.") }
                )
            }
        }
    }

    val restoreBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) pendingRestoreUri = uri
    }

    androidx.compose.material3.Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Ayarlar", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Apartman, aidat ve görünüm ayarları", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item {
                SettingsCard(
                    icon = { Icon(Icons.Default.Apartment, null) },
                    title = "Apartman bilgileri",
                    subtitle = "${apartment.name} • Başlangıç bakiyesi ${(apartment.openingBalanceKurus / 100.0)} TL",
                    onClick = { showApartmentDialog = true }
                )
            }
            item {
                SettingsCard(
                    icon = { Icon(Icons.Default.Payments, null) },
                    title = "Aidat tarifesi",
                    subtitle = "Geçerli aylık aidat ${(currentDuesKurus / 100.0)} TL",
                    onClick = { showDuesDialog = true }
                )
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Default.DarkMode, null)
                            Column {
                                Text("Tema", fontWeight = FontWeight.SemiBold)
                                Text("Uygulamanın görünümünü seçin", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = themeMode == mode,
                                    onClick = { onThemeModeChange(mode) },
                                    label = {
                                        Text(
                                            when (mode) {
                                                ThemeMode.SYSTEM -> "Sistem"
                                                ThemeMode.LIGHT -> "Açık"
                                                ThemeMode.DARK -> "Koyu"
                                            }
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Default.Backup, null)
                            Column {
                                Text("Yedekleme ve geri yükleme", fontWeight = FontWeight.SemiBold)
                                Text(
                                    "Apartman, daire, aidat, tahsilat ve gider verilerini tek dosyada saklayın.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Button(
                            onClick = {
                                val date = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
                                createBackupLauncher.launch("Aidat_Yedek_$date.json")
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Backup, null)
                            Text("  Yedek oluştur")
                        }
                        OutlinedButton(
                            onClick = { restoreBackupLauncher.launch(arrayOf("application/json", "text/plain")) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Restore, null)
                            Text("  Yedekten geri yükle")
                        }
                        Text(
                            "Geri yükleme, uygulamadaki mevcut verilerin tamamının yerine seçilen yedeği getirir.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showApartmentDialog) {
        ApartmentEditDialog(
            apartment = apartment,
            onDismiss = { showApartmentDialog = false },
            onSave = { name, opening ->
                onUpdateApartment(name, opening)
                showApartmentDialog = false
            }
        )
    }

    if (showDuesDialog) {
        DuesRateDialog(
            currentDuesKurus = currentDuesKurus,
            onDismiss = { showDuesDialog = false },
            onSave = { amount, year, month ->
                onChangeDues(amount, year, month)
                showDuesDialog = false
            }
        )
    }

    if (pendingRestoreUri != null) {
        AlertDialog(
            onDismissRequest = { pendingRestoreUri = null },
            title = { Text("Yedek geri yüklensin mi?") },
            text = {
                Text("Mevcut tüm apartman ve işlem verileri silinerek seçilen yedek geri yüklenecek. Bu işlem geri alınamaz.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val uri = pendingRestoreUri ?: return@TextButton
                        pendingRestoreUri = null
                        scope.launch {
                            onRestoreBackup(uri).fold(
                                onSuccess = { snackbarHostState.showSnackbar("Yedek başarıyla geri yüklendi.") },
                                onFailure = { snackbarHostState.showSnackbar(it.message ?: "Yedek geri yüklenemedi.") }
                            )
                        }
                    }
                ) { Text("Geri yükle") }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestoreUri = null }) { Text("İptal") }
            }
        )
    }
}

@Composable
private fun SettingsCard(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            Modifier.padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            icon()
            Column {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ApartmentEditDialog(
    apartment: ApartmentEntity,
    onDismiss: () -> Unit,
    onSave: (String, Long) -> Unit
) {
    var name by remember(apartment.id) { mutableStateOf(apartment.name) }
    var opening by remember(apartment.id) { mutableStateOf((apartment.openingBalanceKurus / 100.0).toString()) }
    val openingKurus = opening.replace(',', '.').toDoubleOrNull()?.times(100)?.toLong()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Apartman bilgileri") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Apartman adı") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = opening,
                    onValueChange = { opening = it },
                    label = { Text("Başlangıç kasa bakiyesi") },
                    suffix = { Text("TL") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && openingKurus != null,
                onClick = { onSave(name.trim(), openingKurus ?: 0) }
            ) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("İptal") } }
    )
}

@Composable
private fun DuesRateDialog(
    currentDuesKurus: Long,
    onDismiss: () -> Unit,
    onSave: (Long, Int, Int) -> Unit
) {
    val now = LocalDate.now()
    var amount by remember { mutableStateOf((currentDuesKurus / 100.0).toString()) }
    var year by remember { mutableStateOf(now.year.toString()) }
    var month by remember { mutableStateOf(now.monthValue.toString()) }
    val amountKurus = amount.replace(',', '.').toDoubleOrNull()?.times(100)?.toLong()
    val yearValue = year.toIntOrNull()
    val monthValue = month.toIntOrNull()
    val valid = amountKurus != null && amountKurus > 0 && yearValue != null && monthValue in 1..12

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni aidat tarifesi") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Yeni tutar seçilen aydan itibaren geçerli olur. Geçmiş aylar değişmez.")
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Aylık aidat") },
                    suffix = { Text("TL") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = month,
                        onValueChange = { month = it.filter(Char::isDigit).take(2) },
                        label = { Text("Ay") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = year,
                        onValueChange = { year = it.filter(Char::isDigit).take(4) },
                        label = { Text("Yıl") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid,
                onClick = { onSave(amountKurus!!, yearValue!!, monthValue!!) }
            ) { Text("Uygula") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("İptal") } }
    )
}
