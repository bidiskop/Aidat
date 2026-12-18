package com.ridvanosma.aidat.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Destination(val route: String, val label: String, val icon: ImageVector) {
    data object Home : Destination("home", "Ana", Icons.Default.Home)
    data object Dues : Destination("dues", "Aidatlar", Icons.Default.Payments)
    data object Units : Destination("units", "Daireler", Icons.Default.Apartment)
    data object Transactions : Destination("transactions", "İşlemler", Icons.Default.ReceiptLong)
    data object Reports : Destination("reports", "Raporlar", Icons.Default.Assessment)
    data object ExtraCharges : Destination("extra_charges", "Ek Ödemeler", Icons.Default.Payments)
    data object Settings : Destination("settings", "Ayarlar", Icons.Default.Settings)
    data object CreateApartment : Destination("create_apartment", "Apartman Oluştur", Icons.Default.Apartment)

    companion object {
        val bottomItems = listOf(Home, Dues, Units, Transactions, Reports)
    }
}
