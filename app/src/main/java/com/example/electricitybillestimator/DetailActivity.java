package com.example.electricitybillestimator;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.util.Locale;

/**
 * DetailActivity.java
 * ─────────────────────────────────────────────────────────────────
 * Displays full details for a selected BillRecord.
 * Provides Edit and Delete functionality.
 *
 * DISPLAYS:
 *   • Month
 *   • Units used (kWh)
 *   • Total Charges
 *   • Rebate (%)
 *   • Final Cost
 *
 * ACTIONS:
 *   • Edit   – enables editing fields and recalculates
 *   • Delete – shows confirmation dialog then deletes record
 */
public class DetailActivity extends BaseActivity {

    // ── Views: Detail display mode ────────────────────────────────────────────
    private TextView tvDetailMonth;
    private TextView tvDetailUnits;
    private TextView tvDetailTotalCharges;
    private TextView tvDetailRebate;
    private TextView tvDetailFinalCost;
    private TextView tvDetailBreakdown;

    // ── Views: Edit mode ──────────────────────────────────────────────────────
    private View            layoutEditMode;
    private Spinner         spinnerEditMonth;
    private TextInputLayout tilEditUnits;
    private TextInputEditText etEditUnits;
    private SeekBar         seekBarEditRebate;
    private TextView        tvEditRebateValue;
    private TextView        tvEditTotalCharges;
    private TextView        tvEditFinalCost;

    // ── Buttons ───────────────────────────────────────────────────────────────
    private Button btnEdit;
    private Button btnSaveEdit;
    private Button btnCancelEdit;
    private Button btnDelete;

    // ── State ─────────────────────────────────────────────────────────────────
    private DatabaseHelper dbHelper;
    private BillRecord     currentRecord;
    private boolean        isEditMode = false;

    // Month names (must match MainActivity)
    private static final String[] MONTHS = {
            "January", "February", "March",    "April",
            "May",     "June",     "July",     "August",
            "September","October", "November", "December"
    };

