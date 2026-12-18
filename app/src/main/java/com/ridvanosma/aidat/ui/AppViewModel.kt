package com.ridvanosma.aidat.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ridvanosma.aidat.AidatApplication
import com.ridvanosma.aidat.data.local.ApartmentEntity
import com.ridvanosma.aidat.data.local.MonthlyDueEntity
import com.ridvanosma.aidat.data.local.CollectionEntity
import com.ridvanosma.aidat.data.local.CollectionType
import com.ridvanosma.aidat.data.local.ExpenseEntity
import com.ridvanosma.aidat.data.local.ExtraChargeEntity
import com.ridvanosma.aidat.data.local.ExtraChargeUnitEntity
import com.ridvanosma.aidat.data.local.UnitEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

sealed interface ApartmentState {
    data object Loading : ApartmentState
    data class Ready(val apartment: ApartmentEntity?) : ApartmentState
}

data class DuesRowUi(
    val unit: UnitEntity,
    val due: MonthlyDueEntity?,
    val amountKurus: Long,
    val paidKurus: Long,
    val remainingKurus: Long,
    val isPaid: Boolean
)

data class DuesUiState(
    val apartment: ApartmentEntity? = null,
    val year: Int = LocalDate.now().year,
    val month: Int = LocalDate.now().monthValue,
    val monthlyDuesKurus: Long = 0,
    val rows: List<DuesRowUi> = emptyList(),
    val paidCount: Int = 0,
    val unpaidCount: Int = 0,
    val collectedKurus: Long = 0
)

data class ExtraChargeUiState(
    val charges: List<ExtraChargeEntity> = emptyList(),
    val items: List<ExtraChargeUnitEntity> = emptyList()
)

