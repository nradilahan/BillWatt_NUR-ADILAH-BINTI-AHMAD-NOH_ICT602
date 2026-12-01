package com.example.billwatt;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private ListView listViewBills;
    private DataHelper dbHelper;
    private ArrayList<String> billRows;
    private ArrayList<Integer> billIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        Button btnBackHistory = findViewById(R.id.btnBackHistory);
        btnBackHistory.setOnClickListener(v -> finish());

        listViewBills = findViewById(R.id.listViewBills);
        dbHelper = new DataHelper(this);

        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
            intent.putExtra("BILL_ID", billIds.get(position));
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {
        billRows = new ArrayList<>();
        billIds = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT id, month, final_cost FROM bills ORDER BY CASE month " +
                "WHEN 'Jan' THEN 1 " +
                "WHEN 'Feb' THEN 2 " +
                "WHEN 'Mar' THEN 3 " +
                "WHEN 'Apr' THEN 4 " +
                "WHEN 'May' THEN 5 " +
                "WHEN 'Jun' THEN 6 " +
                "WHEN 'Jul' THEN 7 " +
                "WHEN 'Aug' THEN 8 " +
                "WHEN 'Sep' THEN 9 " +
                "WHEN 'Oct' THEN 10 " +
                "WHEN 'Nov' THEN 11 " +
                "WHEN 'Dec' THEN 12 " +
                "ELSE 13 END ASC, id ASC";

        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                billIds.add(cursor.getInt(0));
                String month = cursor.getString(1);
                double finalCost = cursor.getDouble(2);
                billRows.add(String.format(Locale.US, "%s - RM %.2f", month, finalCost));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                billRows
        );
        listViewBills.setAdapter(adapter);
    }
}