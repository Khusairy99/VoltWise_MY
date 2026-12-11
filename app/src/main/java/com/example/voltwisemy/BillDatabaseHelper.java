package com.example.voltwisemy;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class BillDatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "voltwise_bills.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE_BILLS = "bills";

    public BillDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_BILLS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT NOT NULL, " +
                "units REAL NOT NULL, " +
                "rebate REAL NOT NULL, " +
                "total_charges REAL NOT NULL, " +
                "final_cost REAL NOT NULL" +
                ")";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    public long insertBill(String month, double units, double rebate, double totalCharges, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("month", month);
        values.put("units", units);
        values.put("rebate", rebate);
        values.put("total_charges", totalCharges);
        values.put("final_cost", finalCost);
        return db.insert(TABLE_BILLS, null, values);
    }

    public List<BillRecord> getAllBills() {
        List<BillRecord> records = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BILLS + " ORDER BY id DESC", null);

        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                    String month = cursor.getString(cursor.getColumnIndexOrThrow("month"));
                    double units = cursor.getDouble(cursor.getColumnIndexOrThrow("units"));
                    double rebate = cursor.getDouble(cursor.getColumnIndexOrThrow("rebate"));
                    double totalCharges = cursor.getDouble(cursor.getColumnIndexOrThrow("total_charges"));
                    double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow("final_cost"));
                    records.add(new BillRecord(id, month, units, rebate, totalCharges, finalCost));
                }
            } finally {
                cursor.close();
            }
        }
        return records;
    }

    public BillRecord getBillById(int billId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_BILLS + " WHERE id = ?",
                new String[]{String.valueOf(billId)}
        );

        BillRecord record = null;
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                    String month = cursor.getString(cursor.getColumnIndexOrThrow("month"));
                    double units = cursor.getDouble(cursor.getColumnIndexOrThrow("units"));
                    double rebate = cursor.getDouble(cursor.getColumnIndexOrThrow("rebate"));
                    double totalCharges = cursor.getDouble(cursor.getColumnIndexOrThrow("total_charges"));
                    double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow("final_cost"));
                    record = new BillRecord(id, month, units, rebate, totalCharges, finalCost);
                }
            } finally {
                cursor.close();
            }
        }
        return record;
    }

    public int updateBill(int id, String month, double units, double rebate, double totalCharges, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("month", month);
        values.put("units", units);
        values.put("rebate", rebate);
        values.put("total_charges", totalCharges);
        values.put("final_cost", finalCost);
        return db.update(TABLE_BILLS, values, "id = ?", new String[]{String.valueOf(id)});
    }

    public int deleteBill(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_BILLS, "id = ?", new String[]{String.valueOf(id)});
    }
}