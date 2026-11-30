package com.example.wattwise;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "WattWise.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE bills (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT, " +
                "usage REAL, " +
                "charges REAL, " +
                "rebate INTEGER, " +
                "finalCost REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS bills");
        onCreate(db);
    }

    public boolean insertBill(String month, double usage,
                              double charges, int rebate,
                              double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("month", month);
        values.put("usage", usage);
        values.put("charges", charges);
        values.put("rebate", rebate);
        values.put("finalCost", finalCost);

        long result = db.insert("bills", null, values);
        db.close();

        return result != -1;
    }


    public Cursor getAllBills() {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM bills ORDER BY id DESC",
                null
        );
    }

    public boolean deleteBill(int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                "bills",
                "id = ?",
                new String[]{String.valueOf(id)}
        );
        db.close();
        return result > 0;
    }
        public boolean updateBill(int id, double usage,
        double charges, int rebate,
        double finalCost) {

            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues values = new ContentValues();

            values.put("usage", usage);
            values.put("charges", charges);
            values.put("rebate", rebate);
            values.put("finalCost", finalCost);

            int result = db.update(
                    "bills",
                    values,
                    "id = ?",
                    new String[]{String.valueOf(id)}
            );

            db.close();
            return result > 0;
        }

}
