
package com.example.wattwise;

import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;
import java.util.Calendar;

public class CalculatorActivity extends AppCompatActivity {

    EditText etUsage;
    Spinner spinnerMonth;
    SeekBar seekBarRebate;
    TextView tvRebate;
    TextView tvResult;

    Button btnPreview;
    Button btnCalculate;
    Button btnBackHome;

    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculator);

        etUsage = findViewById(R.id.etUsage);
        spinnerMonth = findViewById(R.id.spinnerMonth);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvResult = findViewById(R.id.tvResult);

        btnPreview = findViewById(R.id.btnPreview);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnBackHome = findViewById(R.id.btnBackHome);

        btnBackHome.setOnClickListener(v -> finish());

        databaseHelper = new DatabaseHelper(this);

        // MONTH SELECTION
        String[] allMonths = {
                "January", "February", "March", "April",
                "May", "June", "July", "August",
                "September", "October", "November", "December"
        };

        int currentMonth = Calendar.getInstance()
                .get(Calendar.MONTH);

        String[] availableMonths = new String[12 - currentMonth];

        for (int i = 0; i < availableMonths.length; i++) {
            availableMonths[i] = allMonths[currentMonth + i];
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                availableMonths
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        // REBATE SEEKBAR
        seekBarRebate.setMax(5);
        seekBarRebate.setProgress(0);

        tvRebate.setText("Rebate: 0%");

        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        tvRebate.setText("Rebate: " + progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        // PREVIEW BILL
        btnPreview.setOnClickListener(v -> calculateBill(false));

        // CALCULATE AND SAVE BILL
        btnCalculate.setOnClickListener(v -> calculateBill(true));
    }

    private void calculateBill(boolean saveToDatabase) {

        String usageText = etUsage.getText().toString().trim();

        if (usageText.isEmpty()) {
            etUsage.setError("Please enter electricity usage");
            return;
        }

        double usage;

        try {
            usage = Double.parseDouble(usageText);

        } catch (NumberFormatException e) {
            etUsage.setError("Please enter a valid number");
            return;
        }

        if (usage < 1 || usage > 1000) {
            etUsage.setError("Enter usage between 1 and 1000 kWh");
            return;
        }

        int rebate = seekBarRebate.getProgress();

        // BLOCK TARIFF CALCULATION
        double charges;

        if (usage <= 200) {

            charges = usage * 0.218;

        } else if (usage <= 300) {

            charges = (200 * 0.218)
                    + ((usage - 200) * 0.334);

        } else if (usage <= 600) {

            charges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((usage - 300) * 0.516);

        } else {

            charges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((usage - 600) * 0.546);
        }

        // REBATE CALCULATION
        double rebateAmount = charges * rebate / 100.0;

        double finalCost = charges - rebateAmount;

        String month = spinnerMonth.getSelectedItem().toString();

        // DISPLAY BILL RESULT
        tvResult.setText(
                "BILL CALCULATION RESULT\n\n" +
                        "Billing Month: " + month + "\n" +
                        "Electricity Usage: " +
                        String.format(Locale.US, "%.1f", usage) + " kWh\n" +
                        "Total Charges: RM " +
                        String.format(Locale.US, "%.2f", charges) + "\n" +
                        "Rebate: " + rebate + "%\n" +
                        "Rebate Amount: RM " +
                        String.format(Locale.US, "%.2f", rebateAmount) + "\n" +
                        "Final Cost: RM " +
                        String.format(Locale.US, "%.2f", finalCost)
        );

        tvResult.setVisibility(View.VISIBLE);

        // SAVE BILL TO DATABASE
        if (saveToDatabase) {

            boolean saved = databaseHelper.insertBill(
                    month,
                    usage,
                    charges,
                    rebate,
                    finalCost
            );

            if (saved) {

                Toast.makeText(
                        this,
                        "Bill saved successfully!",
                        Toast.LENGTH_SHORT
                ).show();

            } else {

                Toast.makeText(
                        this,
                        "Failed to save bill",
                        Toast.LENGTH_SHORT
                ).show();
            }

        } else {

            Toast.makeText(
                    this,
                    "Bill preview generated!",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