    // ─────────────────────────────────────────────────────────────────────────
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        // Show back arrow
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("📄 Bill Details");
        }

        // Initialise database
        dbHelper = new DatabaseHelper(this);

        // Bind views
        bindViews();

        // Get the record id passed from ListActivity
        int recordId = getIntent().getIntExtra(ListActivity.EXTRA_RECORD_ID, -1);

        if (recordId == -1) {
            Toast.makeText(this, "Error: Record not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load record from database
        currentRecord = dbHelper.getBillById(recordId);

        if (currentRecord == null) {
            Toast.makeText(this, "Error: Record not found in database.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Display the record
        displayRecord(currentRecord);
        showViewMode();

        // Set up button listeners
        setupButtons();
    }

    // ── Bind all views ────────────────────────────────────────────────────────
    private void bindViews() {
        // View mode TextViews
        tvDetailMonth        = findViewById(R.id.tvDetailMonth);
        tvDetailUnits        = findViewById(R.id.tvDetailUnits);
        tvDetailTotalCharges = findViewById(R.id.tvDetailTotalCharges);
        tvDetailRebate       = findViewById(R.id.tvDetailRebate);
        tvDetailFinalCost    = findViewById(R.id.tvDetailFinalCost);
        tvDetailBreakdown    = findViewById(R.id.tvDetailBreakdown);

        // Edit mode views
        layoutEditMode      = findViewById(R.id.layoutEditMode);
        spinnerEditMonth    = findViewById(R.id.spinnerEditMonth);
        tilEditUnits        = findViewById(R.id.tilEditUnits);
        etEditUnits         = findViewById(R.id.etEditUnits);
        seekBarEditRebate   = findViewById(R.id.seekBarEditRebate);
        tvEditRebateValue   = findViewById(R.id.tvEditRebateValue);
        tvEditTotalCharges  = findViewById(R.id.tvEditTotalCharges);
        tvEditFinalCost     = findViewById(R.id.tvEditFinalCost);

        // Buttons
        btnEdit       = findViewById(R.id.btnEdit);
        btnSaveEdit   = findViewById(R.id.btnSaveEdit);
        btnCancelEdit = findViewById(R.id.btnCancelEdit);
        btnDelete     = findViewById(R.id.btnDelete);
    }

    // ── Display record in VIEW mode ───────────────────────────────────────────
    private void displayRecord(BillRecord record) {
        tvDetailMonth.setText("Month: " + record.getMonth());
        tvDetailUnits.setText(String.format(Locale.getDefault(),
                "Units Used: %.0f kWh", record.getUnits()));
        tvDetailTotalCharges.setText(String.format(Locale.getDefault(),
                "Total Charges: RM %.2f", record.getTotalCharges()));
        tvDetailRebate.setText(String.format(Locale.getDefault(),
                "Rebate: %.0f%%", record.getRebate()));
        tvDetailFinalCost.setText(String.format(Locale.getDefault(),
                "Final Cost: RM %.2f", record.getFinalCost()));
        tvDetailBreakdown.setText(
                BillCalculator.getCalculationBreakdown(record.getUnits()));
    }

    // ── Setup Edit mode spinner and seekbar with current values ───────────────
    private void prepareEditFields() {
        // Month spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, MONTHS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEditMonth.setAdapter(adapter);

        // Select the correct month
        for (int i = 0; i < MONTHS.length; i++) {
            if (MONTHS[i].equals(currentRecord.getMonth())) {
                spinnerEditMonth.setSelection(i);
                break;
            }
        }

        // Units
        etEditUnits.setText(String.format(Locale.getDefault(),
                "%.0f", currentRecord.getUnits()));

        // Rebate SeekBar
        seekBarEditRebate.setMax(5);
        seekBarEditRebate.setProgress((int) currentRecord.getRebate());
        tvEditRebateValue.setText("Rebate: " + (int) currentRecord.getRebate() + "%");

        // Show live charges
        updateEditPreview();

        // Live update on seekbar change
        seekBarEditRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvEditRebateValue.setText("Rebate: " + progress + "%");
                updateEditPreview();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    // ── Update the preview totals in Edit mode ────────────────────────────────
    private void updateEditPreview() {
        String unitsStr = etEditUnits.getText() != null
                ? etEditUnits.getText().toString().trim() : "";
        if (TextUtils.isEmpty(unitsStr)) return;

        try {
            double units  = Double.parseDouble(unitsStr);
            double rebate = seekBarEditRebate.getProgress();
            double total  = BillCalculator.calculateTotalCharges(units);
            double final_ = BillCalculator.calculateFinalCost(total, rebate);

            tvEditTotalCharges.setText(String.format(Locale.getDefault(),
                    "Total: RM %.2f", total));
            tvEditFinalCost.setText(String.format(Locale.getDefault(),
                    "Final: RM %.2f", final_));
        } catch (NumberFormatException ignored) {}
    }

    // ── Button listeners ──────────────────────────────────────────────────────
    private void setupButtons() {

        // EDIT button – switch to edit mode
        btnEdit.setOnClickListener(v -> {
            prepareEditFields();
            showEditMode();
        });

        // SAVE EDIT button – validate, recalculate, and update database
        btnSaveEdit.setOnClickListener(v -> saveEditedRecord());

        // CANCEL EDIT button – go back to view mode
        btnCancelEdit.setOnClickListener(v -> showViewMode());

        // DELETE button – confirm and delete
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    // ── Save edited record to database ────────────────────────────────────────
    private void saveEditedRecord() {

        // Validate units
        String unitsStr = etEditUnits.getText() != null
                ? etEditUnits.getText().toString().trim() : "";

        if (TextUtils.isEmpty(unitsStr)) {
            tilEditUnits.setError("⚠️ Please enter units.");
            return;
        }

        double units;
        try {
            units = Double.parseDouble(unitsStr);
        } catch (NumberFormatException e) {
            tilEditUnits.setError("⚠️ Invalid number.");
            return;
        }

        if (units < 1 || units > 1000) {
            tilEditUnits.setError("⚠️ Units must be between 1 and 1000.");
            return;
        }
        tilEditUnits.setError(null);

        String month  = spinnerEditMonth.getSelectedItem().toString();
        double rebate = seekBarEditRebate.getProgress();
        double total  = BillCalculator.calculateTotalCharges(units);
        double final_ = BillCalculator.calculateFinalCost(total, rebate);

        // Update the record
        currentRecord.setMonth(month);
        currentRecord.setUnits(units);
        currentRecord.setTotalCharges(total);
        currentRecord.setRebate(rebate);
        currentRecord.setFinalCost(final_);

        int rows = dbHelper.updateBill(currentRecord);

        if (rows > 0) {
            Toast.makeText(this, "✅ Record updated!", Toast.LENGTH_SHORT).show();
            displayRecord(currentRecord);
            showViewMode();
        } else {
            Toast.makeText(this, "❌ Update failed.", Toast.LENGTH_SHORT).show();
        }
    }

    // ── Confirm and execute delete ────────────────────────────────────────────
    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("🗑️ Delete Record")
                .setMessage("Are you sure you want to delete this bill record for "
                        + currentRecord.getMonth() + "? This cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    int rows = dbHelper.deleteBill(currentRecord.getId());
                    if (rows > 0) {
                        Toast.makeText(this,
                                "🗑️ Record deleted.", Toast.LENGTH_SHORT).show();
                        finish(); // go back to list
                    } else {
                        Toast.makeText(this,
                                "❌ Delete failed.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    // ── Show VIEW mode layout ─────────────────────────────────────────────────
    private void showViewMode() {
        isEditMode = false;
        // Show view-mode views
        tvDetailMonth.setVisibility(View.VISIBLE);
        tvDetailUnits.setVisibility(View.VISIBLE);
        tvDetailTotalCharges.setVisibility(View.VISIBLE);
        tvDetailRebate.setVisibility(View.VISIBLE);
        tvDetailFinalCost.setVisibility(View.VISIBLE);
        tvDetailBreakdown.setVisibility(View.VISIBLE);
        btnEdit.setVisibility(View.VISIBLE);
        btnDelete.setVisibility(View.VISIBLE);

        // Hide edit-mode views
        layoutEditMode.setVisibility(View.GONE);
        btnSaveEdit.setVisibility(View.GONE);
        btnCancelEdit.setVisibility(View.GONE);
    }

    // ── Show EDIT mode layout ─────────────────────────────────────────────────
    private void showEditMode() {
        isEditMode = true;
        // Hide view-mode views
        tvDetailMonth.setVisibility(View.GONE);
        tvDetailUnits.setVisibility(View.GONE);
        tvDetailTotalCharges.setVisibility(View.GONE);
        tvDetailRebate.setVisibility(View.GONE);
        tvDetailFinalCost.setVisibility(View.GONE);
        tvDetailBreakdown.setVisibility(View.GONE);
        btnEdit.setVisibility(View.GONE);
        btnDelete.setVisibility(View.GONE);

        // Show edit-mode views
        layoutEditMode.setVisibility(View.VISIBLE);
        btnSaveEdit.setVisibility(View.VISIBLE);
        btnCancelEdit.setVisibility(View.VISIBLE);
    }

    // ── Handle back arrow ─────────────────────────────────────────────────────
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            if (isEditMode) {
                // If in edit mode, go back to view mode instead
                showViewMode();
            } else {
                finish();
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ── Handle back button press ──────────────────────────────────────────────
    @Override
    public void onBackPressed() {
        if (isEditMode) {
            showViewMode();
        } else {
            super.onBackPressed();
        }
    }
}
