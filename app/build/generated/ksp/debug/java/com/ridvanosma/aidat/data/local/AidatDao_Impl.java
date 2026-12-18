package com.ridvanosma.aidat.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomDatabaseKt;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AidatDao_Impl implements AidatDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ApartmentEntity> __insertionAdapterOfApartmentEntity;

  private final EntityInsertionAdapter<UnitEntity> __insertionAdapterOfUnitEntity;

  private final EntityInsertionAdapter<DuesRateEntity> __insertionAdapterOfDuesRateEntity;

  private final EntityInsertionAdapter<MonthlyDueEntity> __insertionAdapterOfMonthlyDueEntity;

  private final EntityInsertionAdapter<CollectionEntity> __insertionAdapterOfCollectionEntity;

  private final Converters __converters = new Converters();

  private final EntityInsertionAdapter<ExpenseEntity> __insertionAdapterOfExpenseEntity;

  private final EntityInsertionAdapter<ExtraChargeEntity> __insertionAdapterOfExtraChargeEntity;

  private final EntityInsertionAdapter<ExtraChargeUnitEntity> __insertionAdapterOfExtraChargeUnitEntity;

  private final EntityDeletionOrUpdateAdapter<CollectionEntity> __updateAdapterOfCollectionEntity;

  private final EntityDeletionOrUpdateAdapter<MonthlyDueEntity> __updateAdapterOfMonthlyDueEntity;

  private final EntityDeletionOrUpdateAdapter<UnitEntity> __updateAdapterOfUnitEntity;

  private final EntityDeletionOrUpdateAdapter<ExpenseEntity> __updateAdapterOfExpenseEntity;

  private final EntityDeletionOrUpdateAdapter<ExtraChargeUnitEntity> __updateAdapterOfExtraChargeUnitEntity;

  private final EntityDeletionOrUpdateAdapter<ApartmentEntity> __updateAdapterOfApartmentEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteCollectionById;

  private final SharedSQLiteStatement __preparedStmtOfResetExtraChargeUnitPayment;

  private final SharedSQLiteStatement __preparedStmtOfDeleteOrphanExtraChargeCollections;

  private final SharedSQLiteStatement __preparedStmtOfDeleteExpense;

  private final SharedSQLiteStatement __preparedStmtOfDeleteDuesCollections;

  private final SharedSQLiteStatement __preparedStmtOfDeleteExtraChargeCollection;

  private final SharedSQLiteStatement __preparedStmtOfDeleteCollectionsForExtraCharge;

  private final SharedSQLiteStatement __preparedStmtOfDeleteExtraChargeRow;

  private final SharedSQLiteStatement __preparedStmtOfCloseCurrentDuesRate;

  public AidatDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfApartmentEntity = new EntityInsertionAdapter<ApartmentEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `apartments` (`id`,`name`,`unitCount`,`openingBalanceKurus`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ApartmentEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindLong(3, entity.getUnitCount());
        statement.bindLong(4, entity.getOpeningBalanceKurus());
        statement.bindLong(5, entity.getCreatedAt());
      }
    };
    this.__insertionAdapterOfUnitEntity = new EntityInsertionAdapter<UnitEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `units` (`id`,`apartmentId`,`unitNumber`,`unitName`,`ownerName`,`tenantName`,`phone`,`note`,`isActive`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final UnitEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getApartmentId());
        statement.bindLong(3, entity.getUnitNumber());
        statement.bindString(4, entity.getUnitName());
        statement.bindString(5, entity.getOwnerName());
        statement.bindString(6, entity.getTenantName());
        statement.bindString(7, entity.getPhone());
        statement.bindString(8, entity.getNote());
        final int _tmp = entity.isActive() ? 1 : 0;
        statement.bindLong(9, _tmp);
      }
    };
    this.__insertionAdapterOfDuesRateEntity = new EntityInsertionAdapter<DuesRateEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `dues_rates` (`id`,`apartmentId`,`amountKurus`,`startYear`,`startMonth`,`endYear`,`endMonth`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DuesRateEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getApartmentId());
        statement.bindLong(3, entity.getAmountKurus());
        statement.bindLong(4, entity.getStartYear());
        statement.bindLong(5, entity.getStartMonth());
        if (entity.getEndYear() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getEndYear());
        }
        if (entity.getEndMonth() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getEndMonth());
        }
      }
    };
    this.__insertionAdapterOfMonthlyDueEntity = new EntityInsertionAdapter<MonthlyDueEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `monthly_dues` (`id`,`apartmentId`,`unitId`,`year`,`month`,`amountKurus`,`paidKurus`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MonthlyDueEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getApartmentId());
        statement.bindLong(3, entity.getUnitId());
        statement.bindLong(4, entity.getYear());
        statement.bindLong(5, entity.getMonth());
        statement.bindLong(6, entity.getAmountKurus());
        statement.bindLong(7, entity.getPaidKurus());
      }
    };
    this.__insertionAdapterOfCollectionEntity = new EntityInsertionAdapter<CollectionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `collections` (`id`,`apartmentId`,`unitId`,`monthlyDueId`,`extraChargeId`,`amountKurus`,`paymentDate`,`type`,`description`,`createdAt`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CollectionEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getApartmentId());
        if (entity.getUnitId() == null) {
          statement.bindNull(3);
        } else {
          statement.bindLong(3, entity.getUnitId());
        }
        if (entity.getMonthlyDueId() == null) {
          statement.bindNull(4);
        } else {
          statement.bindLong(4, entity.getMonthlyDueId());
        }
        if (entity.getExtraChargeId() == null) {
          statement.bindNull(5);
        } else {
          statement.bindLong(5, entity.getExtraChargeId());
        }
        statement.bindLong(6, entity.getAmountKurus());
        statement.bindLong(7, entity.getPaymentDate());
        final String _tmp = __converters.fromCollectionType(entity.getType());
        statement.bindString(8, _tmp);
        statement.bindString(9, entity.getDescription());
        statement.bindLong(10, entity.getCreatedAt());
        statement.bindLong(11, entity.getUpdatedAt());
      }
    };
    this.__insertionAdapterOfExpenseEntity = new EntityInsertionAdapter<ExpenseEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `expenses` (`id`,`apartmentId`,`unitId`,`amountKurus`,`category`,`description`,`expenseDate`,`createdAt`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ExpenseEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getApartmentId());
        if (entity.getUnitId() == null) {
          statement.bindNull(3);
        } else {
          statement.bindLong(3, entity.getUnitId());
        }
        statement.bindLong(4, entity.getAmountKurus());
        statement.bindString(5, entity.getCategory());
        statement.bindString(6, entity.getDescription());
        statement.bindLong(7, entity.getExpenseDate());
        statement.bindLong(8, entity.getCreatedAt());
        statement.bindLong(9, entity.getUpdatedAt());
      }
    };
    this.__insertionAdapterOfExtraChargeEntity = new EntityInsertionAdapter<ExtraChargeEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `extra_charges` (`id`,`apartmentId`,`title`,`amountPerUnitKurus`,`dueDate`,`description`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ExtraChargeEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getApartmentId());
        statement.bindString(3, entity.getTitle());
        statement.bindLong(4, entity.getAmountPerUnitKurus());
        if (entity.getDueDate() == null) {
          statement.bindNull(5);
        } else {
          statement.bindLong(5, entity.getDueDate());
        }
        statement.bindString(6, entity.getDescription());
        statement.bindLong(7, entity.getCreatedAt());
      }
    };
    this.__insertionAdapterOfExtraChargeUnitEntity = new EntityInsertionAdapter<ExtraChargeUnitEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `extra_charge_units` (`id`,`extraChargeId`,`unitId`,`amountKurus`,`paidKurus`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ExtraChargeUnitEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getExtraChargeId());
        statement.bindLong(3, entity.getUnitId());
        statement.bindLong(4, entity.getAmountKurus());
        statement.bindLong(5, entity.getPaidKurus());
      }
    };
    this.__updateAdapterOfCollectionEntity = new EntityDeletionOrUpdateAdapter<CollectionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `collections` SET `id` = ?,`apartmentId` = ?,`unitId` = ?,`monthlyDueId` = ?,`extraChargeId` = ?,`amountKurus` = ?,`paymentDate` = ?,`type` = ?,`description` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CollectionEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getApartmentId());
        if (entity.getUnitId() == null) {
          statement.bindNull(3);
        } else {
          statement.bindLong(3, entity.getUnitId());
        }
        if (entity.getMonthlyDueId() == null) {
          statement.bindNull(4);
        } else {
          statement.bindLong(4, entity.getMonthlyDueId());
        }
        if (entity.getExtraChargeId() == null) {
          statement.bindNull(5);
        } else {
          statement.bindLong(5, entity.getExtraChargeId());
        }
        statement.bindLong(6, entity.getAmountKurus());
        statement.bindLong(7, entity.getPaymentDate());
        final String _tmp = __converters.fromCollectionType(entity.getType());
        statement.bindString(8, _tmp);
        statement.bindString(9, entity.getDescription());
        statement.bindLong(10, entity.getCreatedAt());
        statement.bindLong(11, entity.getUpdatedAt());
        statement.bindLong(12, entity.getId());
      }
    };
    this.__updateAdapterOfMonthlyDueEntity = new EntityDeletionOrUpdateAdapter<MonthlyDueEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `monthly_dues` SET `id` = ?,`apartmentId` = ?,`unitId` = ?,`year` = ?,`month` = ?,`amountKurus` = ?,`paidKurus` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MonthlyDueEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getApartmentId());
        statement.bindLong(3, entity.getUnitId());
        statement.bindLong(4, entity.getYear());
        statement.bindLong(5, entity.getMonth());
        statement.bindLong(6, entity.getAmountKurus());
        statement.bindLong(7, entity.getPaidKurus());
        statement.bindLong(8, entity.getId());
      }
    };
    this.__updateAdapterOfUnitEntity = new EntityDeletionOrUpdateAdapter<UnitEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `units` SET `id` = ?,`apartmentId` = ?,`unitNumber` = ?,`unitName` = ?,`ownerName` = ?,`tenantName` = ?,`phone` = ?,`note` = ?,`isActive` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final UnitEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getApartmentId());
        statement.bindLong(3, entity.getUnitNumber());
        statement.bindString(4, entity.getUnitName());
        statement.bindString(5, entity.getOwnerName());
        statement.bindString(6, entity.getTenantName());
        statement.bindString(7, entity.getPhone());
        statement.bindString(8, entity.getNote());
        final int _tmp = entity.isActive() ? 1 : 0;
        statement.bindLong(9, _tmp);
        statement.bindLong(10, entity.getId());
      }
    };
    this.__updateAdapterOfExpenseEntity = new EntityDeletionOrUpdateAdapter<ExpenseEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `expenses` SET `id` = ?,`apartmentId` = ?,`unitId` = ?,`amountKurus` = ?,`category` = ?,`description` = ?,`expenseDate` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ExpenseEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getApartmentId());
        if (entity.getUnitId() == null) {
          statement.bindNull(3);
        } else {
          statement.bindLong(3, entity.getUnitId());
        }
        statement.bindLong(4, entity.getAmountKurus());
        statement.bindString(5, entity.getCategory());
        statement.bindString(6, entity.getDescription());
        statement.bindLong(7, entity.getExpenseDate());
        statement.bindLong(8, entity.getCreatedAt());
        statement.bindLong(9, entity.getUpdatedAt());
        statement.bindLong(10, entity.getId());
      }
    };
    this.__updateAdapterOfExtraChargeUnitEntity = new EntityDeletionOrUpdateAdapter<ExtraChargeUnitEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `extra_charge_units` SET `id` = ?,`extraChargeId` = ?,`unitId` = ?,`amountKurus` = ?,`paidKurus` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ExtraChargeUnitEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getExtraChargeId());
        statement.bindLong(3, entity.getUnitId());
        statement.bindLong(4, entity.getAmountKurus());
        statement.bindLong(5, entity.getPaidKurus());
        statement.bindLong(6, entity.getId());
      }
    };
    this.__updateAdapterOfApartmentEntity = new EntityDeletionOrUpdateAdapter<ApartmentEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `apartments` SET `id` = ?,`name` = ?,`unitCount` = ?,`openingBalanceKurus` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ApartmentEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindLong(3, entity.getUnitCount());
        statement.bindLong(4, entity.getOpeningBalanceKurus());
        statement.bindLong(5, entity.getCreatedAt());
        statement.bindLong(6, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteCollectionById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM collections WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfResetExtraChargeUnitPayment = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE extra_charge_units SET paidKurus = 0 WHERE extraChargeId = ? AND unitId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteOrphanExtraChargeCollections = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "\n"
                + "        DELETE FROM collections\n"
                + "        WHERE type = 'EXTRA_CHARGE'\n"
                + "          AND extraChargeId IS NOT NULL\n"
                + "          AND NOT EXISTS (\n"
                + "              SELECT 1 FROM extra_charges ec WHERE ec.id = collections.extraChargeId\n"
                + "          )\n"
                + "    ";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteExpense = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM expenses WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteDuesCollections = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM collections WHERE monthlyDueId = ? AND type = 'DUES'";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteExtraChargeCollection = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM collections WHERE extraChargeId = ? AND unitId = ? AND type = 'EXTRA_CHARGE'";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteCollectionsForExtraCharge = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM collections WHERE extraChargeId = ? AND type = 'EXTRA_CHARGE'";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteExtraChargeRow = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM extra_charges WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfCloseCurrentDuesRate = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE dues_rates SET endYear = ?, endMonth = ? WHERE apartmentId = ? AND endYear IS NULL AND endMonth IS NULL";
        return _query;
      }
    };
  }

  @Override
  public Object insertApartment(final ApartmentEntity apartment,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfApartmentEntity.insertAndReturnId(apartment);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertUnits(final List<UnitEntity> units,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfUnitEntity.insert(units);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertDuesRate(final DuesRateEntity rate,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfDuesRateEntity.insert(rate);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertMonthlyDues(final List<MonthlyDueEntity> dues,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfMonthlyDueEntity.insert(dues);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertCollection(final CollectionEntity collection,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfCollectionEntity.insertAndReturnId(collection);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertExpense(final ExpenseEntity expense,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfExpenseEntity.insertAndReturnId(expense);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertExtraCharge(final ExtraChargeEntity charge,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfExtraChargeEntity.insertAndReturnId(charge);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertExtraChargeUnits(final List<ExtraChargeUnitEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfExtraChargeUnitEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateCollection(final CollectionEntity collection,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfCollectionEntity.handle(collection);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateMonthlyDue(final MonthlyDueEntity due,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfMonthlyDueEntity.handle(due);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateUnit(final UnitEntity unit, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfUnitEntity.handle(unit);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateExpense(final ExpenseEntity expense,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfExpenseEntity.handle(expense);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateExtraChargeUnit(final ExtraChargeUnitEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfExtraChargeUnitEntity.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateApartment(final ApartmentEntity apartment,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfApartmentEntity.handle(apartment);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteCollectionSafely(final CollectionEntity collection,
      final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> AidatDao.DefaultImpls.deleteCollectionSafely(AidatDao_Impl.this, collection, __cont), $completion);
  }

  @Override
  public Object ensureMonthlyDues(final long apartmentId, final int year, final int month,
      final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> AidatDao.DefaultImpls.ensureMonthlyDues(AidatDao_Impl.this, apartmentId, year, month, __cont), $completion);
  }

  @Override
  public Object setDuePayment(final long apartmentId, final long unitId, final int year,
      final int month, final long paidAmountKurus, final long paymentDate,
      final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> AidatDao.DefaultImpls.setDuePayment(AidatDao_Impl.this, apartmentId, unitId, year, month, paidAmountKurus, paymentDate, __cont), $completion);
  }

  @Override
  public Object undoDuePayment(final long unitId, final int year, final int month,
      final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> AidatDao.DefaultImpls.undoDuePayment(AidatDao_Impl.this, unitId, year, month, __cont), $completion);
  }

  @Override
  public Object createApartment(final String name, final int unitCount, final long monthlyDuesKurus,
      final long openingBalanceKurus, final int startYear, final int startMonth,
      final Continuation<? super Long> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> AidatDao.DefaultImpls.createApartment(AidatDao_Impl.this, name, unitCount, monthlyDuesKurus, openingBalanceKurus, startYear, startMonth, __cont), $completion);
  }

  @Override
  public Object deleteExtraCharge(final long chargeId,
      final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> AidatDao.DefaultImpls.deleteExtraCharge(AidatDao_Impl.this, chargeId, __cont), $completion);
  }

  @Override
  public Object createExtraCharge(final long apartmentId, final String title,
      final long amountKurus, final Long dueDate, final String description,
      final List<Long> unitIds, final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> AidatDao.DefaultImpls.createExtraCharge(AidatDao_Impl.this, apartmentId, title, amountKurus, dueDate, description, unitIds, __cont), $completion);
  }

  @Override
  public Object setExtraChargePayment(final long itemId, final long paidKurus,
      final long paymentDate, final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> AidatDao.DefaultImpls.setExtraChargePayment(AidatDao_Impl.this, itemId, paidKurus, paymentDate, __cont), $completion);
  }

  @Override
  public Object changeDuesRate(final long apartmentId, final long amountKurus, final int startYear,
      final int startMonth, final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> AidatDao.DefaultImpls.changeDuesRate(AidatDao_Impl.this, apartmentId, amountKurus, startYear, startMonth, __cont), $completion);
  }

  @Override
  public Object deleteCollectionById(final long collectionId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteCollectionById.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, collectionId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteCollectionById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object resetExtraChargeUnitPayment(final long extraChargeId, final long unitId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfResetExtraChargeUnitPayment.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, extraChargeId);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, unitId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfResetExtraChargeUnitPayment.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteOrphanExtraChargeCollections(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteOrphanExtraChargeCollections.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteOrphanExtraChargeCollections.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteExpense(final long expenseId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteExpense.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, expenseId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteExpense.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteDuesCollections(final long monthlyDueId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteDuesCollections.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, monthlyDueId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteDuesCollections.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteExtraChargeCollection(final long extraChargeId, final long unitId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteExtraChargeCollection.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, extraChargeId);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, unitId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteExtraChargeCollection.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteCollectionsForExtraCharge(final long chargeId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteCollectionsForExtraCharge.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, chargeId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteCollectionsForExtraCharge.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteExtraChargeRow(final long chargeId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteExtraChargeRow.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, chargeId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteExtraChargeRow.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object closeCurrentDuesRate(final long apartmentId, final int endYear, final int endMonth,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfCloseCurrentDuesRate.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, endYear);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, endMonth);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, apartmentId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfCloseCurrentDuesRate.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ApartmentEntity>> observeApartments() {
    final String _sql = "SELECT * FROM apartments ORDER BY createdAt";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"apartments"}, new Callable<List<ApartmentEntity>>() {
      @Override
      @NonNull
      public List<ApartmentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfUnitCount = CursorUtil.getColumnIndexOrThrow(_cursor, "unitCount");
          final int _cursorIndexOfOpeningBalanceKurus = CursorUtil.getColumnIndexOrThrow(_cursor, "openingBalanceKurus");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<ApartmentEntity> _result = new ArrayList<ApartmentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ApartmentEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final int _tmpUnitCount;
            _tmpUnitCount = _cursor.getInt(_cursorIndexOfUnitCount);
            final long _tmpOpeningBalanceKurus;
            _tmpOpeningBalanceKurus = _cursor.getLong(_cursorIndexOfOpeningBalanceKurus);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new ApartmentEntity(_tmpId,_tmpName,_tmpUnitCount,_tmpOpeningBalanceKurus,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<ApartmentEntity> observeFirstApartment() {
    final String _sql = "SELECT * FROM apartments ORDER BY createdAt LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"apartments"}, new Callable<ApartmentEntity>() {
      @Override
      @Nullable
      public ApartmentEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfUnitCount = CursorUtil.getColumnIndexOrThrow(_cursor, "unitCount");
          final int _cursorIndexOfOpeningBalanceKurus = CursorUtil.getColumnIndexOrThrow(_cursor, "openingBalanceKurus");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final ApartmentEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final int _tmpUnitCount;
            _tmpUnitCount = _cursor.getInt(_cursorIndexOfUnitCount);
            final long _tmpOpeningBalanceKurus;
            _tmpOpeningBalanceKurus = _cursor.getLong(_cursorIndexOfOpeningBalanceKurus);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new ApartmentEntity(_tmpId,_tmpName,_tmpUnitCount,_tmpOpeningBalanceKurus,_tmpCreatedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<CollectionEntity>> observeCollections(final long apartmentId) {
    final String _sql = "SELECT * FROM collections WHERE apartmentId = ? ORDER BY paymentDate DESC, id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, apartmentId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"collections"}, new Callable<List<CollectionEntity>>() {
      @Override
      @NonNull
      public List<CollectionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfApartmentId = CursorUtil.getColumnIndexOrThrow(_cursor, "apartmentId");
          final int _cursorIndexOfUnitId = CursorUtil.getColumnIndexOrThrow(_cursor, "unitId");
          final int _cursorIndexOfMonthlyDueId = CursorUtil.getColumnIndexOrThrow(_cursor, "monthlyDueId");
          final int _cursorIndexOfExtraChargeId = CursorUtil.getColumnIndexOrThrow(_cursor, "extraChargeId");
          final int _cursorIndexOfAmountKurus = CursorUtil.getColumnIndexOrThrow(_cursor, "amountKurus");
          final int _cursorIndexOfPaymentDate = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentDate");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<CollectionEntity> _result = new ArrayList<CollectionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CollectionEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpApartmentId;
            _tmpApartmentId = _cursor.getLong(_cursorIndexOfApartmentId);
            final Long _tmpUnitId;
            if (_cursor.isNull(_cursorIndexOfUnitId)) {
              _tmpUnitId = null;
            } else {
              _tmpUnitId = _cursor.getLong(_cursorIndexOfUnitId);
            }
            final Long _tmpMonthlyDueId;
            if (_cursor.isNull(_cursorIndexOfMonthlyDueId)) {
              _tmpMonthlyDueId = null;
            } else {
              _tmpMonthlyDueId = _cursor.getLong(_cursorIndexOfMonthlyDueId);
            }
            final Long _tmpExtraChargeId;
            if (_cursor.isNull(_cursorIndexOfExtraChargeId)) {
              _tmpExtraChargeId = null;
            } else {
              _tmpExtraChargeId = _cursor.getLong(_cursorIndexOfExtraChargeId);
            }
            final long _tmpAmountKurus;
            _tmpAmountKurus = _cursor.getLong(_cursorIndexOfAmountKurus);
            final long _tmpPaymentDate;
            _tmpPaymentDate = _cursor.getLong(_cursorIndexOfPaymentDate);
            final CollectionType _tmpType;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfType);
            _tmpType = __converters.toCollectionType(_tmp);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new CollectionEntity(_tmpId,_tmpApartmentId,_tmpUnitId,_tmpMonthlyDueId,_tmpExtraChargeId,_tmpAmountKurus,_tmpPaymentDate,_tmpType,_tmpDescription,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<ExpenseEntity>> observeExpenses(final long apartmentId) {
    final String _sql = "SELECT * FROM expenses WHERE apartmentId = ? ORDER BY expenseDate DESC, id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, apartmentId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"expenses"}, new Callable<List<ExpenseEntity>>() {
      @Override
      @NonNull
      public List<ExpenseEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfApartmentId = CursorUtil.getColumnIndexOrThrow(_cursor, "apartmentId");
          final int _cursorIndexOfUnitId = CursorUtil.getColumnIndexOrThrow(_cursor, "unitId");
          final int _cursorIndexOfAmountKurus = CursorUtil.getColumnIndexOrThrow(_cursor, "amountKurus");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfExpenseDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expenseDate");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<ExpenseEntity> _result = new ArrayList<ExpenseEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ExpenseEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpApartmentId;
            _tmpApartmentId = _cursor.getLong(_cursorIndexOfApartmentId);
            final Long _tmpUnitId;
            if (_cursor.isNull(_cursorIndexOfUnitId)) {
              _tmpUnitId = null;
            } else {
              _tmpUnitId = _cursor.getLong(_cursorIndexOfUnitId);
            }
            final long _tmpAmountKurus;
            _tmpAmountKurus = _cursor.getLong(_cursorIndexOfAmountKurus);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final long _tmpExpenseDate;
            _tmpExpenseDate = _cursor.getLong(_cursorIndexOfExpenseDate);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new ExpenseEntity(_tmpId,_tmpApartmentId,_tmpUnitId,_tmpAmountKurus,_tmpCategory,_tmpDescription,_tmpExpenseDate,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<Long> observeTotalCollections(final long apartmentId) {
    final String _sql = "SELECT COALESCE(SUM(amountKurus), 0) FROM collections WHERE apartmentId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, apartmentId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"collections"}, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Long _result;
          if (_cursor.moveToFirst()) {
            final long _tmp;
            _tmp = _cursor.getLong(0);
            _result = _tmp;
          } else {
            _result = 0L;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<Long> observeTotalExpenses(final long apartmentId) {
    final String _sql = "SELECT COALESCE(SUM(amountKurus), 0) FROM expenses WHERE apartmentId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, apartmentId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"expenses"}, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Long _result;
          if (_cursor.moveToFirst()) {
            final long _tmp;
            _tmp = _cursor.getLong(0);
            _result = _tmp;
          } else {
            _result = 0L;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<Long> observeCollectionsForPeriod(final long apartmentId, final long startMillis,
      final long endMillis) {
    final String _sql = "\n"
            + "        SELECT COALESCE(SUM(amountKurus), 0)\n"
            + "        FROM collections\n"
            + "        WHERE apartmentId = ?\n"
            + "          AND paymentDate >= ?\n"
            + "          AND paymentDate < ?\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 3);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, apartmentId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, startMillis);
    _argIndex = 3;
    _statement.bindLong(_argIndex, endMillis);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"collections"}, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Long _result;
          if (_cursor.moveToFirst()) {
            final long _tmp;
            _tmp = _cursor.getLong(0);
            _result = _tmp;
          } else {
            _result = 0L;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<Long> observeExpensesForPeriod(final long apartmentId, final long startMillis,
      final long endMillis) {
    final String _sql = "\n"
            + "        SELECT COALESCE(SUM(amountKurus), 0)\n"
            + "        FROM expenses\n"
            + "        WHERE apartmentId = ?\n"
            + "          AND expenseDate >= ?\n"
            + "          AND expenseDate < ?\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 3);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, apartmentId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, startMillis);
    _argIndex = 3;
    _statement.bindLong(_argIndex, endMillis);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"expenses"}, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Long _result;
          if (_cursor.moveToFirst()) {
            final long _tmp;
            _tmp = _cursor.getLong(0);
            _result = _tmp;
          } else {
            _result = 0L;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<UnitEntity>> observeUnits(final long apartmentId) {
    final String _sql = "SELECT * FROM units WHERE apartmentId = ? AND isActive = 1 ORDER BY unitNumber";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, apartmentId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"units"}, new Callable<List<UnitEntity>>() {
      @Override
      @NonNull
      public List<UnitEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfApartmentId = CursorUtil.getColumnIndexOrThrow(_cursor, "apartmentId");
          final int _cursorIndexOfUnitNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "unitNumber");
          final int _cursorIndexOfUnitName = CursorUtil.getColumnIndexOrThrow(_cursor, "unitName");
          final int _cursorIndexOfOwnerName = CursorUtil.getColumnIndexOrThrow(_cursor, "ownerName");
          final int _cursorIndexOfTenantName = CursorUtil.getColumnIndexOrThrow(_cursor, "tenantName");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final List<UnitEntity> _result = new ArrayList<UnitEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final UnitEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpApartmentId;
            _tmpApartmentId = _cursor.getLong(_cursorIndexOfApartmentId);
            final int _tmpUnitNumber;
            _tmpUnitNumber = _cursor.getInt(_cursorIndexOfUnitNumber);
            final String _tmpUnitName;
            _tmpUnitName = _cursor.getString(_cursorIndexOfUnitName);
            final String _tmpOwnerName;
            _tmpOwnerName = _cursor.getString(_cursorIndexOfOwnerName);
            final String _tmpTenantName;
            _tmpTenantName = _cursor.getString(_cursorIndexOfTenantName);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            _item = new UnitEntity(_tmpId,_tmpApartmentId,_tmpUnitNumber,_tmpUnitName,_tmpOwnerName,_tmpTenantName,_tmpPhone,_tmpNote,_tmpIsActive);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<MonthlyDueEntity>> observeAllMonthlyDues(final long apartmentId) {
    final String _sql = "SELECT * FROM monthly_dues WHERE apartmentId = ? ORDER BY year DESC, month DESC, unitId";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, apartmentId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"monthly_dues"}, new Callable<List<MonthlyDueEntity>>() {
      @Override
      @NonNull
      public List<MonthlyDueEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfApartmentId = CursorUtil.getColumnIndexOrThrow(_cursor, "apartmentId");
          final int _cursorIndexOfUnitId = CursorUtil.getColumnIndexOrThrow(_cursor, "unitId");
          final int _cursorIndexOfYear = CursorUtil.getColumnIndexOrThrow(_cursor, "year");
          final int _cursorIndexOfMonth = CursorUtil.getColumnIndexOrThrow(_cursor, "month");
          final int _cursorIndexOfAmountKurus = CursorUtil.getColumnIndexOrThrow(_cursor, "amountKurus");
          final int _cursorIndexOfPaidKurus = CursorUtil.getColumnIndexOrThrow(_cursor, "paidKurus");
          final List<MonthlyDueEntity> _result = new ArrayList<MonthlyDueEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MonthlyDueEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpApartmentId;
            _tmpApartmentId = _cursor.getLong(_cursorIndexOfApartmentId);
            final long _tmpUnitId;
            _tmpUnitId = _cursor.getLong(_cursorIndexOfUnitId);
            final int _tmpYear;
            _tmpYear = _cursor.getInt(_cursorIndexOfYear);
            final int _tmpMonth;
            _tmpMonth = _cursor.getInt(_cursorIndexOfMonth);
            final long _tmpAmountKurus;
            _tmpAmountKurus = _cursor.getLong(_cursorIndexOfAmountKurus);
            final long _tmpPaidKurus;
            _tmpPaidKurus = _cursor.getLong(_cursorIndexOfPaidKurus);
            _item = new MonthlyDueEntity(_tmpId,_tmpApartmentId,_tmpUnitId,_tmpYear,_tmpMonth,_tmpAmountKurus,_tmpPaidKurus);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getActiveUnits(final long apartmentId,
      final Continuation<? super List<UnitEntity>> $completion) {
    final String _sql = "SELECT * FROM units WHERE apartmentId = ? AND isActive = 1 ORDER BY unitNumber";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, apartmentId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<UnitEntity>>() {
      @Override
      @NonNull
      public List<UnitEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfApartmentId = CursorUtil.getColumnIndexOrThrow(_cursor, "apartmentId");
          final int _cursorIndexOfUnitNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "unitNumber");
          final int _cursorIndexOfUnitName = CursorUtil.getColumnIndexOrThrow(_cursor, "unitName");
          final int _cursorIndexOfOwnerName = CursorUtil.getColumnIndexOrThrow(_cursor, "ownerName");
          final int _cursorIndexOfTenantName = CursorUtil.getColumnIndexOrThrow(_cursor, "tenantName");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final List<UnitEntity> _result = new ArrayList<UnitEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final UnitEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpApartmentId;
            _tmpApartmentId = _cursor.getLong(_cursorIndexOfApartmentId);
            final int _tmpUnitNumber;
            _tmpUnitNumber = _cursor.getInt(_cursorIndexOfUnitNumber);
            final String _tmpUnitName;
            _tmpUnitName = _cursor.getString(_cursorIndexOfUnitName);
            final String _tmpOwnerName;
            _tmpOwnerName = _cursor.getString(_cursorIndexOfOwnerName);
            final String _tmpTenantName;
            _tmpTenantName = _cursor.getString(_cursorIndexOfTenantName);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            _item = new UnitEntity(_tmpId,_tmpApartmentId,_tmpUnitNumber,_tmpUnitName,_tmpOwnerName,_tmpTenantName,_tmpPhone,_tmpNote,_tmpIsActive);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<MonthlyDueEntity>> observeMonthlyDues(final long apartmentId, final int year,
      final int month) {
    final String _sql = "\n"
            + "        SELECT * FROM monthly_dues\n"
            + "        WHERE apartmentId = ? AND year = ? AND month = ?\n"
            + "        ORDER BY unitId\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 3);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, apartmentId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, year);
    _argIndex = 3;
    _statement.bindLong(_argIndex, month);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"monthly_dues"}, new Callable<List<MonthlyDueEntity>>() {
      @Override
      @NonNull
      public List<MonthlyDueEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfApartmentId = CursorUtil.getColumnIndexOrThrow(_cursor, "apartmentId");
          final int _cursorIndexOfUnitId = CursorUtil.getColumnIndexOrThrow(_cursor, "unitId");
          final int _cursorIndexOfYear = CursorUtil.getColumnIndexOrThrow(_cursor, "year");
          final int _cursorIndexOfMonth = CursorUtil.getColumnIndexOrThrow(_cursor, "month");
          final int _cursorIndexOfAmountKurus = CursorUtil.getColumnIndexOrThrow(_cursor, "amountKurus");
          final int _cursorIndexOfPaidKurus = CursorUtil.getColumnIndexOrThrow(_cursor, "paidKurus");
          final List<MonthlyDueEntity> _result = new ArrayList<MonthlyDueEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MonthlyDueEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpApartmentId;
            _tmpApartmentId = _cursor.getLong(_cursorIndexOfApartmentId);
            final long _tmpUnitId;
            _tmpUnitId = _cursor.getLong(_cursorIndexOfUnitId);
            final int _tmpYear;
            _tmpYear = _cursor.getInt(_cursorIndexOfYear);
            final int _tmpMonth;
            _tmpMonth = _cursor.getInt(_cursorIndexOfMonth);
            final long _tmpAmountKurus;
            _tmpAmountKurus = _cursor.getLong(_cursorIndexOfAmountKurus);
            final long _tmpPaidKurus;
            _tmpPaidKurus = _cursor.getLong(_cursorIndexOfPaidKurus);
            _item = new MonthlyDueEntity(_tmpId,_tmpApartmentId,_tmpUnitId,_tmpYear,_tmpMonth,_tmpAmountKurus,_tmpPaidKurus);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getMonthlyDue(final long unitId, final int year, final int month,
      final Continuation<? super MonthlyDueEntity> $completion) {
    final String _sql = "\n"
            + "        SELECT * FROM monthly_dues\n"
            + "        WHERE unitId = ? AND year = ? AND month = ?\n"
            + "        LIMIT 1\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 3);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, unitId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, year);
    _argIndex = 3;
    _statement.bindLong(_argIndex, month);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<MonthlyDueEntity>() {
      @Override
      @Nullable
      public MonthlyDueEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfApartmentId = CursorUtil.getColumnIndexOrThrow(_cursor, "apartmentId");
          final int _cursorIndexOfUnitId = CursorUtil.getColumnIndexOrThrow(_cursor, "unitId");
          final int _cursorIndexOfYear = CursorUtil.getColumnIndexOrThrow(_cursor, "year");
          final int _cursorIndexOfMonth = CursorUtil.getColumnIndexOrThrow(_cursor, "month");
          final int _cursorIndexOfAmountKurus = CursorUtil.getColumnIndexOrThrow(_cursor, "amountKurus");
          final int _cursorIndexOfPaidKurus = CursorUtil.getColumnIndexOrThrow(_cursor, "paidKurus");
          final MonthlyDueEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpApartmentId;
            _tmpApartmentId = _cursor.getLong(_cursorIndexOfApartmentId);
            final long _tmpUnitId;
            _tmpUnitId = _cursor.getLong(_cursorIndexOfUnitId);
            final int _tmpYear;
            _tmpYear = _cursor.getInt(_cursorIndexOfYear);
            final int _tmpMonth;
            _tmpMonth = _cursor.getInt(_cursorIndexOfMonth);
            final long _tmpAmountKurus;
            _tmpAmountKurus = _cursor.getLong(_cursorIndexOfAmountKurus);
            final long _tmpPaidKurus;
            _tmpPaidKurus = _cursor.getLong(_cursorIndexOfPaidKurus);
            _result = new MonthlyDueEntity(_tmpId,_tmpApartmentId,_tmpUnitId,_tmpYear,_tmpMonth,_tmpAmountKurus,_tmpPaidKurus);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<Long> observeDuesRate(final long apartmentId, final int year, final int month) {
    final String _sql = "\n"
            + "        SELECT amountKurus FROM dues_rates\n"
            + "        WHERE apartmentId = ?\n"
            + "          AND (startYear < ? OR (startYear = ? AND startMonth <= ?))\n"
            + "          AND (\n"
            + "              endYear IS NULL OR\n"
            + "              endYear > ? OR\n"
            + "              (endYear = ? AND endMonth >= ?)\n"
            + "          )\n"
            + "        ORDER BY startYear DESC, startMonth DESC\n"
            + "        LIMIT 1\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 7);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, apartmentId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, year);
    _argIndex = 3;
    _statement.bindLong(_argIndex, year);
    _argIndex = 4;
    _statement.bindLong(_argIndex, month);
    _argIndex = 5;
    _statement.bindLong(_argIndex, year);
    _argIndex = 6;
    _statement.bindLong(_argIndex, year);
    _argIndex = 7;
    _statement.bindLong(_argIndex, month);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"dues_rates"}, new Callable<Long>() {
      @Override
      @Nullable
      public Long call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Long _result;
          if (_cursor.moveToFirst()) {
            if (_cursor.isNull(0)) {
              _result = null;
            } else {
              _result = _cursor.getLong(0);
            }
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getDuesRate(final long apartmentId, final int year, final int month,
      final Continuation<? super Long> $completion) {
    final String _sql = "\n"
            + "        SELECT amountKurus FROM dues_rates\n"
            + "        WHERE apartmentId = ?\n"
            + "          AND (startYear < ? OR (startYear = ? AND startMonth <= ?))\n"
            + "          AND (\n"
            + "              endYear IS NULL OR\n"
            + "              endYear > ? OR\n"
            + "              (endYear = ? AND endMonth >= ?)\n"
            + "          )\n"
            + "        ORDER BY startYear DESC, startMonth DESC\n"
            + "        LIMIT 1\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 7);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, apartmentId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, year);
    _argIndex = 3;
    _statement.bindLong(_argIndex, year);
    _argIndex = 4;
    _statement.bindLong(_argIndex, month);
    _argIndex = 5;
    _statement.bindLong(_argIndex, year);
    _argIndex = 6;
    _statement.bindLong(_argIndex, year);
    _argIndex = 7;
    _statement.bindLong(_argIndex, month);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Long>() {
      @Override
      @Nullable
      public Long call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Long _result;
          if (_cursor.moveToFirst()) {
            if (_cursor.isNull(0)) {
              _result = null;
            } else {
              _result = _cursor.getLong(0);
            }
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ExtraChargeEntity>> observeExtraCharges(final long apartmentId) {
    final String _sql = "SELECT * FROM extra_charges WHERE apartmentId = ? ORDER BY createdAt DESC, id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, apartmentId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"extra_charges"}, new Callable<List<ExtraChargeEntity>>() {
      @Override
      @NonNull
      public List<ExtraChargeEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfApartmentId = CursorUtil.getColumnIndexOrThrow(_cursor, "apartmentId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfAmountPerUnitKurus = CursorUtil.getColumnIndexOrThrow(_cursor, "amountPerUnitKurus");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<ExtraChargeEntity> _result = new ArrayList<ExtraChargeEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ExtraChargeEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpApartmentId;
            _tmpApartmentId = _cursor.getLong(_cursorIndexOfApartmentId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final long _tmpAmountPerUnitKurus;
            _tmpAmountPerUnitKurus = _cursor.getLong(_cursorIndexOfAmountPerUnitKurus);
            final Long _tmpDueDate;
            if (_cursor.isNull(_cursorIndexOfDueDate)) {
              _tmpDueDate = null;
            } else {
              _tmpDueDate = _cursor.getLong(_cursorIndexOfDueDate);
            }
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new ExtraChargeEntity(_tmpId,_tmpApartmentId,_tmpTitle,_tmpAmountPerUnitKurus,_tmpDueDate,_tmpDescription,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<ExtraChargeUnitEntity>> observeExtraChargeUnits(final long apartmentId) {
    final String _sql = "SELECT * FROM extra_charge_units WHERE extraChargeId IN (SELECT id FROM extra_charges WHERE apartmentId = ?)";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, apartmentId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"extra_charge_units",
        "extra_charges"}, new Callable<List<ExtraChargeUnitEntity>>() {
      @Override
      @NonNull
      public List<ExtraChargeUnitEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfExtraChargeId = CursorUtil.getColumnIndexOrThrow(_cursor, "extraChargeId");
          final int _cursorIndexOfUnitId = CursorUtil.getColumnIndexOrThrow(_cursor, "unitId");
          final int _cursorIndexOfAmountKurus = CursorUtil.getColumnIndexOrThrow(_cursor, "amountKurus");
          final int _cursorIndexOfPaidKurus = CursorUtil.getColumnIndexOrThrow(_cursor, "paidKurus");
          final List<ExtraChargeUnitEntity> _result = new ArrayList<ExtraChargeUnitEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ExtraChargeUnitEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpExtraChargeId;
            _tmpExtraChargeId = _cursor.getLong(_cursorIndexOfExtraChargeId);
            final long _tmpUnitId;
            _tmpUnitId = _cursor.getLong(_cursorIndexOfUnitId);
            final long _tmpAmountKurus;
            _tmpAmountKurus = _cursor.getLong(_cursorIndexOfAmountKurus);
            final long _tmpPaidKurus;
            _tmpPaidKurus = _cursor.getLong(_cursorIndexOfPaidKurus);
            _item = new ExtraChargeUnitEntity(_tmpId,_tmpExtraChargeId,_tmpUnitId,_tmpAmountKurus,_tmpPaidKurus);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getExtraChargeUnit(final long itemId,
      final Continuation<? super ExtraChargeUnitEntity> $completion) {
    final String _sql = "SELECT * FROM extra_charge_units WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, itemId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ExtraChargeUnitEntity>() {
      @Override
      @Nullable
      public ExtraChargeUnitEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfExtraChargeId = CursorUtil.getColumnIndexOrThrow(_cursor, "extraChargeId");
          final int _cursorIndexOfUnitId = CursorUtil.getColumnIndexOrThrow(_cursor, "unitId");
          final int _cursorIndexOfAmountKurus = CursorUtil.getColumnIndexOrThrow(_cursor, "amountKurus");
          final int _cursorIndexOfPaidKurus = CursorUtil.getColumnIndexOrThrow(_cursor, "paidKurus");
          final ExtraChargeUnitEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpExtraChargeId;
            _tmpExtraChargeId = _cursor.getLong(_cursorIndexOfExtraChargeId);
            final long _tmpUnitId;
            _tmpUnitId = _cursor.getLong(_cursorIndexOfUnitId);
            final long _tmpAmountKurus;
            _tmpAmountKurus = _cursor.getLong(_cursorIndexOfAmountKurus);
            final long _tmpPaidKurus;
            _tmpPaidKurus = _cursor.getLong(_cursorIndexOfPaidKurus);
            _result = new ExtraChargeUnitEntity(_tmpId,_tmpExtraChargeId,_tmpUnitId,_tmpAmountKurus,_tmpPaidKurus);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getApartmentIdForExtraCharge(final long chargeId,
      final Continuation<? super Long> $completion) {
    final String _sql = "SELECT apartmentId FROM extra_charges WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, chargeId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Long>() {
      @Override
      @Nullable
      public Long call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Long _result;
          if (_cursor.moveToFirst()) {
            if (_cursor.isNull(0)) {
              _result = null;
            } else {
              _result = _cursor.getLong(0);
            }
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getExtraChargeTitle(final long chargeId,
      final Continuation<? super String> $completion) {
    final String _sql = "SELECT title FROM extra_charges WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, chargeId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<String>() {
      @Override
      @Nullable
      public String call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final String _result;
          if (_cursor.moveToFirst()) {
            if (_cursor.isNull(0)) {
              _result = null;
            } else {
              _result = _cursor.getString(0);
            }
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
