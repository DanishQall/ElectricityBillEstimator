package com.example.electricitybillestimator;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseHelper.java
 * Manages the local SQLite database for storing electricity bill records.
 *
 * TABLE: bills
 * ┌────────────────┬─────────┬──────────────────────────────────────┐
 * │ Column         │ Type    │ Description                          │
 * ├────────────────┼─────────┼──────────────────────────────────────┤
 * │ _id            │ INTEGER │ Auto-increment primary key           │
 * │ month          │ TEXT    │ Month name e.g. "January"            │
 * │ units          │ REAL    │ kWh used                             │
 * │ total_charges  │ REAL    │ Calculated charges before rebate     │
 * │ rebate         │ REAL    │ Rebate percentage (0–5)              │
 * │ final_cost     │ REAL    │ Final cost after rebate deduction    │
 * └────────────────┴─────────┴──────────────────────────────────────┘
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // ── Database constants ────────────────────────────────────────────────────
    private static final String DATABASE_NAME    = "electricity_bills.db";
    private static final int    DATABASE_VERSION = 1;

    // ── Table & column constants ──────────────────────────────────────────────
    public static final String TABLE_BILLS         = "bills";
    public static final String COLUMN_ID           = "_id";
    public static final String COLUMN_MONTH        = "month";
    public static final String COLUMN_UNITS        = "units";
    public static final String COLUMN_TOTAL_CHARGES= "total_charges";
    public static final String COLUMN_REBATE       = "rebate";
    public static final String COLUMN_FINAL_COST   = "final_cost";

    // ── SQL statement to create the table ─────────────────────────────────────
    private static final String SQL_CREATE_TABLE =
            "CREATE TABLE " + TABLE_BILLS + " (" +
                    COLUMN_ID            + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_MONTH         + " TEXT NOT NULL, "                     +
                    COLUMN_UNITS         + " REAL NOT NULL, "                     +
                    COLUMN_TOTAL_CHARGES + " REAL NOT NULL, "                     +
                    COLUMN_REBATE        + " REAL NOT NULL, "                     +
                    COLUMN_FINAL_COST    + " REAL NOT NULL"                       +
                    ")";

    // ── Constructor ───────────────────────────────────────────────────────────
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // ── onCreate: called once when the database is first created ──────────────
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_TABLE);
    }

    // ── onUpgrade: called when DATABASE_VERSION is bumped ─────────────────────
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Simple strategy: drop and recreate the table
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  CREATE – insert a new bill record
    // ═════════════════════════════════════════════════════════════════════════
    /**
     * Inserts a new BillRecord into the database.
     * @param record BillRecord to insert (id field is ignored)
     * @return the row id of the newly inserted record, or -1 on error
     */
    public long insertBill(BillRecord record) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_MONTH,         record.getMonth());
        values.put(COLUMN_UNITS,         record.getUnits());
        values.put(COLUMN_TOTAL_CHARGES, record.getTotalCharges());
        values.put(COLUMN_REBATE,        record.getRebate());
        values.put(COLUMN_FINAL_COST,    record.getFinalCost());

        long newRowId = db.insert(TABLE_BILLS, null, values);
        db.close();
        return newRowId;
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  READ – fetch all records (newest first)
    // ═════════════════════════════════════════════════════════════════════════
    /**
     * Returns all bill records ordered by id descending (newest at top).
     */
    public List<BillRecord> getAllBills() {
        List<BillRecord> billList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Query all rows, newest first
        Cursor cursor = db.query(
                TABLE_BILLS,
                null,          // all columns
                null,          // no WHERE
                null,          // no WHERE args
                null,          // no GROUP BY
                null,          // no HAVING
                COLUMN_ID + " DESC"  // ORDER BY id DESC
        );

        // Iterate through all rows and add to list
        if (cursor.moveToFirst()) {
            do {
                BillRecord record = cursorToRecord(cursor);
                billList.add(record);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return billList;
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  READ – fetch a single record by id
    // ═════════════════════════════════════════════════════════════════════════
    /**
     * Returns a single BillRecord by its primary key, or null if not found.
     */
    public BillRecord getBillById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_BILLS,
                null,
                COLUMN_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null
        );

        BillRecord record = null;
        if (cursor.moveToFirst()) {
            record = cursorToRecord(cursor);
        }

        cursor.close();
        db.close();
        return record;
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  UPDATE – update an existing record
    // ═════════════════════════════════════════════════════════════════════════
    /**
     * Updates the bill record that has the same id as the given BillRecord.
     * @return number of rows affected (should be 1 on success)
     */
    public int updateBill(BillRecord record) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_MONTH,         record.getMonth());
        values.put(COLUMN_UNITS,         record.getUnits());
        values.put(COLUMN_TOTAL_CHARGES, record.getTotalCharges());
        values.put(COLUMN_REBATE,        record.getRebate());
        values.put(COLUMN_FINAL_COST,    record.getFinalCost());

        int rowsAffected = db.update(
                TABLE_BILLS,
                values,
                COLUMN_ID + "=?",
                new String[]{String.valueOf(record.getId())}
        );

        db.close();
        return rowsAffected;
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  DELETE – remove a record by id
    // ═════════════════════════════════════════════════════════════════════════
    /**
     * Deletes the bill record with the given id.
     * @return number of rows deleted (should be 1 on success)
     */
    public int deleteBill(int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        int rowsDeleted = db.delete(
                TABLE_BILLS,
                COLUMN_ID + "=?",
                new String[]{String.valueOf(id)}
        );

        db.close();
        return rowsDeleted;
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  Helper – convert a Cursor row into a BillRecord object
    // ═════════════════════════════════════════════════════════════════════════
    private BillRecord cursorToRecord(Cursor cursor) {
        int    id           = cursor.getInt   (cursor.getColumnIndexOrThrow(COLUMN_ID));
        String month        = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MONTH));
        double units        = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_UNITS));
        double totalCharges = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TOTAL_CHARGES));
        double rebate       = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_REBATE));
        double finalCost    = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_FINAL_COST));

        return new BillRecord(id, month, units, totalCharges, rebate, finalCost);
    }
}
