package com.example.easybill;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {
    private DataHelper db;
    private ListView list;
    private final ArrayList<Long> ids = new ArrayList<>();

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_history);
        db = new DataHelper(this);
        list = findViewById(R.id.billsList);
        list.setEmptyView(findViewById(R.id.emptyLabel));
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        list.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra("bill_id", ids.get(position));
            startActivity(intent);
        });
    }

    @Override protected void onResume() {
        super.onResume();
        ids.clear();
        ArrayList<String> rows = new ArrayList<>();
        String[] months = getResources().getStringArray(R.array.month_options);
        try (Cursor c = db.getBills()) {
            while (c.moveToNext()) {
                ids.add(c.getLong(c.getColumnIndexOrThrow("id")));
                int month = c.getInt(c.getColumnIndexOrThrow("month"));
                double cost = c.getDouble(c.getColumnIndexOrThrow("final_cost"));
                rows.add(months[month] + "     " + BillCalculator.money(cost));
            }
        }
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows));
    }
    @Override public boolean onSupportNavigateUp() { finish(); return true; }
    @Override protected void onDestroy() { db.close(); super.onDestroy(); }
}