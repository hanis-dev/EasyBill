package com.example.easybill;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DataHelper extends SQLiteOpenHelper {
    public DataHelper(Context context) {
        super(context, "electricity.db", null, 2);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE bills (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month INTEGER NOT NULL CHECK(month BETWEEN 1 AND 12), " +
                "units REAL NOT NULL CHECK(units BETWEEN 1 AND 1000), " +
                "rebate REAL NOT NULL CHECK(rebate BETWEEN 0 AND 5), " +
                "total REAL NOT NULL, final_cost REAL NOT NULL)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Keep existing bills when upgrading to decimal rebates.
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE bills RENAME TO bills_old");
            onCreate(db);
            db.execSQL("INSERT INTO bills (id, month, units, rebate, total, final_cost) " +
                    "SELECT id, month, units, rebate, total, final_cost FROM bills_old");
            db.execSQL("DROP TABLE bills_old");
        }
    }

    private ContentValues values(int month, double units, double rebate) {
        ContentValues values = new ContentValues();
        values.put("month", month);
        values.put("units", units);
        values.put("rebate", rebate);
        values.put("total", BillCalculator.total(units));
        values.put("final_cost", BillCalculator.finalCost(units, rebate));
        return values;
    }

    public long insert(int month, double units, double rebate) {
        return getWritableDatabase().insertOrThrow("bills", null, values(month, units, rebate));
    }

    public int update(long id, int month, double units, double rebate) {
        return getWritableDatabase().update("bills", values(month, units, rebate),
                "id = ?", new String[]{String.valueOf(id)});
    }

    public int delete(long id) {
        return getWritableDatabase().delete("bills", "id = ?", new String[]{String.valueOf(id)});
    }

    public Cursor getBill(long id) {
        return getReadableDatabase().rawQuery("SELECT * FROM bills WHERE id = ?",
                new String[]{String.valueOf(id)});
    }

    public Cursor getBills() {
        // Numeric months sort Jan to Dec, instead of alphabetical order.
        return getReadableDatabase().rawQuery("SELECT * FROM bills ORDER BY month, id DESC", null);
    }
}