package com.example.electricitybillestimator;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class ListActivity extends BaseActivity {

    private ListView listView;
    private View tvEmpty;
    private DatabaseHelper dbHelper;
    private List<BillRecord> billList;
    private BillListAdapter adapter;

    public static final String EXTRA_RECORD_ID = "record_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("📋 Saved Records");
        }

        dbHelper = new DatabaseHelper(this);
        listView = findViewById(R.id.listViewBills);
        tvEmpty  = findViewById(R.id.tvEmpty);

        loadRecords();

        listView.setOnItemClickListener((parent, view, position, id) -> {
            BillRecord selected = billList.get(position);
            Intent intent = new Intent(ListActivity.this, DetailActivity.class);
            intent.putExtra(EXTRA_RECORD_ID, selected.getId());
            startActivity(intent);
        });
    }

    private void loadRecords() {
        billList = dbHelper.getAllBills();

        if (billList.isEmpty()) {
            listView.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            listView.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);
            adapter = new BillListAdapter(this, billList);
            listView.setAdapter(adapter);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecords();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}