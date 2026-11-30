package com.example.billwatt;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnits;
    private SeekBar seekBarRebate;
    private TextView tvRebateLabel, tvTotalCharges, tvFinalCost;
    private Button btnCalculate, btnViewHistory, btnAbout;
    private DataHelper dbHelper;
    private int rebatePercent = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DataHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebateLabel = findViewById(R.id.tvRebateLabel);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnViewHistory = findViewById(R.id.btnViewHistory);
        btnAbout = findViewById(R.id.btnAbout);

        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                months
        );
        spinnerMonth.setAdapter(monthAdapter);

        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rebatePercent = progress;
                tvRebateLabel.setText("Rebate: " + rebatePercent + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        btnCalculate.setOnClickListener(v -> calculateAndSave());
        btnViewHistory.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HistoryActivity.class)));
        btnAbout.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AboutActivity.class)));
    }

    public static double calculateTotalCharges(double units) {
        double total;
        if (units <= 200) {
            total = units * 0.218;
        } else if (units <= 300) {
            total = (200 * 0.218) + ((units - 200) * 0.334);
        } else if (units <= 600) {
            total = (200 * 0.218) + (100 * 0.334) + ((units - 300) * 0.516);
        } else {
            total = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((units - 600) * 0.546);
        }
        return total;
    }

    private void calculateAndSave() {
        String rawUnits = etUnits.getText().toString().trim();
        if (rawUnits.isEmpty()) {
            etUnits.setError("Enter electricity units (1 - 1000 kWh)");
            etUnits.requestFocus();
            return;
        }

        double units = Double.parseDouble(rawUnits);
        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000 kWh");
            etUnits.requestFocus();
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        double totalCharges = calculateTotalCharges(units);
        double finalCost = totalCharges - (totalCharges * (rebatePercent / 100.0));

        tvTotalCharges.setText(String.format(Locale.US, "Total Charges: RM %.2f", totalCharges));
        tvFinalCost.setText(String.format(Locale.US, "Final Cost: RM %.2f", finalCost));

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("month", month);
        values.put("unit", units);
        values.put("rebate", rebatePercent);
        values.put("total_charges", totalCharges);
        values.put("final_cost", finalCost);
        db.insert("bills", null, values);

        Toast.makeText(this, "Bill calculated and saved.", Toast.LENGTH_SHORT).show();
    }
}