package com.ridvanosma.aidat.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AidatDao {
    @Query("SELECT * FROM apartments ORDER BY createdAt")
    fun observeApartments(): Flow<List<ApartmentEntity>>

    @Query("SELECT * FROM apartments ORDER BY createdAt LIMIT 1")
    fun observeFirstApartment(): Flow<ApartmentEntity?>

    @Insert
    suspend fun insertApartment(apartment: ApartmentEntity): Long

    @Insert
    suspend fun insertUnits(units: List<UnitEntity>)

    @Insert
    suspend fun insertDuesRate(rate: DuesRateEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMonthlyDues(dues: List<MonthlyDueEntity>)

    @Insert
    suspend fun insertCollection(collection: CollectionEntity): Long

    @Update
    suspend fun updateCollection(collection: CollectionEntity)

    @Query("DELETE FROM collections WHERE id = :collectionId")
    suspend fun deleteCollectionById(collectionId: Long)

    @Query("UPDATE extra_charge_units SET paidKurus = 0 WHERE extraChargeId = :extraChargeId AND unitId = :unitId")
    suspend fun resetExtraChargeUnitPayment(extraChargeId: Long, unitId: Long)

    @Transaction
    suspend fun deleteCollectionSafely(collection: CollectionEntity) {
        when (collection.type) {
            CollectionType.OTHER -> deleteCollectionById(collection.id)
            CollectionType.EXTRA_CHARGE -> {
                deleteCollectionById(collection.id)
                val chargeId = collection.extraChargeId
                val unitId = collection.unitId
                if (chargeId != null && unitId != null) {
                    resetExtraChargeUnitPayment(chargeId, unitId)
                }
            }
            CollectionType.DUES -> Unit // Aidatlar kendi ekranından geri alınır.
        }
    }

    @Query("""
        DELETE FROM collections
        WHERE type = 'EXTRA_CHARGE'
          AND extraChargeId IS NOT NULL
          AND NOT EXISTS (
              SELECT 1 FROM extra_charges ec WHERE ec.id = collections.extraChargeId
          )
    """)
    suspend fun deleteOrphanExtraChargeCollections()

    @Query("SELECT * FROM collections WHERE apartmentId = :apartmentId ORDER BY paymentDate DESC, id DESC")
    fun observeCollections(apartmentId: Long): Flow<List<CollectionEntity>>

    @Update
    suspend fun updateMonthlyDue(due: MonthlyDueEntity)

    @Update
    suspend fun updateUnit(unit: UnitEntity)

    @Insert
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Update
    suspend fun updateExpense(expense: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE id = :expenseId")
    suspend fun deleteExpense(expenseId: Long)

    @Query("SELECT * FROM expenses WHERE apartmentId = :apartmentId ORDER BY expenseDate DESC, id DESC")
    fun observeExpenses(apartmentId: Long): Flow<List<ExpenseEntity>>

    @Query("SELECT COALESCE(SUM(amountKurus), 0) FROM collections WHERE apartmentId = :apartmentId")
    fun observeTotalCollections(apartmentId: Long): Flow<Long>

    @Query("SELECT COALESCE(SUM(amountKurus), 0) FROM expenses WHERE apartmentId = :apartmentId")
    fun observeTotalExpenses(apartmentId: Long): Flow<Long>

    @Query("""
        SELECT COALESCE(SUM(amountKurus), 0)
        FROM collections
        WHERE apartmentId = :apartmentId
          AND paymentDate >= :startMillis
          AND paymentDate < :endMillis
    """)
    fun observeCollectionsForPeriod(
        apartmentId: Long,
        startMillis: Long,
        endMillis: Long
    ): Flow<Long>

    @Query("""
        SELECT COALESCE(SUM(amountKurus), 0)
        FROM expenses
        WHERE apartmentId = :apartmentId
          AND expenseDate >= :startMillis
          AND expenseDate < :endMillis
    """)
    fun observeExpensesForPeriod(
        apartmentId: Long,
        startMillis: Long,
        endMillis: Long
    ): Flow<Long>

    @Query("SELECT * FROM units WHERE apartmentId = :apartmentId AND isActive = 1 ORDER BY unitNumber")
    fun observeUnits(apartmentId: Long): Flow<List<UnitEntity>>

    @Query("SELECT * FROM monthly_dues WHERE apartmentId = :apartmentId ORDER BY year DESC, month DESC, unitId")
    fun observeAllMonthlyDues(apartmentId: Long): Flow<List<MonthlyDueEntity>>

    @Query("SELECT * FROM units WHERE apartmentId = :apartmentId AND isActive = 1 ORDER BY unitNumber")
    suspend fun getActiveUnits(apartmentId: Long): List<UnitEntity>

    @Query("""
        SELECT * FROM monthly_dues
        WHERE apartmentId = :apartmentId AND year = :year AND month = :month
        ORDER BY unitId
    """)
    fun observeMonthlyDues(
        apartmentId: Long,
        year: Int,
        month: Int
    ): Flow<List<MonthlyDueEntity>>

    @Query("""
        SELECT * FROM monthly_dues
        WHERE unitId = :unitId AND year = :year AND month = :month
        LIMIT 1
    """)
    suspend fun getMonthlyDue(unitId: Long, year: Int, month: Int): MonthlyDueEntity?

    @Query("""
        SELECT amountKurus FROM dues_rates
        WHERE apartmentId = :apartmentId
          AND (startYear < :year OR (startYear = :year AND startMonth <= :month))
          AND (
              endYear IS NULL OR
              endYear > :year OR
              (endYear = :year AND endMonth >= :month)
          )
        ORDER BY startYear DESC, startMonth DESC
        LIMIT 1
    """)
    fun observeDuesRate(apartmentId: Long, year: Int, month: Int): Flow<Long?>

    @Query("""
        SELECT amountKurus FROM dues_rates
        WHERE apartmentId = :apartmentId
          AND (startYear < :year OR (startYear = :year AND startMonth <= :month))
          AND (
              endYear IS NULL OR
              endYear > :year OR
              (endYear = :year AND endMonth >= :month)
          )
        ORDER BY startYear DESC, startMonth DESC
        LIMIT 1
    """)
    suspend fun getDuesRate(apartmentId: Long, year: Int, month: Int): Long?

    @Query("DELETE FROM collections WHERE monthlyDueId = :monthlyDueId AND type = 'DUES'")
    suspend fun deleteDuesCollections(monthlyDueId: Long)

    @Transaction
    suspend fun ensureMonthlyDues(apartmentId: Long, year: Int, month: Int) {
        val amount = getDuesRate(apartmentId, year, month) ?: return
        val units = getActiveUnits(apartmentId)
        insertMonthlyDues(
            units.map { unit ->
                MonthlyDueEntity(
                    apartmentId = apartmentId,
                    unitId = unit.id,
                    year = year,
                    month = month,
                    amountKurus = amount
                )
            }
        )
    }

    @Transaction
    suspend fun setDuePayment(
        apartmentId: Long,
        unitId: Long,
        year: Int,
        month: Int,
        paidAmountKurus: Long,
        paymentDate: Long
    ) {
        ensureMonthlyDues(apartmentId, year, month)
        val due = getMonthlyDue(unitId, year, month) ?: return
        deleteDuesCollections(due.id)

        val safeAmount = paidAmountKurus.coerceAtLeast(0L)
        if (safeAmount > 0L) {
            insertCollection(
                CollectionEntity(
                    apartmentId = apartmentId,
                    unitId = unitId,
                    monthlyDueId = due.id,
                    amountKurus = safeAmount,
                    paymentDate = paymentDate,
                    type = CollectionType.DUES,
                    description = "$month/$year aidatı"
                )
            )
        }
        updateMonthlyDue(due.copy(paidKurus = safeAmount))
    }

    @Transaction
    suspend fun undoDuePayment(unitId: Long, year: Int, month: Int) {
        val due = getMonthlyDue(unitId, year, month) ?: return
        deleteDuesCollections(due.id)
        updateMonthlyDue(due.copy(paidKurus = 0))
    }

    @Transaction
    suspend fun createApartment(
        name: String,
        unitCount: Int,
        monthlyDuesKurus: Long,
        openingBalanceKurus: Long,
        startYear: Int,
        startMonth: Int
    ): Long {
        val apartmentId = insertApartment(
            ApartmentEntity(
                name = name,
                unitCount = unitCount,
                openingBalanceKurus = openingBalanceKurus
            )
        )
        insertUnits((1..unitCount).map { number ->
            UnitEntity(apartmentId = apartmentId, unitNumber = number)
        })
        insertDuesRate(
            DuesRateEntity(
                apartmentId = apartmentId,
                amountKurus = monthlyDuesKurus,
                startYear = startYear,
                startMonth = startMonth
            )
        )
        return apartmentId
    }

    @Insert
    suspend fun insertExtraCharge(charge: ExtraChargeEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertExtraChargeUnits(items: List<ExtraChargeUnitEntity>)

    @Query("SELECT * FROM extra_charges WHERE apartmentId = :apartmentId ORDER BY createdAt DESC, id DESC")
    fun observeExtraCharges(apartmentId: Long): Flow<List<ExtraChargeEntity>>

    @Query("SELECT * FROM extra_charge_units WHERE extraChargeId IN (SELECT id FROM extra_charges WHERE apartmentId = :apartmentId)")
    fun observeExtraChargeUnits(apartmentId: Long): Flow<List<ExtraChargeUnitEntity>>

    @Query("SELECT * FROM extra_charge_units WHERE id = :itemId LIMIT 1")
    suspend fun getExtraChargeUnit(itemId: Long): ExtraChargeUnitEntity?

    @Query("DELETE FROM collections WHERE extraChargeId = :extraChargeId AND unitId = :unitId AND type = 'EXTRA_CHARGE'")
    suspend fun deleteExtraChargeCollection(extraChargeId: Long, unitId: Long)

    @Query("DELETE FROM collections WHERE extraChargeId = :chargeId AND type = 'EXTRA_CHARGE'")
    suspend fun deleteCollectionsForExtraCharge(chargeId: Long)

    @Query("DELETE FROM extra_charges WHERE id = :chargeId")
    suspend fun deleteExtraChargeRow(chargeId: Long)

    @Transaction
    suspend fun deleteExtraCharge(chargeId: Long) {
        // Önce kasaya yansıyan tahsilatlar temizlenir, sonra ek ödeme silinir.
        deleteCollectionsForExtraCharge(chargeId)
        deleteExtraChargeRow(chargeId)
    }

    @Transaction
    suspend fun createExtraCharge(
        apartmentId: Long,
        title: String,
        amountKurus: Long,
        dueDate: Long?,
        description: String,
        unitIds: List<Long>
    ) {
        val chargeId = insertExtraCharge(
            ExtraChargeEntity(
                apartmentId = apartmentId,
                title = title,
                amountPerUnitKurus = amountKurus,
                dueDate = dueDate,
                description = description
            )
        )
        insertExtraChargeUnits(unitIds.distinct().map { unitId ->
            ExtraChargeUnitEntity(
                extraChargeId = chargeId,
                unitId = unitId,
                amountKurus = amountKurus
            )
        })
    }

    @Transaction
    suspend fun setExtraChargePayment(itemId: Long, paidKurus: Long, paymentDate: Long) {
        val item = getExtraChargeUnit(itemId) ?: return
        val safeAmount = paidKurus.coerceAtLeast(0L)

        // Aynı daire/ek ödeme için tek güncel tahsilat kaydı tutulur.
        deleteExtraChargeCollection(item.extraChargeId, item.unitId)

        if (safeAmount > 0L) {
            val apartmentId = getApartmentIdForExtraCharge(item.extraChargeId) ?: return
            val title = getExtraChargeTitle(item.extraChargeId) ?: "Ek ödeme"
            insertCollection(
                CollectionEntity(
                    apartmentId = apartmentId,
                    unitId = item.unitId,
                    extraChargeId = item.extraChargeId,
                    amountKurus = safeAmount,
                    paymentDate = paymentDate,
                    type = CollectionType.EXTRA_CHARGE,
                    description = title
                )
            )
        }

        // Eksik, tam veya fazla ödeme gerçek tutarıyla saklanır.
        updateExtraChargeUnit(item.copy(paidKurus = safeAmount))
    }

    @Update
    suspend fun updateExtraChargeUnit(item: ExtraChargeUnitEntity)

    @Query("SELECT apartmentId FROM extra_charges WHERE id = :chargeId LIMIT 1")
    suspend fun getApartmentIdForExtraCharge(chargeId: Long): Long?

    @Query("SELECT title FROM extra_charges WHERE id = :chargeId LIMIT 1")
    suspend fun getExtraChargeTitle(chargeId: Long): String?


    @Update
    suspend fun updateApartment(apartment: ApartmentEntity)

    @Query("UPDATE dues_rates SET endYear = :endYear, endMonth = :endMonth WHERE apartmentId = :apartmentId AND endYear IS NULL AND endMonth IS NULL")
    suspend fun closeCurrentDuesRate(apartmentId: Long, endYear: Int, endMonth: Int)

    @Transaction
    suspend fun changeDuesRate(apartmentId: Long, amountKurus: Long, startYear: Int, startMonth: Int) {
        val previous = java.time.YearMonth.of(startYear, startMonth).minusMonths(1)
        closeCurrentDuesRate(apartmentId, previous.year, previous.monthValue)
        insertDuesRate(
            DuesRateEntity(
                apartmentId = apartmentId,
                amountKurus = amountKurus,
                startYear = startYear,
                startMonth = startMonth
            )
        )
    }

}
