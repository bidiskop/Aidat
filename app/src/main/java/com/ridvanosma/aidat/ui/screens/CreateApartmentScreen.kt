package com.ridvanosma.aidat.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateApartmentScreen(
    onCreate: (String, Int, Long, Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var unitCount by remember { mutableStateOf(12) }
    var monthlyDues by remember { mutableStateOf("350") }
    var openingBalance by remember { mutableStateOf("0") }
    var expanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Apartment,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text("Aidat", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("İlk apartmanınızı oluşturarak başlayın.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Apartman adı") },
                    placeholder = { Text("Özlem Apartmanı") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )

                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = "$unitCount daire",
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        label = { Text("Daire sayısı") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        shape = RoundedCornerShape(16.dp)
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        (1..20).forEach { count ->
                            DropdownMenuItem(
                                text = { Text("$count daire") },
                                onClick = { unitCount = count; expanded = false }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = monthlyDues,
                    onValueChange = { monthlyDues = it.filter { ch -> ch.isDigit() || ch == ',' || ch == '.' }; error = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Aylık aidat") },
                    suffix = { Text("TL") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )

                OutlinedTextField(
                    value = openingBalance,
                    onValueChange = { openingBalance = it.filter { ch -> ch.isDigit() || ch == ',' || ch == '.' }; error = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Başlangıç kasa bakiyesi") },
                    supportingText = { Text("Mevcut kasayı aktarmıyorsanız 0 bırakın.") },
                    suffix = { Text("TL") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )

                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }

                Button(
                    onClick = {
                        val duesKurus = monthlyDues.toKurusOrNull()
                        val openingKurus = openingBalance.toKurusOrNull()
                        when {
                            name.isBlank() -> error = "Apartman adını yazın."
                            duesKurus == null || duesKurus <= 0 -> error = "Geçerli bir aidat tutarı girin."
                            openingKurus == null || openingKurus < 0 -> error = "Geçerli bir başlangıç bakiyesi girin."
                            else -> onCreate(name, unitCount, duesKurus, openingKurus)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Apartmanı oluştur")
                }
            }
        }

        Text(
            "Daireler 1'den başlayarak otomatik oluşturulur. Daire adları ve kişi bilgileri daha sonra düzenlenebilir.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
    }
}

private fun String.toKurusOrNull(): Long? {
    val normalized = trim().replace(".", "").replace(',', '.')
    return normalized.toBigDecimalOrNull()?.movePointRight(2)?.toLong()
}
