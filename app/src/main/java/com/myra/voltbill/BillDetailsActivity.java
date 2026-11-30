package com.myra.voltbill;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class BillDetailsActivity extends AppCompatActivity {

    private TextView tvDetailMonth;
    private TextView tvDetailUnits;
    private TextView tvDetailTotal;
    private TextView tvDetailRebate;
    private TextView tvDetailRebateAmount;
    private TextView tvDetailFinal;

    private Button btnEdit;
    private Button btnDelete;
    private Button btnBack;

    private DatabaseHelper databaseHelper;

    private int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_details);

        // Connect XML components
        tvDetailMonth = findViewById(R.id.tvDetailMonth);
        tvDetailUnits = findViewById(R.id.tvDetailUnits);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailRebateAmount = findViewById(R.id.tvDetailRebateAmount);
        tvDetailFinal = findViewById(R.id.tvDetailFinal);

        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnBack = findViewById(R.id.btnBack);

        databaseHelper = new DatabaseHelper(this);

        // Get selected bill ID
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

        // Edit button
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(
                    BillDetailsActivity.this,
                    EditBillActivity.class
            );

            intent.putExtra("bill_id", billId);
            startActivity(intent);
        });

        // Delete button
        btnDelete.setOnClickListener(v -> deleteBill());

        // Back button
        btnBack.setOnClickListener(v -> goBackToHistory());
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && billId != -1) {
            loadBillDetails();
        }
    }

    // Load selected bill information
    private void loadBillDetails() {

        Cursor cursor = databaseHelper.getBillById(billId);

        if (cursor != null) {

            try {
                if (cursor.moveToFirst()) {

                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow("month")
                    );

                    int units = cursor.getInt(
                            cursor.getColumnIndexOrThrow("units")
                    );

                    double totalCharges = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("total_charges")
                    );

                    double rebatePercentage = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("rebate_percentage")
                    );

                    double rebateAmount = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("rebate_amount")
                    );

                    double finalCost = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("final_cost")
                    );

                    // Display bill information
                    tvDetailMonth.setText("Billing Month: " + month);

                    tvDetailUnits.setText(
                            "Electricity Usage: " + units + " kWh"
                    );

                    tvDetailTotal.setText(
                            String.format(
                                    Locale.getDefault(),
                                    "Total Charges: RM %.2f",
                                    totalCharges
                            )
                    );

                    tvDetailRebate.setText(
                            String.format(
                                    Locale.getDefault(),
                                    "Automatic Rebate: %.0f%%",
                                    rebatePercentage
                            )
                    );

                    tvDetailRebateAmount.setText(
                            String.format(
                                    Locale.getDefault(),
                                    "Rebate Amount: RM %.2f",
                                    rebateAmount
                            )
                    );

                    tvDetailFinal.setText(
                            String.format(
                                    Locale.getDefault(),
                                    "RM %.2f",
                                    finalCost
                            )
                    );

                } else {
                    Toast.makeText(
                            this,
                            "Bill not found",
                            Toast.LENGTH_SHORT
                    ).show();

                    goBackToHistory();
                }

            } finally {
                cursor.close();
            }
        }
    }

    // Delete selected bill
    private void deleteBill() {

        int result = databaseHelper.deleteBill(billId);

        if (result > 0) {

            Toast.makeText(
                    this,
                    "Bill deleted successfully",
                    Toast.LENGTH_SHORT
            ).show();

            goBackToHistory();

        } else {

            Toast.makeText(
                    this,
                    "Unable to delete bill",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Return to Bill History
    private void goBackToHistory() {

        Intent intent = new Intent(
                BillDetailsActivity.this,
                HistoryActivity.class
        );

        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        startActivity(intent);
        finish();
    }
}
