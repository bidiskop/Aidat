package com.ridvanosma.aidat.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ApartmentEntity::class,
        UnitEntity::class,
        DuesRateEntity::class,
        MonthlyDueEntity::class,
        CollectionEntity::class,
        ExpenseEntity::class,
        ExtraChargeEntity::class,
        ExtraChargeUnitEntity::class
    ],
    version = 3,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AidatDatabase : RoomDatabase() {
    abstract fun aidatDao(): AidatDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS extra_charge_units (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        extraChargeId INTEGER NOT NULL,
                        unitId INTEGER NOT NULL,
                        amountKurus INTEGER NOT NULL,
                        paidKurus INTEGER NOT NULL,
                        FOREIGN KEY(extraChargeId) REFERENCES extra_charges(id) ON DELETE CASCADE,
                        FOREIGN KEY(unitId) REFERENCES units(id) ON DELETE CASCADE
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_extra_charge_units_extraChargeId ON extra_charge_units(extraChargeId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_extra_charge_units_unitId ON extra_charge_units(unitId)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_extra_charge_units_extraChargeId_unitId ON extra_charge_units(extraChargeId, unitId)")
            }
        }


        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS expenses_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        apartmentId INTEGER NOT NULL,
                        unitId INTEGER,
                        amountKurus INTEGER NOT NULL,
                        category TEXT NOT NULL,
                        description TEXT NOT NULL,
                        expenseDate INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        FOREIGN KEY(apartmentId) REFERENCES apartments(id) ON DELETE CASCADE,
                        FOREIGN KEY(unitId) REFERENCES units(id) ON DELETE SET NULL
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO expenses_new (id, apartmentId, unitId, amountKurus, category, description, expenseDate, createdAt, updatedAt)
                    SELECT id, apartmentId, NULL, amountKurus, category, description, expenseDate, createdAt, updatedAt FROM expenses
                """.trimIndent())
                db.execSQL("DROP TABLE expenses")
                db.execSQL("ALTER TABLE expenses_new RENAME TO expenses")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_expenses_apartmentId ON expenses(apartmentId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_expenses_unitId ON expenses(unitId)")
            }
        }

        @Volatile private var INSTANCE: AidatDatabase? = null

        fun getInstance(context: Context): AidatDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AidatDatabase::class.java,
                    "aidat.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { INSTANCE = it }
            }
    }
}
