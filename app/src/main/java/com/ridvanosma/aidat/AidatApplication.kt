package com.ridvanosma.aidat

import android.app.Application
import com.ridvanosma.aidat.data.local.AidatDatabase

class AidatApplication : Application() {
    val database: AidatDatabase by lazy { AidatDatabase.getInstance(this) }
}
