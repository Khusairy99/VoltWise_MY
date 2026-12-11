package com.example.voltwisemy;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Arrays;
import java.util.Locale;

public class BillDetailActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private TextInputLayout tilUnits, tilRebate;
    private TextInputEditText etUnits, etRebate;
    private TextView tvTotalCharges, tvFinalCost;
    private Button btnUpdate, btnDelete;
    private ImageButton btnBack;

    private BillDatabaseHelper dbHelper;
    private int billId = -1;

    private static final String[] MONTHS = {
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_detail);

        dbHelper = new BillDatabaseHelper(this);
        billId = getIntent().getIntExtra("bill_id", -1);

        spinnerMonth = findViewById(R.id.spinnerDetailMonth);
        tilUnits = findViewById(R.id.tilDetailUnits);
        tilRebate = findViewById(R.id.tilDetailRebate);
        etUnits = findViewById(R.id.etDetailUnits);
        etRebate = findViewById(R.id.etDetailRebate);
        tvTotalCharges = findViewById(R.id.tvDetailTotalCharges);
        tvFinalCost = findViewById(R.id.tvDetailFinalCost);
        btnUpdate = findViewById(R.id.btnUpdateBill);
        btnDelete = findViewById(R.id.btnDeleteBill);
        btnBack = findViewById(R.id.btnBackFromDetail);

        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                MONTHS
        );
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        btnBack.setOnClickListener(v -> finish());
        btnUpdate.setOnClickListener(v -> updateRecord());
        btnDelete.setOnClickListener(v -> deleteRecord());

        loadBillDetails();
    }

    private void loadBillDetails() {
        BillRecord record = dbHelper.getBillById(billId);
        if (record == null) {
            Toast.makeText(this, "Record not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        int monthIndex = Arrays.asList(MONTHS).indexOf(record.month);
        if (monthIndex >= 0) {
            spinnerMonth.setSelection(monthIndex);
        }

        etUnits.setText(String.valueOf(record.units));
        etRebate.setText(String.valueOf(record.rebate));
        tvTotalCharges.setText(String.format(Locale.US, "Total Charges: RM %.2f", record.totalCharges));
        tvFinalCost.setText(String.format(Locale.US, "Final Cost: RM %.2f", record.finalCost));
    }

    private void updateRecord() {
        tilUnits.setError(null);
        tilRebate.setError(null);

        String rawUnits = etUnits.getText() != null ? etUnits.getText().toString().trim() : "";
        String rawRebate = etRebate.getText() != null ? etRebate.getText().toString().trim() : "";

        if (TextUtils.isEmpty(rawUnits)) {
            tilUnits.setError("Units required (1 - 1000 kWh)");
            return;
        }
        if (TextUtils.isEmpty(rawRebate)) {
            tilRebate.setError("Rebate required (0 - 5%)");
            return;
        }

        double units;
        double rebate;
        try {
            units = Double.parseDouble(rawUnits);
            rebate = Double.parseDouble(rawRebate);
        } catch (NumberFormatException e) {
            tilUnits.setError("Enter valid numbers");
            return;
        }

        if (units < 1.0 || units > 1000.0) {
            tilUnits.setError("Units must be between 1 and 1000 kWh");
            return;
        }
        if (rebate < 0.0 || rebate > 5.0) {
            tilRebate.setError("Rebate must be between 0% and 5%");
            return;
        }

        String month = (String) spinnerMonth.getSelectedItem();
        BillCalculator.Result result = BillCalculator.calculate(units, rebate);

        int updatedRows = dbHelper.updateBill(
                billId,
                month,
                units,
                rebate,
                result.totalCharges,
                result.finalCost
        );

        if (updatedRows > 0) {
            tvTotalCharges.setText(String.format(Locale.US, "Total Charges: RM %.2f", result.totalCharges));
            tvFinalCost.setText(String.format(Locale.US, "Final Cost: RM %.2f", result.finalCost));
            Toast.makeText(this, "Bill updated", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteRecord() {
        int deletedRows = dbHelper.deleteBill(billId);
        if (deletedRows > 0) {
            Toast.makeText(this, "Bill deleted", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
        }
    }
}