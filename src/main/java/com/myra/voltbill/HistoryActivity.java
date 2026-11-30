package com.myra.voltbill;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private ListView listViewHistory;
    private Button btnBackHome;

    private DatabaseHelper databaseHelper;
    private ArrayList<BillItem> billList;
    private BillAdapter billAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // Connect XML components
        listViewHistory = findViewById(R.id.listViewHistory);
        btnBackHome = findViewById(R.id.btnBackHome);

        databaseHelper = new DatabaseHelper(this);

        billList = new ArrayList<>();
        billAdapter = new BillAdapter();

        listViewHistory.setAdapter(billAdapter);

        // Load saved bills
        loadBills();

        // Open bill details when a bill is selected
        listViewHistory.setOnItemClickListener((parent, view, position, id) -> {

            BillItem selectedBill = billList.get(position);

            Intent intent = new Intent(
                    HistoryActivity.this,
                    BillDetailsActivity.class
            );

            intent.putExtra("bill_id", selectedBill.id);

            startActivity(intent);
        });

        // Back to Home
        btnBackHome.setOnClickListener(v -> {
            Intent intent = new Intent(
                    HistoryActivity.this,
                    MainActivity.class
            );

            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);

            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Refresh history when returning to this page
        if (databaseHelper != null && billAdapter != null) {
            loadBills();
        }
    }

    private void loadBills() {

        billList.clear();

        Cursor cursor = databaseHelper.getAllBills();

        if (cursor != null) {

            try {
                int idColumn = cursor.getColumnIndexOrThrow("id");
                int monthColumn = cursor.getColumnIndexOrThrow("month");
                int finalCostColumn = cursor.getColumnIndexOrThrow("final_cost");

                while (cursor.moveToNext()) {

                    int id = cursor.getInt(idColumn);
                    String month = cursor.getString(monthColumn);
                    double finalCost = cursor.getDouble(finalCostColumn);

                    billList.add(new BillItem(id, month, finalCost));
                }

            } finally {
                cursor.close();
            }
        }

        billAdapter.notifyDataSetChanged();
    }

    // Bill information model
    private static class BillItem {

        int id;
        String month;
        double finalCost;

        BillItem(int id, String month, double finalCost) {
            this.id = id;
            this.month = month;
            this.finalCost = finalCost;
        }
    }

    // Custom adapter for displaying bills
    private class BillAdapter extends ArrayAdapter<BillItem> {

        BillAdapter() {
            super(HistoryActivity.this, 0, billList);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {

            View row = convertView;

            if (row == null) {
                row = LayoutInflater.from(HistoryActivity.this)
                        .inflate(
                                R.layout.item_bill_history,
                                parent,
                                false
                        );
            }

            BillItem bill = billList.get(position);

            TextView tvHistoryMonth =
                    row.findViewById(R.id.tvHistoryMonth);

            TextView tvHistoryCost =
                    row.findViewById(R.id.tvHistoryCost);

            tvHistoryMonth.setText(bill.month);

            tvHistoryCost.setText(
                    String.format(Locale.getDefault(),
                            "RM %.2f", bill.finalCost)
            );

            return row;
        }
    }
}
