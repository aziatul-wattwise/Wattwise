
package com.example.wattwise;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;
import android.app.AlertDialog;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.text.InputType;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class BillDetailsActivity extends AppCompatActivity {

    TextView tvDetailMonth, tvDetailUsage;
    TextView tvDetailCharges, tvDetailRebate;
    TextView tvDetailFinalCost;

    Button btnDeleteBill, btnEditBill;

    DatabaseHelper databaseHelper;
    int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_details);

        databaseHelper = new DatabaseHelper(this);

        tvDetailMonth = findViewById(R.id.tvDetailMonth);
        tvDetailUsage = findViewById(R.id.tvDetailUsage);
        tvDetailCharges = findViewById(R.id.tvDetailCharges);
        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailFinalCost = findViewById(R.id.tvDetailFinalCost);

        btnDeleteBill = findViewById(R.id.btnDeleteBill);
        btnEditBill = findViewById(R.id.btnEditBill);

        billId = getIntent().getIntExtra("billId", -1);

        tvDetailMonth.setText(getIntent().getStringExtra("month"));

        double currentUsage =
                getIntent().getDoubleExtra("usage", 0);

        int currentRebate =
                getIntent().getIntExtra("rebate", 0);

        double currentCharges =
                getIntent().getDoubleExtra("charges", 0);

        double currentFinalCost =
                getIntent().getDoubleExtra("finalCost", 0);

        tvDetailUsage.setText(
                "Usage: " + currentUsage + " kWh"
        );

        tvDetailCharges.setText(
                String.format(
                        Locale.US,
                        "Total Charges: RM %.2f",
                        currentCharges
                )
        );

        tvDetailRebate.setText(
                "Rebate: " + currentRebate + "%"
        );

        tvDetailFinalCost.setText(
                String.format(
                        Locale.US,
                        "Final Cost: RM %.2f",
                        currentFinalCost
                )
        );

        // DELETE BILL FUNCTION
        btnDeleteBill.setOnClickListener(v -> {

            new AlertDialog.Builder(BillDetailsActivity.this)
                    .setTitle("Delete Bill")
                    .setMessage("Are you sure you want to delete this bill?")
                    .setPositiveButton("Yes", (dialog, which) -> {

                        if (billId == -1) {
                            Toast.makeText(
                                    this,
                                    "Invalid bill ID",
                                    Toast.LENGTH_SHORT
                            ).show();
                            return;
                        }

                        boolean deleted =
                                databaseHelper.deleteBill(billId);

                        if (deleted) {

                            Toast.makeText(
                                    this,
                                    "Bill deleted successfully!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            finish();

                        } else {

                            Toast.makeText(
                                    this,
                                    "Failed to delete bill",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        // EDIT BILL FUNCTION
        btnEditBill.setOnClickListener(v -> {

            EditText inputUsage = new EditText(this);
            inputUsage.setInputType(
                    InputType.TYPE_CLASS_NUMBER |
                            InputType.TYPE_NUMBER_FLAG_DECIMAL
            );
            inputUsage.setHint("Enter new usage (kWh)");

            EditText inputRebate = new EditText(this);
            inputRebate.setInputType(
                    InputType.TYPE_CLASS_NUMBER
            );
            inputRebate.setHint("Enter new rebate (0-5%)");

            LinearLayout layout = new LinearLayout(this);
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(40, 20, 40, 10);

            layout.addView(inputUsage);
            layout.addView(inputRebate);

            new AlertDialog.Builder(this)
                    .setTitle("Edit Bill")
                    .setView(layout)
                    .setPositiveButton("Save", (dialog, which) -> {

                        String usageText =
                                inputUsage.getText().toString().trim();

                        String rebateText =
                                inputRebate.getText().toString().trim();

                        if (usageText.isEmpty() ||
                                rebateText.isEmpty()) {

                            Toast.makeText(
                                    this,
                                    "Please fill in all fields!",
                                    Toast.LENGTH_SHORT
                            ).show();
                            return;
                        }

                        double usage;
                        int rebate;

                        try {
                            usage = Double.parseDouble(usageText);
                            rebate = Integer.parseInt(rebateText);

                        } catch (NumberFormatException e) {

                            Toast.makeText(
                                    this,
                                    "Please enter valid numbers!",
                                    Toast.LENGTH_SHORT
                            ).show();
                            return;
                        }

                        if (usage < 1 || usage > 1000 ||
                                rebate < 0 || rebate > 5) {

                            Toast.makeText(
                                    this,
                                    "Invalid usage or rebate!",
                                    Toast.LENGTH_SHORT
                            ).show();
                            return;
                        }

                        // BLOCK TARIFF CALCULATION
                        double charges;

                        if (usage <= 200) {

                            charges = usage * 0.218;

                        } else if (usage <= 300) {

                            charges = (200 * 0.218) +
                                    ((usage - 200) * 0.334);

                        } else if (usage <= 600) {

                            charges = (200 * 0.218) +
                                    (100 * 0.334) +
                                    ((usage - 300) * 0.516);

                        } else {

                            charges = (200 * 0.218) +
                                    (100 * 0.334) +
                                    (300 * 0.516) +
                                    ((usage - 600) * 0.546);
                        }

                        // REBATE CALCULATION
                        double rebateAmount =
                                charges * rebate / 100.0;

                        double finalCost =
                                charges - rebateAmount;

                        if (billId == -1) {
                            Toast.makeText(
                                    this,
                                    "Invalid bill ID",
                                    Toast.LENGTH_SHORT
                            ).show();
                            return;
                        }

                        // UPDATE DATABASE
                        boolean updated = databaseHelper.updateBill(
                                billId,
                                usage,
                                charges,
                                rebate,
                                finalCost
                        );

                        if (updated) {

                            tvDetailUsage.setText(
                                    "Usage: " + usage + " kWh"
                            );

                            tvDetailCharges.setText(
                                    String.format(
                                            Locale.US,
                                            "Total Charges: RM %.2f",
                                            charges
                                    )
                            );

                            tvDetailRebate.setText(
                                    "Rebate: " + rebate + "%"
                            );

                            tvDetailFinalCost.setText(
                                    String.format(
                                            Locale.US,
                                            "Final Cost: RM %.2f",
                                            finalCost
                                    )
                            );

                            Toast.makeText(
                                    this,
                                    "Bill updated successfully!",
                                    Toast.LENGTH_SHORT
                            ).show();

                        } else {

                            Toast.makeText(
                                    this,
                                    "Failed to update bill",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }
}
