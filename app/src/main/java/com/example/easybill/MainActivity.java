package com.example.easybill;

import android.content.Intent;
import android.database.Cursor;
import android.database.SQLException;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private Spinner monthSpinner;
    private EditText unitsInput;
    private SeekBar rebateSlider;
    private TextView rebateLabel, totalLabel, finalLabel;
    private Button saveButton;
    private DataHelper db;
    private long billId = -1;
    private boolean calculated = false;
    private boolean saved = false;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        db = new DataHelper(this);
        monthSpinner = findViewById(R.id.monthSpinner);
        unitsInput = findViewById(R.id.unitsInput);
        rebateSlider = findViewById(R.id.rebateSlider);
        rebateLabel = findViewById(R.id.rebateLabel);
        totalLabel = findViewById(R.id.totalLabel);
        finalLabel = findViewById(R.id.finalLabel);
        saveButton = findViewById(R.id.saveButton);

        ArrayAdapter<CharSequence> months = ArrayAdapter.createFromResource(this,
                R.array.month_options, android.R.layout.simple_spinner_item);
        months.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        monthSpinner.setAdapter(months);
        billId = getIntent().getLongExtra("bill_id", -1);
        if (billId != -1) {
            setTitle("EasyBill - Edit Bill");
            saveButton.setText("Save Changes");
            findViewById(R.id.historyButton).setVisibility(View.GONE);
            findViewById(R.id.aboutButton).setVisibility(View.GONE);
            if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            loadBill();
        }

        findViewById(R.id.calculateButton).setOnClickListener(v -> calculate());
        saveButton.setOnClickListener(v -> saveBill());
        findViewById(R.id.historyButton).setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.aboutButton).setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));
        unitsInput.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) { inputChanged(); }
            public void afterTextChanged(Editable s) {}
        });
        rebateSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar bar, int value, boolean fromUser) {
                rebateLabel.setText("Rebate: " + (value / 10.0) + "%");
                inputChanged();
            }
            public void onStartTrackingTouch(SeekBar bar) {}
            public void onStopTrackingTouch(SeekBar bar) {}
        });

        if (state != null) {
            monthSpinner.setSelection(state.getInt("month"));
            unitsInput.setText(state.getString("units", ""));
            rebateSlider.setProgress(state.getInt("rebate"));
            if (state.getBoolean("calculated")) calculate();
            saved = state.getBoolean("saved");
            saveButton.setEnabled(!saved);
        }
        rebateLabel.setText("Rebate: " + (rebateSlider.getProgress() / 10.0) + "%");
        monthSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            int previous = monthSpinner.getSelectedItemPosition();
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (previous != position) { inputChanged(); previous = position; }
            }
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadBill() {
        try (Cursor c = db.getBill(billId)) {
            if (!c.moveToFirst()) { Toast.makeText(this, "Bill not found.", Toast.LENGTH_SHORT).show(); finish(); return; }
            monthSpinner.setSelection(c.getInt(c.getColumnIndexOrThrow("month")));
            unitsInput.setText(String.valueOf(c.getDouble(c.getColumnIndexOrThrow("units"))));
            rebateSlider.setProgress((int) Math.round(c.getDouble(c.getColumnIndexOrThrow("rebate")) * 10));
        }
    }

    private void inputChanged() {
        calculated = false;
        saved = false;
        saveButton.setEnabled(true);
        totalLabel.setText("Total charges: --");
        finalLabel.setText("Final cost: --");
    }

    private Double readUnits() {
        if (monthSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a month.", Toast.LENGTH_SHORT).show();
            return null;
        }
        try {
            double units = Double.parseDouble(unitsInput.getText().toString().trim());
            BillCalculator.total(units); // Checks the 1-1000 range, NaN and infinity.
            unitsInput.setError(null);
            return units;
        } catch (IllegalArgumentException e) {
            unitsInput.setError("Enter a number from 1 to 1000 kWh.");
            unitsInput.requestFocus();
            return null;
        }
    }

    private boolean calculate() {
        Double units = readUnits();
        if (units == null) return false;
        totalLabel.setText("Total charges: " + BillCalculator.money(BillCalculator.total(units)));
        finalLabel.setText("Final cost: " + BillCalculator.money(
                BillCalculator.finalCost(units, rebateSlider.getProgress() / 10.0)));
        calculated = true;
        return true;
    }

    private void saveBill() {
        if (saved || !calculate()) return;
        double units = Double.parseDouble(unitsInput.getText().toString().trim());
        int month = monthSpinner.getSelectedItemPosition();
        // Slider positions 0–50 represent 0.0%–5.0%.
        double rebate = rebateSlider.getProgress() / 10.0;
        try {
            if (billId == -1) {
                db.insert(month, units, rebate);
                saved = true;
                saveButton.setEnabled(false); // Prevents accidental repeated saves.
                Toast.makeText(this, "Bill saved. Open Saved Bills to view it.", Toast.LENGTH_LONG).show();
            } else {
                if (db.update(billId, month, units, rebate) != 1) throw new SQLException("Missing bill");
                Toast.makeText(this, "Bill updated.", Toast.LENGTH_SHORT).show();
                finish();
            }
        } catch (SQLException e) {
            Toast.makeText(this, "Could not save the bill. Please try again.", Toast.LENGTH_LONG).show();
        }
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putInt("month", monthSpinner.getSelectedItemPosition());
        state.putString("units", unitsInput.getText().toString());
        state.putInt("rebate", rebateSlider.getProgress());
        state.putBoolean("calculated", calculated);
        state.putBoolean("saved", saved);
        super.onSaveInstanceState(state);
    }
    @Override public boolean onSupportNavigateUp() { finish(); return true; }
    @Override protected void onDestroy() { db.close(); super.onDestroy(); }
}