data class HomeUiState(
    val apartment: ApartmentEntity? = null,
    val year: Int = LocalDate.now().year,
    val month: Int = LocalDate.now().monthValue,
    val totalCollectionsKurus: Long = 0,
    val monthCollectionsKurus: Long = 0,
    val totalExpensesKurus: Long = 0,
    val monthExpensesKurus: Long = 0,
    val paidCount: Int = 0,
    val unpaidCount: Int = 0
) {
    val balanceKurus: Long
        get() = (apartment?.openingBalanceKurus ?: 0) + totalCollectionsKurus - totalExpensesKurus
}

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = (application as AidatApplication).database.aidatDao()
    private val apartmentFlow = dao.observeFirstApartment()

    private val selectedDate = MutableStateFlow(LocalDate.now().withDayOfMonth(1))

    init {
        // Eski sürümde ek ödeme silinip tahsilatı kaldıysa açılışta otomatik temizle.
        viewModelScope.launch {
            dao.deleteOrphanExtraChargeCollections()
        }
    }

    val apartmentState: StateFlow<ApartmentState> = apartmentFlow
        .map<ApartmentEntity?, ApartmentState> { ApartmentState.Ready(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ApartmentState.Loading)

    val duesUiState: StateFlow<DuesUiState> = combine(apartmentFlow, selectedDate) { apartment, date ->
        apartment to date
    }.flatMapLatest { (apartment, date) ->
        if (apartment == null) {
            flowOf(DuesUiState(year = date.year, month = date.monthValue))
        } else {
            duesStateFlow(apartment, date)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DuesUiState())

    val expensesUiState: StateFlow<List<ExpenseEntity>> = apartmentFlow
        .flatMapLatest { apartment ->
            if (apartment == null) flowOf(emptyList()) else dao.observeExpenses(apartment.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val collectionsUiState: StateFlow<List<CollectionEntity>> = apartmentFlow
        .flatMapLatest { apartment ->
            if (apartment == null) flowOf(emptyList()) else dao.observeCollections(apartment.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val extraChargesUiState: StateFlow<ExtraChargeUiState> = apartmentFlow
        .flatMapLatest { apartment ->
            if (apartment == null) flowOf(ExtraChargeUiState())
            else combine(
                dao.observeExtraCharges(apartment.id),
                dao.observeExtraChargeUnits(apartment.id)
            ) { charges: List<ExtraChargeEntity>, items: List<ExtraChargeUnitEntity> ->
                ExtraChargeUiState(charges = charges, items = items)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExtraChargeUiState())

    val unitsUiState: StateFlow<List<UnitEntity>> = apartmentFlow
        .flatMapLatest { apartment ->
            if (apartment == null) flowOf(emptyList()) else dao.observeUnits(apartment.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allMonthlyDuesUiState: StateFlow<List<MonthlyDueEntity>> = apartmentFlow
        .flatMapLatest { apartment ->
            if (apartment == null) flowOf(emptyList()) else dao.observeAllMonthlyDues(apartment.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val homeUiState: StateFlow<HomeUiState> = combine(apartmentFlow, selectedDate) { apartment, date ->
        apartment to date
    }.flatMapLatest { (apartment, date) ->
        if (apartment == null) {
            flowOf(HomeUiState(year = date.year, month = date.monthValue))
        } else {
            homeStateFlow(apartment, date)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init {
        viewModelScope.launch {
            combine(apartmentFlow, selectedDate) { apartment, date -> apartment to date }
                .distinctUntilChanged()
                .collect { (apartment, date) ->
                    if (apartment != null) {
                        dao.ensureMonthlyDues(apartment.id, date.year, date.monthValue)
                    }
                }
        }
    }

    private fun duesStateFlow(apartment: ApartmentEntity, date: LocalDate): Flow<DuesUiState> =
        combine(
            dao.observeUnits(apartment.id),
            dao.observeMonthlyDues(apartment.id, date.year, date.monthValue),
            dao.observeDuesRate(apartment.id, date.year, date.monthValue)
        ) { units, dues, rate ->
            val dueByUnit = dues.associateBy { it.unitId }
            val amount = rate ?: 0
            val rows = units.map { unit ->
                val due = dueByUnit[unit.id]
                val rowAmount = due?.amountKurus ?: amount
                DuesRowUi(
                    unit = unit,
                    due = due,
                    amountKurus = rowAmount,
                    paidKurus = due?.paidKurus ?: 0L,
                    remainingKurus = (rowAmount - (due?.paidKurus ?: 0L)).coerceAtLeast(0L),
                    isPaid = due != null && due.paidKurus >= due.amountKurus
                )
            }
            DuesUiState(
                apartment = apartment,
                year = date.year,
                month = date.monthValue,
                monthlyDuesKurus = amount,
                rows = rows,
                paidCount = rows.count { it.isPaid },
                unpaidCount = rows.count { !it.isPaid },
                collectedKurus = rows.sumOf { it.paidKurus }
            )
        }

    private fun homeStateFlow(apartment: ApartmentEntity, date: LocalDate): Flow<HomeUiState> {
        val (start, end) = monthBounds(date)
        return combine(
            dao.observeTotalCollections(apartment.id),
            dao.observeCollectionsForPeriod(apartment.id, start, end),
            dao.observeTotalExpenses(apartment.id),
            dao.observeExpensesForPeriod(apartment.id, start, end),
            duesStateFlow(apartment, date)
        ) { totalCollections, monthCollections, totalExpenses, monthExpenses, dues ->
            HomeUiState(
                apartment = apartment,
                year = date.year,
                month = date.monthValue,
                totalCollectionsKurus = totalCollections,
                monthCollectionsKurus = monthCollections,
                totalExpensesKurus = totalExpenses,
                monthExpensesKurus = monthExpenses,
                paidCount = dues.paidCount,
                unpaidCount = dues.unpaidCount
            )
        }
    }

    fun previousMonth() {
        selectedDate.value = selectedDate.value.minusMonths(1)
    }

    fun nextMonth() {
        selectedDate.value = selectedDate.value.plusMonths(1)
    }

    fun goToCurrentMonth() {
        selectedDate.value = LocalDate.now().withDayOfMonth(1)
    }

    fun setDuePayment(unitId: Long, amountKurus: Long, paymentDate: Long) {
        val apartment = (apartmentState.value as? ApartmentState.Ready)?.apartment ?: return
        val date = selectedDate.value
        if (amountKurus <= 0L) return
        viewModelScope.launch {
            dao.setDuePayment(
                apartmentId = apartment.id,
                unitId = unitId,
                year = date.year,
                month = date.monthValue,
                paidAmountKurus = amountKurus,
                paymentDate = paymentDate
            )
        }
    }

    fun undoDuePayment(unitId: Long) {
        val date = selectedDate.value
        viewModelScope.launch {
            dao.undoDuePayment(unitId, date.year, date.monthValue)
        }
    }

    fun updateUnit(
        unit: UnitEntity,
        unitName: String,
        ownerName: String,
        tenantName: String,
        phone: String,
        note: String
    ) {
        viewModelScope.launch {
            dao.updateUnit(
                unit.copy(
                    unitName = unitName.trim().ifBlank { "Daire ${unit.unitNumber}" },
                    ownerName = ownerName.trim(),
                    tenantName = tenantName.trim(),
                    phone = phone.trim(),
                    note = note.trim()
                )
            )
        }
    }


    fun addOtherCollection(unitId: Long?, amountKurus: Long, description: String, paymentDate: Long) {
        val apartment = (apartmentState.value as? ApartmentState.Ready)?.apartment ?: return
        viewModelScope.launch {
            dao.insertCollection(
                CollectionEntity(
                    apartmentId = apartment.id,
                    unitId = unitId,
                    amountKurus = amountKurus,
                    paymentDate = paymentDate,
                    type = CollectionType.OTHER,
                    description = description.trim()
                )
            )
        }
    }

    fun updateCollection(
        collection: CollectionEntity,
        unitId: Long?,
        amountKurus: Long,
        description: String,
        paymentDate: Long
    ) {
        viewModelScope.launch {
            val updated = if (collection.type == CollectionType.OTHER) {
                collection.copy(
                    unitId = unitId,
                    amountKurus = amountKurus,
                    description = description.trim(),
                    paymentDate = paymentDate,
                    updatedAt = System.currentTimeMillis()
                )
            } else {
                collection.copy(
                    paymentDate = paymentDate,
                    updatedAt = System.currentTimeMillis()
                )
            }
            dao.updateCollection(updated)
        }
    }

    fun deleteCollection(collection: CollectionEntity) {
        // Aidat tahsilatı Aidatlar ekranındaki tik üzerinden geri alınır.
        if (collection.type == CollectionType.DUES) return
        viewModelScope.launch { dao.deleteCollectionSafely(collection) }
    }

    fun addExpense(unitId: Long?, amountKurus: Long, category: String, description: String, expenseDate: Long) {
        val apartment = (apartmentState.value as? ApartmentState.Ready)?.apartment ?: return
        viewModelScope.launch {
            dao.insertExpense(
                ExpenseEntity(
                    apartmentId = apartment.id,
                    unitId = unitId,
                    amountKurus = amountKurus,
                    category = category,
                    description = description,
                    expenseDate = expenseDate
                )
            )
        }
    }

    fun updateExpense(
        expense: ExpenseEntity,
        unitId: Long?,
        amountKurus: Long,
        category: String,
        description: String,
        expenseDate: Long
    ) {
        viewModelScope.launch {
            dao.updateExpense(
                expense.copy(
                    unitId = unitId,
                    amountKurus = amountKurus,
                    category = category,
                    description = description,
                    expenseDate = expenseDate,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch { dao.deleteExpense(expense.id) }
    }

    fun createExtraCharge(
        title: String,
        amountKurus: Long,
        dueDate: Long?,
        description: String,
        unitIds: List<Long>
    ) {
        val apartment = (apartmentState.value as? ApartmentState.Ready)?.apartment ?: return
        if (title.isBlank() || amountKurus <= 0 || unitIds.isEmpty()) return
        viewModelScope.launch {
            dao.createExtraCharge(
                apartmentId = apartment.id,
                title = title.trim(),
                amountKurus = amountKurus,
                dueDate = dueDate,
                description = description.trim(),
                unitIds = unitIds
            )
        }
    }

    fun setExtraChargePayment(itemId: Long, paidKurus: Long, paymentDate: Long) {
        viewModelScope.launch {
            dao.setExtraChargePayment(itemId, paidKurus, paymentDate)
        }
    }

    fun deleteExtraCharge(charge: ExtraChargeEntity) {
        viewModelScope.launch { dao.deleteExtraCharge(charge.id) }
    }

    fun createApartment(
        name: String,
        unitCount: Int,
        monthlyDuesKurus: Long,
        openingBalanceKurus: Long,
        onCreated: () -> Unit
    ) {
        viewModelScope.launch {
            val today = LocalDate.now()
            dao.createApartment(
                name = name.trim(),
                unitCount = unitCount,
                monthlyDuesKurus = monthlyDuesKurus,
                openingBalanceKurus = openingBalanceKurus,
                startYear = today.year,
                startMonth = today.monthValue
            )
            onCreated()
        }
    }


    fun updateApartmentInfo(name: String, openingBalanceKurus: Long) {
        val apartment = (apartmentState.value as? ApartmentState.Ready)?.apartment ?: return
        if (name.isBlank()) return
        viewModelScope.launch {
            dao.updateApartment(
                apartment.copy(
                    name = name.trim(),
                    openingBalanceKurus = openingBalanceKurus
                )
            )
        }
    }

    fun changeDuesRate(amountKurus: Long, startYear: Int, startMonth: Int) {
        val apartment = (apartmentState.value as? ApartmentState.Ready)?.apartment ?: return
        if (amountKurus <= 0 || startMonth !in 1..12) return
        viewModelScope.launch {
            dao.changeDuesRate(apartment.id, amountKurus, startYear, startMonth)
            dao.ensureMonthlyDues(apartment.id, startYear, startMonth)
        }
    }

    private fun monthBounds(date: LocalDate): Pair<Long, Long> {
        val zone = ZoneId.systemDefault()
        val start = date.withDayOfMonth(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val end = date.plusMonths(1).withDayOfMonth(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return start to end
    }
}
