
package com.example.wattwise;

import android.os.Bundle;
import android.content.Intent;
import android.database.Cursor;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.view.ViewGroup;

import androidx.appcompat.app.AppCompatActivity;

public class HistoryActivity extends AppCompatActivity {

    DatabaseHelper databaseHelper;
    LinearLayout historyContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        databaseHelper = new DatabaseHelper(this);
        historyContainer = findViewById(R.id.historyContainer);
    }

    @Override
    protected void onResume() {
        super.onResume();

        historyContainer.removeAllViews();
        loadHistory();
    }

    private void loadHistory() {
        Cursor cursor = databaseHelper.getAllBills();

        if (cursor.getCount() == 0) {
            TextView empty = new TextView(this);
            empty.setText("No bill history yet.");
            empty.setTextSize(16);
            empty.setTextColor(Color.rgb(166, 107, 139));
            historyContainer.addView(empty);
        }

        while (cursor.moveToNext()) {
            int id = cursor.getInt(
                    cursor.getColumnIndexOrThrow("id"));

            String month = cursor.getString(
                    cursor.getColumnIndexOrThrow("month"));

            double usage = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("usage"));

            double charges = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("charges"));

            int rebate = cursor.getInt(
                    cursor.getColumnIndexOrThrow("rebate"));

            double finalCost = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("finalCost"));

            TextView item = new TextView(this);

            item.setText(month + "\n" +
                    "Usage: " + usage + " kWh\n" +
                    "Final Cost: RM " +
                    String.format("%.2f", finalCost) +
                    "\nTap to view details");

            item.setTextSize(16);
            item.setTextColor(Color.rgb(128, 86, 111));
            item.setPadding(24, 24, 24, 24);
            item.setBackgroundColor(Color.rgb(248, 215, 232));

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT);

            params.setMargins(0, 0, 0, 16);
            historyContainer.addView(item, params);

            item.setOnClickListener(v -> {
                Intent intent = new Intent(
                        HistoryActivity.this,
                        BillDetailsActivity.class);

                intent.putExtra("billId", id);
                intent.putExtra("month", month);
                intent.putExtra("usage", usage);
                intent.putExtra("charges", charges);
                intent.putExtra("rebate", rebate);
                intent.putExtra("finalCost", finalCost);

                startActivity(intent);
            });
        }

        cursor.close();
    }
}
