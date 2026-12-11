package com.example.voltwisemy;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BillListActivity extends AppCompatActivity {

    private ListView listViewBills;
    private TextView tvEmptyState;
    private ImageButton btnBackFromList;
    private BillDatabaseHelper dbHelper;
    private List<BillRecord> billList = new ArrayList<>();
    private BillAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_list);

        dbHelper = new BillDatabaseHelper(this);
        listViewBills = findViewById(R.id.listViewBills);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        btnBackFromList = findViewById(R.id.btnBackFromList);

        btnBackFromList.setOnClickListener(v -> finish());

        adapter = new BillAdapter();
        listViewBills.setAdapter(adapter);

        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            BillRecord selected = billList.get(position);
            Intent intent = new Intent(BillListActivity.this, BillDetailActivity.class);
            intent.putExtra("bill_id", selected.id);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {
        billList = dbHelper.getAllBills();
        adapter.notifyDataSetChanged();
        tvEmptyState.setVisibility(billList.isEmpty() ? View.VISIBLE : View.GONE);
        listViewBills.setVisibility(billList.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private class BillAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return billList.size();
        }

        @Override
        public Object getItem(int position) {
            return billList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return billList.get(position).id;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View row = convertView;
            if (row == null) {
                row = LayoutInflater.from(BillListActivity.this)
                        .inflate(R.layout.item_bill_row, parent, false);
            }

            BillRecord item = billList.get(position);
            TextView tvMonth = row.findViewById(R.id.tvRowMonth);
            TextView tvFinalCost = row.findViewById(R.id.tvRowFinalCost);

            // Displays Month and Final Cost only in the ListView
            tvMonth.setText(item.month);
            tvFinalCost.setText(String.format(Locale.US, "RM %.2f", item.finalCost));

            return row;
        }
    }
}