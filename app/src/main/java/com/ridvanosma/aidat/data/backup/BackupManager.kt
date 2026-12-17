package com.ridvanosma.aidat.data.backup

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import com.ridvanosma.aidat.data.local.AidatDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.OutputStreamWriter
import java.time.Instant

class BackupManager(
    private val context: Context,
    private val database: AidatDatabase
) {
    companion object {
        private const val FORMAT = "aidat-backup"
        private const val FORMAT_VERSION = 1

        private val exportTables = listOf(
            "apartments",
            "units",
            "dues_rates",
            "monthly_dues",
            "extra_charges",
            "extra_charge_units",
            "collections",
            "expenses"
        )

        private val deleteOrder = listOf(
            "collections",
            "expenses",
            "extra_charge_units",
            "extra_charges",
            "monthly_dues",
            "dues_rates",
            "units",
            "apartments"
        )
    }

    suspend fun exportTo(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject().apply {
                put("format", FORMAT)
                put("formatVersion", FORMAT_VERSION)
                put("createdAt", Instant.now().toString())
                put("databaseVersion", 3)
            }

            val tablesObject = JSONObject()
            val db = database.openHelper.readableDatabase
            exportTables.forEach { table ->
                tablesObject.put(table, readTable(db.query("SELECT * FROM $table")))
            }
            root.put("tables", tablesObject)

            val output = context.contentResolver.openOutputStream(uri, "wt")
                ?: error("Yedek dosyası açılamadı.")
            output.use { stream ->
                OutputStreamWriter(stream, Charsets.UTF_8).use { writer ->
                    writer.write(root.toString(2))
                }
            }
        }
    }

    suspend fun restoreFrom(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val input = context.contentResolver.openInputStream(uri)
                ?: error("Yedek dosyası açılamadı.")
            val jsonText = input.bufferedReader(Charsets.UTF_8).use(BufferedReader::readText)
            val root = JSONObject(jsonText)

            require(root.optString("format") == FORMAT) {
                "Seçilen dosya Aidat uygulaması yedeği değil."
            }
            require(root.optInt("formatVersion", -1) == FORMAT_VERSION) {
                "Yedek biçimi bu uygulama sürümüyle uyumlu değil."
            }

            val tablesObject = root.getJSONObject("tables")
            exportTables.forEach { table ->
                require(tablesObject.has(table)) { "Yedekte eksik tablo var: $table" }
            }

            val db = database.openHelper.writableDatabase
            db.beginTransaction()
            try {
                deleteOrder.forEach { table -> db.execSQL("DELETE FROM $table") }

                exportTables.forEach { table ->
                    val rows = tablesObject.getJSONArray(table)
                    for (index in 0 until rows.length()) {
                        val values = jsonToContentValues(rows.getJSONObject(index))
                        val result = db.insert(table, SQLiteDatabase.CONFLICT_ABORT, values)
                        check(result != -1L) { "$table tablosu geri yüklenemedi." }
                    }
                }

                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }

            database.invalidationTracker.refreshVersionsAsync()
        }
    }

    private fun readTable(cursor: Cursor): JSONArray {
        cursor.use {
            val rows = JSONArray()
            while (it.moveToNext()) {
                val row = JSONObject()
                for (columnIndex in 0 until it.columnCount) {
                    val columnName = it.getColumnName(columnIndex)
                    when (it.getType(columnIndex)) {
                        Cursor.FIELD_TYPE_NULL -> row.put(columnName, JSONObject.NULL)
                        Cursor.FIELD_TYPE_INTEGER -> row.put(columnName, it.getLong(columnIndex))
                        Cursor.FIELD_TYPE_FLOAT -> row.put(columnName, it.getDouble(columnIndex))
                        Cursor.FIELD_TYPE_STRING -> row.put(columnName, it.getString(columnIndex))
                        Cursor.FIELD_TYPE_BLOB -> error("Yedeklenemeyen veri türü bulundu: $columnName")
                    }
                }
                rows.put(row)
            }
            return rows
        }
    }

    private fun jsonToContentValues(row: JSONObject): ContentValues {
        val values = ContentValues()
        val keys = row.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val value = row.get(key)
            when (value) {
                JSONObject.NULL -> values.putNull(key)
                is Int -> values.put(key, value)
                is Long -> values.put(key, value)
                is Double -> values.put(key, value)
                is Boolean -> values.put(key, if (value) 1 else 0)
                else -> values.put(key, value.toString())
            }
        }
        return values
    }
}
