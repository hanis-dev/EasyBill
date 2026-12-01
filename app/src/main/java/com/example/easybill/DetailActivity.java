package com.example.easybill;

import android.content.Intent;
import android.database.Cursor;
import android.database.SQLException;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {
    private DataHelper db;
    private long billId;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_detail);
        db = new DataHelper(this);
        billId = getIntent().getLongExtra("bill_id", -1);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        findViewById(R.id.editButton).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("bill_id", billId);
            startActivity(intent);
        });
        findViewById(R.id.deleteButton).setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Delete bill?").setMessage("This saved bill will be permanently removed.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    try {
                        if (db.delete(billId) != 1) throw new SQLException("Missing bill");
                        Toast.makeText(this, "Bill deleted.", Toast.LENGTH_SHORT).show();
                        finish();
                    } catch (SQLException e) {
                        Toast.makeText(this, "Could not delete the bill.", Toast.LENGTH_SHORT).show();
                    }
                }).show());
    }
    @Override protected void onResume() {
        super.onResume();
        try (Cursor c = db.getBill(billId)) {
            if (!c.moveToFirst()) { finish(); return; }
            String month = getResources().getStringArray(R.array.month_options)[c.getInt(c.getColumnIndexOrThrow("month"))];
            String text = "Month: " + month + "\n\nUnits used: " + c.getDouble(c.getColumnIndexOrThrow("units")) + " kWh" +
                    "\n\nTotal charges: " + BillCalculator.money(c.getDouble(c.getColumnIndexOrThrow("total"))) +
                    "\n\nRebate: " + c.getDouble(c.getColumnIndexOrThrow("rebate")) + "%" +
                    "\n\nFinal cost: " + BillCalculator.money(c.getDouble(c.getColumnIndexOrThrow("final_cost")));
            ((TextView)findViewById(R.id.detailsLabel)).setText(text);
        }
    }
    @Override public boolean onSupportNavigateUp() { finish(); return true; }
    @Override protected void onDestroy() { db.close(); super.onDestroy(); }
}