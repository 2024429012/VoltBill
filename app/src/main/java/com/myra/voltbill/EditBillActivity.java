package com.myra.voltbill;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class EditBillActivity extends AppCompatActivity {

    private Spinner spinnerEditMonth;
    private EditText etEditUnits;

    private Button btnSaveChanges;
    private Button btnCancelEdit;

    private DatabaseHelper databaseHelper;

    private int billId;

    private final String[] months = {
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_bill);

        // Connect XML components
        spinnerEditMonth = findViewById(R.id.spinnerEditMonth);
        etEditUnits = findViewById(R.id.etEditUnits);

        btnSaveChanges = findViewById(R.id.btnSaveChanges);
        btnCancelEdit = findViewById(R.id.btnCancelEdit);

        databaseHelper = new DatabaseHelper(this);

        // Set up month Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerEditMonth.setAdapter(adapter);

        // Get bill ID
        billId = getIntent().getIntExtra("bill_id", -1);

        if (billId == -1) {
            Toast.makeText(
                    this,
                    "Bill not found",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        // Load existing bill
        loadBill();

        // Save changes
        btnSaveChanges.setOnClickListener(v -> saveChanges());

        // Cancel editing
        btnCancelEdit.setOnClickListener(v -> finish());
    }

    // Load existing bill information
    private void loadBill() {

        android.database.Cursor cursor =
                databaseHelper.getBillById(billId);

        if (cursor != null) {

            try {
                if (cursor.moveToFirst()) {

                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow("month")
                    );

                    int units = cursor.getInt(
                            cursor.getColumnIndexOrThrow("units")
                    );

                    // Display existing month
                    int monthPosition = 0;

                    for (int i = 0; i < months.length; i++) {
                        if (months[i].equals(month)) {
                            monthPosition = i;
                            break;
                        }
                    }

                    spinnerEditMonth.setSelection(monthPosition);

                    // Display existing electricity usage
                    etEditUnits.setText(String.valueOf(units));

                } else {
                    Toast.makeText(
                            this,
                            "Bill not found",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();
                }

            } finally {
                cursor.close();
            }
        }
    }

    // Calculate and save updated bill
    private void saveChanges() {

        String usageInput = etEditUnits.getText().toString().trim();

        if (usageInput.isEmpty()) {
            etEditUnits.setError("Please enter electricity usage");
            etEditUnits.requestFocus();
            return;
        }

        int units;

        try {
            units = Integer.parseInt(usageInput);
        } catch (NumberFormatException e) {
            etEditUnits.setError("Please enter a valid number");
            return;
        }

        if (units < 1 || units > 1000) {
            etEditUnits.setError(
                    "Usage must be between 1 and 1000 kWh"
            );
            return;
        }

        String month = spinnerEditMonth.getSelectedItem().toString();

        // Calculate progressive electricity charges
        double totalCharges;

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
        double rebatePercentage;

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
        double rebateAmount =
                totalCharges * rebatePercentage / 100;

        double finalCost = totalCharges - rebateAmount;

        // Update existing bill in database
        int result = databaseHelper.updateBill(
                billId,
                month,
                units,
                totalCharges,
                rebatePercentage,
                rebateAmount,
                finalCost
        );

        if (result > 0) {

            Toast.makeText(
                    this,
                    "Bill updated successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Unable to update bill",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
