package com.ridvanosma.aidat.data.local;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AidatDatabase_Impl extends AidatDatabase {
  private volatile AidatDao _aidatDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(3) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `apartments` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `unitCount` INTEGER NOT NULL, `openingBalanceKurus` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `units` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `apartmentId` INTEGER NOT NULL, `unitNumber` INTEGER NOT NULL, `unitName` TEXT NOT NULL, `ownerName` TEXT NOT NULL, `tenantName` TEXT NOT NULL, `phone` TEXT NOT NULL, `note` TEXT NOT NULL, `isActive` INTEGER NOT NULL, FOREIGN KEY(`apartmentId`) REFERENCES `apartments`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_units_apartmentId` ON `units` (`apartmentId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `dues_rates` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `apartmentId` INTEGER NOT NULL, `amountKurus` INTEGER NOT NULL, `startYear` INTEGER NOT NULL, `startMonth` INTEGER NOT NULL, `endYear` INTEGER, `endMonth` INTEGER, FOREIGN KEY(`apartmentId`) REFERENCES `apartments`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_dues_rates_apartmentId` ON `dues_rates` (`apartmentId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `monthly_dues` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `apartmentId` INTEGER NOT NULL, `unitId` INTEGER NOT NULL, `year` INTEGER NOT NULL, `month` INTEGER NOT NULL, `amountKurus` INTEGER NOT NULL, `paidKurus` INTEGER NOT NULL, FOREIGN KEY(`apartmentId`) REFERENCES `apartments`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`unitId`) REFERENCES `units`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_monthly_dues_apartmentId` ON `monthly_dues` (`apartmentId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_monthly_dues_unitId` ON `monthly_dues` (`unitId`)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_monthly_dues_unitId_year_month` ON `monthly_dues` (`unitId`, `year`, `month`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `collections` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `apartmentId` INTEGER NOT NULL, `unitId` INTEGER, `monthlyDueId` INTEGER, `extraChargeId` INTEGER, `amountKurus` INTEGER NOT NULL, `paymentDate` INTEGER NOT NULL, `type` TEXT NOT NULL, `description` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, FOREIGN KEY(`apartmentId`) REFERENCES `apartments`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`unitId`) REFERENCES `units`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_collections_apartmentId` ON `collections` (`apartmentId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_collections_unitId` ON `collections` (`unitId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `expenses` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `apartmentId` INTEGER NOT NULL, `unitId` INTEGER, `amountKurus` INTEGER NOT NULL, `category` TEXT NOT NULL, `description` TEXT NOT NULL, `expenseDate` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, FOREIGN KEY(`apartmentId`) REFERENCES `apartments`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`unitId`) REFERENCES `units`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_expenses_apartmentId` ON `expenses` (`apartmentId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_expenses_unitId` ON `expenses` (`unitId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `extra_charges` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `apartmentId` INTEGER NOT NULL, `title` TEXT NOT NULL, `amountPerUnitKurus` INTEGER NOT NULL, `dueDate` INTEGER, `description` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, FOREIGN KEY(`apartmentId`) REFERENCES `apartments`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_extra_charges_apartmentId` ON `extra_charges` (`apartmentId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `extra_charge_units` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `extraChargeId` INTEGER NOT NULL, `unitId` INTEGER NOT NULL, `amountKurus` INTEGER NOT NULL, `paidKurus` INTEGER NOT NULL, FOREIGN KEY(`extraChargeId`) REFERENCES `extra_charges`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`unitId`) REFERENCES `units`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_extra_charge_units_extraChargeId` ON `extra_charge_units` (`extraChargeId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_extra_charge_units_unitId` ON `extra_charge_units` (`unitId`)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_extra_charge_units_extraChargeId_unitId` ON `extra_charge_units` (`extraChargeId`, `unitId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'fa7245f26dc1e46ec9199bb95b616f88')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `apartments`");
        db.execSQL("DROP TABLE IF EXISTS `units`");
        db.execSQL("DROP TABLE IF EXISTS `dues_rates`");
        db.execSQL("DROP TABLE IF EXISTS `monthly_dues`");
        db.execSQL("DROP TABLE IF EXISTS `collections`");
        db.execSQL("DROP TABLE IF EXISTS `expenses`");
        db.execSQL("DROP TABLE IF EXISTS `extra_charges`");
        db.execSQL("DROP TABLE IF EXISTS `extra_charge_units`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        db.execSQL("PRAGMA foreign_keys = ON");
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsApartments = new HashMap<String, TableInfo.Column>(5);
        _columnsApartments.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsApartments.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsApartments.put("unitCount", new TableInfo.Column("unitCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsApartments.put("openingBalanceKurus", new TableInfo.Column("openingBalanceKurus", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsApartments.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysApartments = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesApartments = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoApartments = new TableInfo("apartments", _columnsApartments, _foreignKeysApartments, _indicesApartments);
        final TableInfo _existingApartments = TableInfo.read(db, "apartments");
        if (!_infoApartments.equals(_existingApartments)) {
          return new RoomOpenHelper.ValidationResult(false, "apartments(com.ridvanosma.aidat.data.local.ApartmentEntity).\n"
                  + " Expected:\n" + _infoApartments + "\n"
                  + " Found:\n" + _existingApartments);
        }
        final HashMap<String, TableInfo.Column> _columnsUnits = new HashMap<String, TableInfo.Column>(9);
        _columnsUnits.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUnits.put("apartmentId", new TableInfo.Column("apartmentId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUnits.put("unitNumber", new TableInfo.Column("unitNumber", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUnits.put("unitName", new TableInfo.Column("unitName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUnits.put("ownerName", new TableInfo.Column("ownerName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUnits.put("tenantName", new TableInfo.Column("tenantName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUnits.put("phone", new TableInfo.Column("phone", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUnits.put("note", new TableInfo.Column("note", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUnits.put("isActive", new TableInfo.Column("isActive", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysUnits = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysUnits.add(new TableInfo.ForeignKey("apartments", "CASCADE", "NO ACTION", Arrays.asList("apartmentId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesUnits = new HashSet<TableInfo.Index>(1);
        _indicesUnits.add(new TableInfo.Index("index_units_apartmentId", false, Arrays.asList("apartmentId"), Arrays.asList("ASC")));
        final TableInfo _infoUnits = new TableInfo("units", _columnsUnits, _foreignKeysUnits, _indicesUnits);
        final TableInfo _existingUnits = TableInfo.read(db, "units");
        if (!_infoUnits.equals(_existingUnits)) {
          return new RoomOpenHelper.ValidationResult(false, "units(com.ridvanosma.aidat.data.local.UnitEntity).\n"
                  + " Expected:\n" + _infoUnits + "\n"
                  + " Found:\n" + _existingUnits);
        }
        final HashMap<String, TableInfo.Column> _columnsDuesRates = new HashMap<String, TableInfo.Column>(7);
        _columnsDuesRates.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDuesRates.put("apartmentId", new TableInfo.Column("apartmentId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDuesRates.put("amountKurus", new TableInfo.Column("amountKurus", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDuesRates.put("startYear", new TableInfo.Column("startYear", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDuesRates.put("startMonth", new TableInfo.Column("startMonth", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDuesRates.put("endYear", new TableInfo.Column("endYear", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDuesRates.put("endMonth", new TableInfo.Column("endMonth", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysDuesRates = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysDuesRates.add(new TableInfo.ForeignKey("apartments", "CASCADE", "NO ACTION", Arrays.asList("apartmentId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesDuesRates = new HashSet<TableInfo.Index>(1);
        _indicesDuesRates.add(new TableInfo.Index("index_dues_rates_apartmentId", false, Arrays.asList("apartmentId"), Arrays.asList("ASC")));
        final TableInfo _infoDuesRates = new TableInfo("dues_rates", _columnsDuesRates, _foreignKeysDuesRates, _indicesDuesRates);
        final TableInfo _existingDuesRates = TableInfo.read(db, "dues_rates");
        if (!_infoDuesRates.equals(_existingDuesRates)) {
          return new RoomOpenHelper.ValidationResult(false, "dues_rates(com.ridvanosma.aidat.data.local.DuesRateEntity).\n"
                  + " Expected:\n" + _infoDuesRates + "\n"
                  + " Found:\n" + _existingDuesRates);
        }
        final HashMap<String, TableInfo.Column> _columnsMonthlyDues = new HashMap<String, TableInfo.Column>(7);
        _columnsMonthlyDues.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonthlyDues.put("apartmentId", new TableInfo.Column("apartmentId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonthlyDues.put("unitId", new TableInfo.Column("unitId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonthlyDues.put("year", new TableInfo.Column("year", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonthlyDues.put("month", new TableInfo.Column("month", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonthlyDues.put("amountKurus", new TableInfo.Column("amountKurus", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonthlyDues.put("paidKurus", new TableInfo.Column("paidKurus", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMonthlyDues = new HashSet<TableInfo.ForeignKey>(2);
        _foreignKeysMonthlyDues.add(new TableInfo.ForeignKey("apartments", "CASCADE", "NO ACTION", Arrays.asList("apartmentId"), Arrays.asList("id")));
        _foreignKeysMonthlyDues.add(new TableInfo.ForeignKey("units", "CASCADE", "NO ACTION", Arrays.asList("unitId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesMonthlyDues = new HashSet<TableInfo.Index>(3);
        _indicesMonthlyDues.add(new TableInfo.Index("index_monthly_dues_apartmentId", false, Arrays.asList("apartmentId"), Arrays.asList("ASC")));
        _indicesMonthlyDues.add(new TableInfo.Index("index_monthly_dues_unitId", false, Arrays.asList("unitId"), Arrays.asList("ASC")));
        _indicesMonthlyDues.add(new TableInfo.Index("index_monthly_dues_unitId_year_month", true, Arrays.asList("unitId", "year", "month"), Arrays.asList("ASC", "ASC", "ASC")));
        final TableInfo _infoMonthlyDues = new TableInfo("monthly_dues", _columnsMonthlyDues, _foreignKeysMonthlyDues, _indicesMonthlyDues);
        final TableInfo _existingMonthlyDues = TableInfo.read(db, "monthly_dues");
        if (!_infoMonthlyDues.equals(_existingMonthlyDues)) {
          return new RoomOpenHelper.ValidationResult(false, "monthly_dues(com.ridvanosma.aidat.data.local.MonthlyDueEntity).\n"
                  + " Expected:\n" + _infoMonthlyDues + "\n"
                  + " Found:\n" + _existingMonthlyDues);
        }
        final HashMap<String, TableInfo.Column> _columnsCollections = new HashMap<String, TableInfo.Column>(11);
        _columnsCollections.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCollections.put("apartmentId", new TableInfo.Column("apartmentId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCollections.put("unitId", new TableInfo.Column("unitId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCollections.put("monthlyDueId", new TableInfo.Column("monthlyDueId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCollections.put("extraChargeId", new TableInfo.Column("extraChargeId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCollections.put("amountKurus", new TableInfo.Column("amountKurus", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCollections.put("paymentDate", new TableInfo.Column("paymentDate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCollections.put("type", new TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCollections.put("description", new TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCollections.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCollections.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCollections = new HashSet<TableInfo.ForeignKey>(2);
        _foreignKeysCollections.add(new TableInfo.ForeignKey("apartments", "CASCADE", "NO ACTION", Arrays.asList("apartmentId"), Arrays.asList("id")));
        _foreignKeysCollections.add(new TableInfo.ForeignKey("units", "SET NULL", "NO ACTION", Arrays.asList("unitId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesCollections = new HashSet<TableInfo.Index>(2);
        _indicesCollections.add(new TableInfo.Index("index_collections_apartmentId", false, Arrays.asList("apartmentId"), Arrays.asList("ASC")));
        _indicesCollections.add(new TableInfo.Index("index_collections_unitId", false, Arrays.asList("unitId"), Arrays.asList("ASC")));
        final TableInfo _infoCollections = new TableInfo("collections", _columnsCollections, _foreignKeysCollections, _indicesCollections);
        final TableInfo _existingCollections = TableInfo.read(db, "collections");
        if (!_infoCollections.equals(_existingCollections)) {
          return new RoomOpenHelper.ValidationResult(false, "collections(com.ridvanosma.aidat.data.local.CollectionEntity).\n"
                  + " Expected:\n" + _infoCollections + "\n"
                  + " Found:\n" + _existingCollections);
        }
        final HashMap<String, TableInfo.Column> _columnsExpenses = new HashMap<String, TableInfo.Column>(9);
        _columnsExpenses.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExpenses.put("apartmentId", new TableInfo.Column("apartmentId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExpenses.put("unitId", new TableInfo.Column("unitId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExpenses.put("amountKurus", new TableInfo.Column("amountKurus", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExpenses.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExpenses.put("description", new TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExpenses.put("expenseDate", new TableInfo.Column("expenseDate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExpenses.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExpenses.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysExpenses = new HashSet<TableInfo.ForeignKey>(2);
        _foreignKeysExpenses.add(new TableInfo.ForeignKey("apartments", "CASCADE", "NO ACTION", Arrays.asList("apartmentId"), Arrays.asList("id")));
        _foreignKeysExpenses.add(new TableInfo.ForeignKey("units", "SET NULL", "NO ACTION", Arrays.asList("unitId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesExpenses = new HashSet<TableInfo.Index>(2);
        _indicesExpenses.add(new TableInfo.Index("index_expenses_apartmentId", false, Arrays.asList("apartmentId"), Arrays.asList("ASC")));
        _indicesExpenses.add(new TableInfo.Index("index_expenses_unitId", false, Arrays.asList("unitId"), Arrays.asList("ASC")));
        final TableInfo _infoExpenses = new TableInfo("expenses", _columnsExpenses, _foreignKeysExpenses, _indicesExpenses);
        final TableInfo _existingExpenses = TableInfo.read(db, "expenses");
        if (!_infoExpenses.equals(_existingExpenses)) {
          return new RoomOpenHelper.ValidationResult(false, "expenses(com.ridvanosma.aidat.data.local.ExpenseEntity).\n"
                  + " Expected:\n" + _infoExpenses + "\n"
                  + " Found:\n" + _existingExpenses);
        }
        final HashMap<String, TableInfo.Column> _columnsExtraCharges = new HashMap<String, TableInfo.Column>(7);
        _columnsExtraCharges.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExtraCharges.put("apartmentId", new TableInfo.Column("apartmentId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExtraCharges.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExtraCharges.put("amountPerUnitKurus", new TableInfo.Column("amountPerUnitKurus", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExtraCharges.put("dueDate", new TableInfo.Column("dueDate", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExtraCharges.put("description", new TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExtraCharges.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysExtraCharges = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysExtraCharges.add(new TableInfo.ForeignKey("apartments", "CASCADE", "NO ACTION", Arrays.asList("apartmentId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesExtraCharges = new HashSet<TableInfo.Index>(1);
        _indicesExtraCharges.add(new TableInfo.Index("index_extra_charges_apartmentId", false, Arrays.asList("apartmentId"), Arrays.asList("ASC")));
        final TableInfo _infoExtraCharges = new TableInfo("extra_charges", _columnsExtraCharges, _foreignKeysExtraCharges, _indicesExtraCharges);
        final TableInfo _existingExtraCharges = TableInfo.read(db, "extra_charges");
        if (!_infoExtraCharges.equals(_existingExtraCharges)) {
          return new RoomOpenHelper.ValidationResult(false, "extra_charges(com.ridvanosma.aidat.data.local.ExtraChargeEntity).\n"
                  + " Expected:\n" + _infoExtraCharges + "\n"
                  + " Found:\n" + _existingExtraCharges);
        }
        final HashMap<String, TableInfo.Column> _columnsExtraChargeUnits = new HashMap<String, TableInfo.Column>(5);
        _columnsExtraChargeUnits.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExtraChargeUnits.put("extraChargeId", new TableInfo.Column("extraChargeId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExtraChargeUnits.put("unitId", new TableInfo.Column("unitId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExtraChargeUnits.put("amountKurus", new TableInfo.Column("amountKurus", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExtraChargeUnits.put("paidKurus", new TableInfo.Column("paidKurus", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysExtraChargeUnits = new HashSet<TableInfo.ForeignKey>(2);
        _foreignKeysExtraChargeUnits.add(new TableInfo.ForeignKey("extra_charges", "CASCADE", "NO ACTION", Arrays.asList("extraChargeId"), Arrays.asList("id")));
        _foreignKeysExtraChargeUnits.add(new TableInfo.ForeignKey("units", "CASCADE", "NO ACTION", Arrays.asList("unitId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesExtraChargeUnits = new HashSet<TableInfo.Index>(3);
        _indicesExtraChargeUnits.add(new TableInfo.Index("index_extra_charge_units_extraChargeId", false, Arrays.asList("extraChargeId"), Arrays.asList("ASC")));
        _indicesExtraChargeUnits.add(new TableInfo.Index("index_extra_charge_units_unitId", false, Arrays.asList("unitId"), Arrays.asList("ASC")));
        _indicesExtraChargeUnits.add(new TableInfo.Index("index_extra_charge_units_extraChargeId_unitId", true, Arrays.asList("extraChargeId", "unitId"), Arrays.asList("ASC", "ASC")));
        final TableInfo _infoExtraChargeUnits = new TableInfo("extra_charge_units", _columnsExtraChargeUnits, _foreignKeysExtraChargeUnits, _indicesExtraChargeUnits);
        final TableInfo _existingExtraChargeUnits = TableInfo.read(db, "extra_charge_units");
        if (!_infoExtraChargeUnits.equals(_existingExtraChargeUnits)) {
          return new RoomOpenHelper.ValidationResult(false, "extra_charge_units(com.ridvanosma.aidat.data.local.ExtraChargeUnitEntity).\n"
                  + " Expected:\n" + _infoExtraChargeUnits + "\n"
                  + " Found:\n" + _existingExtraChargeUnits);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "fa7245f26dc1e46ec9199bb95b616f88", "6aebfceb30d7f58f64930a929e6f56fc");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "apartments","units","dues_rates","monthly_dues","collections","expenses","extra_charges","extra_charge_units");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    final boolean _supportsDeferForeignKeys = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP;
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE");
      }
      super.beginTransaction();
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE");
      }
      _db.execSQL("DELETE FROM `apartments`");
      _db.execSQL("DELETE FROM `units`");
      _db.execSQL("DELETE FROM `dues_rates`");
      _db.execSQL("DELETE FROM `monthly_dues`");
      _db.execSQL("DELETE FROM `collections`");
      _db.execSQL("DELETE FROM `expenses`");
      _db.execSQL("DELETE FROM `extra_charges`");
      _db.execSQL("DELETE FROM `extra_charge_units`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE");
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(AidatDao.class, AidatDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public AidatDao aidatDao() {
    if (_aidatDao != null) {
      return _aidatDao;
    } else {
      synchronized(this) {
        if(_aidatDao == null) {
          _aidatDao = new AidatDao_Impl(this);
        }
        return _aidatDao;
      }
    }
  }
}
