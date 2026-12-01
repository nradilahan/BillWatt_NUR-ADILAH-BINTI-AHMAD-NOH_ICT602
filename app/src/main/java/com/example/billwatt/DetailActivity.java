package com.example.billwatt;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Arrays;
import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    private Spinner spinnerDetailMonth;
    private EditText etDetailUnits, etDetailRebate;
    private TextView tvDetailTotalCharges, tvDetailFinalCost;
    private Button btnUpdateBill, btnDeleteBill;
    private DataHelper dbHelper;
    private int billId;
    private final String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        Button btnBackDetail = findViewById(R.id.btnBackDetail);
        btnBackDetail.setOnClickListener(v -> finish());

        dbHelper = new DataHelper(this);
        billId = getIntent().getIntExtra("BILL_ID", -1);

        spinnerDetailMonth = findViewById(R.id.spinnerDetailMonth);
        etDetailUnits = findViewById(R.id.etDetailUnits);
        etDetailRebate = findViewById(R.id.etDetailRebate);
        tvDetailTotalCharges = findViewById(R.id.tvDetailTotalCharges);
        tvDetailFinalCost = findViewById(R.id.tvDetailFinalCost);
        btnUpdateBill = findViewById(R.id.btnUpdateBill);
        btnDeleteBill = findViewById(R.id.btnDeleteBill);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                months
        );
        spinnerDetailMonth.setAdapter(adapter);

        loadRecord();

        btnUpdateBill.setOnClickListener(v -> updateRecord());
        btnDeleteBill.setOnClickListener(v -> confirmDeleteRecord());
    }

    private void loadRecord() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT month, unit, rebate, total_charges, final_cost FROM bills WHERE id = ?",
                new String[]{String.valueOf(billId)}
        );
        if (cursor.moveToFirst()) {
            String month = cursor.getString(0);
            double unit = cursor.getDouble(1);
            double rebate = cursor.getDouble(2);
            double totalCharges = cursor.getDouble(3);
            double finalCost = cursor.getDouble(4);

            spinnerDetailMonth.setSelection(Arrays.asList(months).indexOf(month));
            etDetailUnits.setText(String.valueOf(unit));
            etDetailRebate.setText(String.valueOf((int) rebate));
            tvDetailTotalCharges.setText(String.format(Locale.US, "Total Charges: RM %.2f", totalCharges));
            tvDetailFinalCost.setText(String.format(Locale.US, "Final Cost: RM %.2f", finalCost));
        }
        cursor.close();
    }

    private void updateRecord() {
        String rawUnits = etDetailUnits.getText().toString().trim();
        String rawRebate = etDetailRebate.getText().toString().trim();

        if (rawUnits.isEmpty()) {
            etDetailUnits.setError("Enter units (1 - 1000 kWh)");
            return;
        }
        if (rawRebate.isEmpty()) {
            etDetailRebate.setError("Enter rebate (0 - 5%)");
            return;
        }

        double units = Double.parseDouble(rawUnits);
        double rebate = Double.parseDouble(rawRebate);

        if (units < 1 || units > 1000) {
            etDetailUnits.setError("Units must be between 1 and 1000 kWh");
            return;
        }
        if (rebate < 0 || rebate > 5) {
            etDetailRebate.setError("Rebate must be between 0 and 5%");
            return;
        }

        String month = spinnerDetailMonth.getSelectedItem().toString();
        double totalCharges = MainActivity.calculateTotalCharges(units);
        double finalCost = totalCharges - (totalCharges * (rebate / 100.0));

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("month", month);
        values.put("unit", units);
        values.put("rebate", rebate);
        values.put("total_charges", totalCharges);
        values.put("final_cost", finalCost);

        db.update("bills", values, "id = ?", new String[]{String.valueOf(billId)});
        Toast.makeText(this, "Record updated.", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void confirmDeleteRecord() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Delete this electricity bill entry?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    db.delete("bills", "id = ?", new String[]{String.valueOf(billId)});
                    Toast.makeText(this, "Record deleted.", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}