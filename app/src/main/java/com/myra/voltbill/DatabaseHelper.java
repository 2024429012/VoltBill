package com.myra.voltbill;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "VoltBill.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_BILLS = "bills";

    private static final String COL_ID = "id";
    private static final String COL_MONTH = "month";
    private static final String COL_UNITS = "units";
    private static final String COL_TOTAL = "total_charges";
    private static final String COL_REBATE_PERCENTAGE = "rebate_percentage";
    private static final String COL_REBATE_AMOUNT = "rebate_amount";
    private static final String COL_FINAL_COST = "final_cost";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_BILLS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MONTH + " TEXT, " +
                COL_UNITS + " INTEGER, " +
                COL_TOTAL + " REAL, " +
                COL_REBATE_PERCENTAGE + " REAL, " +
                COL_REBATE_AMOUNT + " REAL, " +
                COL_FINAL_COST + " REAL)";

        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // No database changes required for version 1.
    }

    // Insert a new bill
    public long insertBill(
            String month,
            int units,
            double totalCharges,
            double rebatePercentage,
            double rebateAmount,
            double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_TOTAL, totalCharges);
        values.put(COL_REBATE_PERCENTAGE, rebatePercentage);
        values.put(COL_REBATE_AMOUNT, rebateAmount);
        values.put(COL_FINAL_COST, finalCost);

        long result = db.insert(TABLE_BILLS, null, values);

        db.close();

        return result;
    }

    // Retrieve all saved bills
    public Cursor getAllBills() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_BILLS,
                null,
                null,
                null,
                null,
                null,
                COL_ID + " DESC"
        );
    }

    // Retrieve one bill using its ID
    public Cursor getBillById(int id) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_BILLS,
                null,
                COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );
    }

    // Update an existing bill
    public int updateBill(
            int id,
            String month,
            int units,
            double totalCharges,
            double rebatePercentage,
            double rebateAmount,
            double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_TOTAL, totalCharges);
        values.put(COL_REBATE_PERCENTAGE, rebatePercentage);
        values.put(COL_REBATE_AMOUNT, rebateAmount);
        values.put(COL_FINAL_COST, finalCost);

        int result = db.update(
                TABLE_BILLS,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );

        db.close();

        return result;
    }

    // Delete a saved bill
    public int deleteBill(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                TABLE_BILLS,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );

        db.close();

        return result;
    }
}
