package com.ridvanosma.aidat.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "apartments")
data class ApartmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val unitCount: Int,
    val openingBalanceKurus: Long = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "units",
    foreignKeys = [ForeignKey(
        entity = ApartmentEntity::class,
        parentColumns = ["id"],
        childColumns = ["apartmentId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("apartmentId")]
)
data class UnitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val apartmentId: Long,
    val unitNumber: Int,
    val unitName: String = "Daire $unitNumber",
    val ownerName: String = "",
    val tenantName: String = "",
    val phone: String = "",
    val note: String = "",
    val isActive: Boolean = true
)

@Entity(
    tableName = "dues_rates",
    foreignKeys = [ForeignKey(
        entity = ApartmentEntity::class,
        parentColumns = ["id"],
        childColumns = ["apartmentId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("apartmentId")]
)
data class DuesRateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val apartmentId: Long,
    val amountKurus: Long,
    val startYear: Int,
    val startMonth: Int,
    val endYear: Int? = null,
    val endMonth: Int? = null
)

@Entity(
    tableName = "monthly_dues",
    foreignKeys = [
        ForeignKey(entity = ApartmentEntity::class, parentColumns = ["id"], childColumns = ["apartmentId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = UnitEntity::class, parentColumns = ["id"], childColumns = ["unitId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("apartmentId"), Index("unitId"), Index(value = ["unitId", "year", "month"], unique = true)]
)
data class MonthlyDueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val apartmentId: Long,
    val unitId: Long,
    val year: Int,
    val month: Int,
    val amountKurus: Long,
    val paidKurus: Long = 0
)

enum class CollectionType { DUES, EXTRA_CHARGE, OTHER }

@Entity(
    tableName = "collections",
    foreignKeys = [
        ForeignKey(entity = ApartmentEntity::class, parentColumns = ["id"], childColumns = ["apartmentId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = UnitEntity::class, parentColumns = ["id"], childColumns = ["unitId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index("apartmentId"), Index("unitId")]
)
data class CollectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val apartmentId: Long,
    val unitId: Long? = null,
    val monthlyDueId: Long? = null,
    val extraChargeId: Long? = null,
    val amountKurus: Long,
    val paymentDate: Long,
    val type: CollectionType,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = ApartmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["apartmentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UnitEntity::class,
            parentColumns = ["id"],
            childColumns = ["unitId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("apartmentId"), Index("unitId")]
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val apartmentId: Long,
    val unitId: Long? = null,
    val amountKurus: Long,
    val category: String,
    val description: String,
    val expenseDate: Long,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "extra_charges",
    foreignKeys = [ForeignKey(entity = ApartmentEntity::class, parentColumns = ["id"], childColumns = ["apartmentId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("apartmentId")]
)
data class ExtraChargeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val apartmentId: Long,
    val title: String,
    val amountPerUnitKurus: Long,
    val dueDate: Long?,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "extra_charge_units",
    foreignKeys = [
        ForeignKey(entity = ExtraChargeEntity::class, parentColumns = ["id"], childColumns = ["extraChargeId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = UnitEntity::class, parentColumns = ["id"], childColumns = ["unitId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("extraChargeId"), Index("unitId"), Index(value = ["extraChargeId", "unitId"], unique = true)]
)
data class ExtraChargeUnitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val extraChargeId: Long,
    val unitId: Long,
    val amountKurus: Long,
    val paidKurus: Long = 0
)
