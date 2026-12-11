package com.example.voltwisemy;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.slider.Slider;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private TextInputLayout tilUnits;
    private TextInputEditText etUnits;
    private Slider sliderRebate;
    private TextView tvRebateValue, tvTotalCharges, tvFinalCost;
    private Button btnCalculate, btnViewHistory;
    private ImageButton btnSavedBills, btnAbout;

    private BillDatabaseHelper dbHelper;

    private static final String[] MONTHS = {
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new BillDatabaseHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        tilUnits = findViewById(R.id.tilUnits);
        etUnits = findViewById(R.id.etUnits);
        sliderRebate = findViewById(R.id.sliderRebate);
        tvRebateValue = findViewById(R.id.tvRebateValue);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnViewHistory = findViewById(R.id.btnViewHistory);
        btnSavedBills = findViewById(R.id.btnSavedBills);
        btnAbout = findViewById(R.id.btnAbout);

        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                MONTHS
        );
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        tvRebateValue.setText(String.format(Locale.US, "%.1f%%", sliderRebate.getValue()));
        sliderRebate.addOnChangeListener((slider, value, fromUser) ->
                tvRebateValue.setText(String.format(Locale.US, "%.1f%%", value))
        );

        btnCalculate.setOnClickListener(v -> calculateAndSave());

        btnViewHistory.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, BillListActivity.class))
        );
        btnSavedBills.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, BillListActivity.class))
        );
        btnAbout.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AboutActivity.class))
        );
    }

    private void calculateAndSave() {
        tilUnits.setError(null);

        String rawUnits = etUnits.getText() != null ? etUnits.getText().toString().trim() : "";
        if (TextUtils.isEmpty(rawUnits)) {
            tilUnits.setError("Please enter electricity usage (1 - 1000 kWh)");
            etUnits.requestFocus();
            return;
        }

        double units;
        try {
            units = Double.parseDouble(rawUnits);
        } catch (NumberFormatException e) {
            tilUnits.setError("Invalid number format");
            etUnits.requestFocus();
            return;
        }

        if (units < 1.0 || units > 1000.0) {
            tilUnits.setError("Units must be between 1 and 1000 kWh");
            etUnits.requestFocus();
            return;
        }

        String selectedMonth = (String) spinnerMonth.getSelectedItem();
        double rebatePercent = sliderRebate.getValue();

        BillCalculator.Result result = BillCalculator.calculate(units, rebatePercent);

        tvTotalCharges.setText(String.format(Locale.US, "RM %.2f", result.totalCharges));
        tvFinalCost.setText(String.format(Locale.US, "RM %.2f", result.finalCost));

        long insertedId = dbHelper.insertBill(
                selectedMonth,
                units,
                rebatePercent,
                result.totalCharges,
                result.finalCost
        );

        if (insertedId != -1) {
            Toast.makeText(this, "Saved " + selectedMonth + " bill to local database", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to save bill", Toast.LENGTH_SHORT).show();
        }
    }
}