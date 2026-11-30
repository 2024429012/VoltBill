package com.myra.voltbill;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnits;

    private Button btnCalculate;
    private Button btnSave;
    private Button btnHomeNav;
    private Button btnHistoryNav;
    private Button btnAboutNav;

    private TextView tvTotalCharges;
    private TextView tvRebatePercentage;
    private TextView tvRebateAmount;
    private TextView tvFinalCost;

    private DatabaseHelper databaseHelper;

    private double totalCharges = 0;
    private double rebatePercentage = 0;
    private double rebateAmount = 0;
    private double finalCost = 0;

    private int calculatedUnits = 0;
    private String calculatedMonth = "";

    private boolean billCalculated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);

        // Connect XML components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);

        btnHomeNav = findViewById(R.id.btnHomeNav);
        btnHistoryNav = findViewById(R.id.btnHistoryNav);
        btnAboutNav = findViewById(R.id.btnAboutNav);

        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvRebatePercentage = findViewById(R.id.tvRebatePercentage);
        tvRebateAmount = findViewById(R.id.tvRebateAmount);
        tvFinalCost = findViewById(R.id.tvFinalCost);

        // Set up billing month Spinner
        String[] months = {
                "January", "February", "March",
                "April", "May", "June",
                "July", "August", "September",
                "October", "November", "December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        // Automatically select current month
        Calendar calendar = Calendar.getInstance();
        int currentMonth = calendar.get(Calendar.MONTH);
        spinnerMonth.setSelection(currentMonth);

        // Calculate button
        btnCalculate.setOnClickListener(v -> calculateBill());

        // Save button
        btnSave.setOnClickListener(v -> saveBill());

        // Bottom navigation
        btnHomeNav.setOnClickListener(v -> {
            // Already on Home
        });

        btnHistoryNav.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, HistoryActivity.class));
        });

        btnAboutNav.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AboutActivity.class));
        });
    }

    private void calculateBill() {

        String usageInput = etUnits.getText().toString().trim();

        if (usageInput.isEmpty()) {
            etUnits.setError("Please enter electricity usage");
            etUnits.requestFocus();
            return;
        }

        int units;

        try {
            units = Integer.parseInt(usageInput);
        } catch (NumberFormatException e) {
            etUnits.setError("Please enter a valid number");
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Usage must be between 1 and 1000 kWh");
            return;
        }

        // Calculate progressive electricity charges
        if (units <= 200) {
            totalCharges = units * 0.218;
        } else if (units <= 300) {
            totalCharges = (200 * 0.218)
                    + ((units - 200) * 0.334);
        } else if (units <= 600) {
            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);
        } else {
            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }

        // Automatic rebate calculation
        if (units <= 200) {
            rebatePercentage = 5;
        } else if (units <= 300) {
            rebatePercentage = 4;
        } else if (units <= 500) {
            rebatePercentage = 3;
        } else if (units <= 700) {
            rebatePercentage = 2;
        } else {
            rebatePercentage = 1;
        }

        // Calculate rebate amount and final cost
        rebateAmount = totalCharges * rebatePercentage / 100;
        finalCost = totalCharges - rebateAmount;

        // Store calculation details
        calculatedUnits = units;
        calculatedMonth = spinnerMonth.getSelectedItem().toString();

        billCalculated = true;

        // Display bill summary
        tvTotalCharges.setText(
                String.format("Total Charges: RM %.2f", totalCharges)
        );

        tvRebatePercentage.setText(
                String.format("Automatic Rebate: %.0f%%", rebatePercentage)
        );

        tvRebateAmount.setText(
                String.format("Rebate Amount: RM %.2f", rebateAmount)
        );

        tvFinalCost.setText(
                String.format("RM %.2f", finalCost)
        );
    }

    private void saveBill() {

        if (!billCalculated) {
            Toast.makeText(
                    this,
                    "Please calculate your bill first",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // Save bill into SQLite database
        databaseHelper.insertBill(
                calculatedMonth,
                calculatedUnits,
                totalCharges,
                rebatePercentage,
                rebateAmount,
                finalCost
        );

        Toast.makeText(
                this,
                "Bill saved successfully!",
                Toast.LENGTH_SHORT
        ).show();

        // Prevent saving the same calculation repeatedly
        billCalculated = false;
    }
}
