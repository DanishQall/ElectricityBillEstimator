package com.example.electricitybillestimator;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.util.Locale;

public class MainActivity extends BaseActivity {

    // ── Views ─────────────────────────────────────────────────────────────────
    private Spinner           spinnerMonth;
    private TextInputLayout   tilUnits;
    private TextInputEditText etUnits;
    private SeekBar           seekBarRebate;
    private TextView          tvRebateValue;
    private MaterialButton    btnCalculate;
    private MaterialButton    btnSave;
    private MaterialButton    btnClear;

    // Result views
    private View     cardResult;
    private TextView tvBreakdown;
    private TextView tvTotalCharges;
    private TextView tvFinalCost;

    // Theme views
    private CardView headerCard;
    private CardView finalCostCard;
    private TextView tvSectionHeader;
    private TextView tvResultHeader;

    // ── State ─────────────────────────────────────────────────────────────────
    private DatabaseHelper dbHelper;
    private double  lastTotalCharges = 0.0;
    private double  lastFinalCost    = 0.0;
    private boolean hasResult        = false;

    private static final String[] MONTHS = {
            "Select Month", "January", "February", "March",    "April",
            "May",          "June",    "July",      "August",
            "September",    "October", "November",  "December"
    };

    // ─────────────────────────────────────────────────────────────────────────
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("⚡ Electricity Bill Estimator");
        }

        dbHelper = new DatabaseHelper(this);

        bindViews();
        setupMonthSpinner();
        setupRebateSeekBar();
        setupButtons();

        cardResult.setVisibility(View.GONE);
        applyFullTheme();

        Toast.makeText(this,
                "💡 Enter your electricity usage to estimate your bill.",
                Toast.LENGTH_LONG).show();
    }

    // ── Bind all views ────────────────────────────────────────────────────────
    private void bindViews() {
        spinnerMonth    = findViewById(R.id.spinnerMonth);
        tilUnits        = findViewById(R.id.tilUnits);
        etUnits         = findViewById(R.id.etUnits);
        seekBarRebate   = findViewById(R.id.seekBarRebate);
        tvRebateValue   = findViewById(R.id.tvRebateValue);
        btnCalculate    = findViewById(R.id.btnCalculate);
        btnSave         = findViewById(R.id.btnSave);
        btnClear        = findViewById(R.id.btnClear);
        cardResult      = findViewById(R.id.cardResult);
        tvBreakdown     = findViewById(R.id.tvBreakdown);
        tvTotalCharges  = findViewById(R.id.tvTotalCharges);
        tvFinalCost     = findViewById(R.id.tvFinalCost);
        headerCard      = findViewById(R.id.headerCard);
        finalCostCard   = findViewById(R.id.finalCostCard);
        tvSectionHeader = findViewById(R.id.tvSectionHeader);
        tvResultHeader  = findViewById(R.id.tvResultHeader);
    }

    // ── Month Spinner ─────────────────────────────────────────────────────────
    private void setupMonthSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, MONTHS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);
    }

    // ── Rebate SeekBar ────────────────────────────────────────────────────────
    private void setupRebateSeekBar() {
        seekBarRebate.setMax(5);
        seekBarRebate.setProgress(0);
        tvRebateValue.setText("Rebate: 0%");

        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvRebateValue.setText("Rebate: " + progress + "%");
                if (hasResult) recalculateWithNewRebate(progress);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    // ── Buttons ───────────────────────────────────────────────────────────────
    private void setupButtons() {
        btnCalculate.setOnClickListener(v -> performCalculation());
        btnSave.setOnClickListener(v -> saveToDatabase());
        btnClear.setOnClickListener(v -> clearAll());
    }

    // ── Apply full theme to all views ─────────────────────────────────────────
    private void applyFullTheme() {

        // Reload colors from ThemeManager
        loadThemeColors();

        int resultBgColor;
        int textPrimaryColor;

        if (isDarkRed) {
            resultBgColor    = getResources().getColor(R.color.colorResultBackground, null);
            textPrimaryColor = getResources().getColor(R.color.colorTextPrimary, null);
        } else {
            resultBgColor    = getResources().getColor(R.color.colorResultBackgroundYellow, null);
            textPrimaryColor = getResources().getColor(R.color.colorTextPrimaryYellow, null);
        }

        android.content.res.ColorStateList primaryStateList =
                android.content.res.ColorStateList.valueOf(primaryColor);

        // Base theme (action bar, status bar, background)
        applyBaseTheme();

        // Header card
        headerCard.setCardBackgroundColor(primaryColor);

        // Calculate button
        btnCalculate.setBackgroundTintList(primaryStateList);

        // Save button
        btnSave.setStrokeColor(primaryStateList);
        btnSave.setTextColor(primaryColor);

        // Clear button
        btnClear.setStrokeColor(primaryStateList);
        btnClear.setTextColor(primaryColor);

        // Result card background
        ((CardView) cardResult).setCardBackgroundColor(resultBgColor);

        // Final cost card
        finalCostCard.setCardBackgroundColor(primaryColor);

        // Section header text
        tvSectionHeader.setTextColor(primaryColor);

        // Rebate text
        tvRebateValue.setTextColor(primaryColor);

        // SeekBar
        seekBarRebate.setProgressTintList(primaryStateList);
        seekBarRebate.setThumbTintList(primaryStateList);

        // Result header text
        if (tvResultHeader != null) {
            tvResultHeader.setTextColor(primaryColor);
        }

        // Total charges text
        tvTotalCharges.setTextColor(textPrimaryColor);
    }

    // ── Calculate ─────────────────────────────────────────────────────────────
    private void performCalculation() {

        if (spinnerMonth.getSelectedItemPosition() == 0) {
            showError("⚠️ Please select a month.");
            return;
        }

        String unitsStr = etUnits.getText() != null
                ? etUnits.getText().toString().trim() : "";

        if (TextUtils.isEmpty(unitsStr)) {
            tilUnits.setError("⚠️ Please enter the number of units used.");
            etUnits.requestFocus();
            return;
        } else {
            tilUnits.setError(null);
        }

        double units;
        try {
            units = Double.parseDouble(unitsStr);
        } catch (NumberFormatException e) {
            tilUnits.setError("⚠️ Please enter a valid number.");
            etUnits.requestFocus();
            return;
        }

        if (units < 1 || units > 1000) {
            tilUnits.setError("⚠️ Units must be between 1 and 1000 kWh.");
            etUnits.requestFocus();
            return;
        } else {
            tilUnits.setError(null);
        }

        double rebate = seekBarRebate.getProgress();
        lastTotalCharges = BillCalculator.calculateTotalCharges(units);
        lastFinalCost    = BillCalculator.calculateFinalCost(lastTotalCharges, rebate);
        showResults(units, rebate);
        hasResult = true;
    }

    // ── Live recalculation ────────────────────────────────────────────────────
    private void recalculateWithNewRebate(int rebate) {
        String unitsStr = etUnits.getText() != null
                ? etUnits.getText().toString().trim() : "";
        if (TextUtils.isEmpty(unitsStr)) return;

        try {
            double units = Double.parseDouble(unitsStr);
            if (units < 1 || units > 1000) return;
            lastTotalCharges = BillCalculator.calculateTotalCharges(units);
            lastFinalCost    = BillCalculator.calculateFinalCost(lastTotalCharges, rebate);
            showResults(units, rebate);
        } catch (NumberFormatException ignored) {}
    }

    // ── Show results ──────────────────────────────────────────────────────────
    private void showResults(double units, double rebate) {
        cardResult.setVisibility(View.VISIBLE);
        applyFullTheme();

        tvBreakdown.setText(BillCalculator.getCalculationBreakdown(units));

        tvTotalCharges.setText(
                String.format(Locale.getDefault(),
                        "Total Charges: RM %.2f", lastTotalCharges));

        double rebateAmount = lastTotalCharges * (rebate / 100.0);
        String rebateNote = rebate > 0
                ? String.format(Locale.getDefault(),
                "\n(Rebate: RM%.2f × %.0f%% = −RM%.2f)",
                lastTotalCharges, rebate, rebateAmount)
                : "\n(No rebate applied)";

        tvFinalCost.setText(
                String.format(Locale.getDefault(),
                        "Final Cost: RM %.2f%s", lastFinalCost, rebateNote));
    }

    // ── Save to database ──────────────────────────────────────────────────────
    private void saveToDatabase() {
        if (!hasResult) {
            showError("⚠️ Please calculate first before saving.");
            return;
        }

        String month  = spinnerMonth.getSelectedItem().toString();
        double units  = Double.parseDouble(etUnits.getText().toString().trim());
        double rebate = seekBarRebate.getProgress();

        BillRecord record = new BillRecord(
                month, units, lastTotalCharges, rebate, lastFinalCost);

        long newId = dbHelper.insertBill(record);

        if (newId != -1) {
            Toast.makeText(this,
                    "✅ Bill saved successfully! (ID: " + newId + ")",
                    Toast.LENGTH_SHORT).show();
            btnSave.setEnabled(false);
            btnSave.setText("✅ Saved");
        } else {
            showError("❌ Failed to save bill. Please try again.");
        }
    }

    // ── Clear ─────────────────────────────────────────────────────────────────
    private void clearAll() {
        spinnerMonth.setSelection(0);
        etUnits.setText("");
        tilUnits.setError(null);
        seekBarRebate.setProgress(0);
        tvRebateValue.setText("Rebate: 0%");
        cardResult.setVisibility(View.GONE);
        hasResult        = false;
        lastTotalCharges = 0.0;
        lastFinalCost    = 0.0;
        btnSave.setEnabled(true);
        btnSave.setText("💾 Save Record");
        etUnits.requestFocus();
    }

    // ── Error dialog ──────────────────────────────────────────────────────────
    private void showError(String message) {
        new AlertDialog.Builder(this)
                .setTitle("Input Error")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    // ── Options Menu ──────────────────────────────────────────────────────────
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_records) {
            startActivity(new Intent(this, ListActivity.class));
            return true;
        } else if (id == R.id.menu_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        } else if (id == R.id.menu_help) {
            showHelpDialog();
            return true;
        } else if (id == R.id.menu_theme) {
            // Toggle and save theme
            isDarkRed = !isDarkRed;
            ThemeManager.saveTheme(this, isDarkRed);
            applyFullTheme();
            if (isDarkRed) {
                Toast.makeText(this, "🌙 Dark Red theme applied", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "☀️ Yellow theme applied", Toast.LENGTH_SHORT).show();
            }
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // ── Help dialog ───────────────────────────────────────────────────────────
    private void showHelpDialog() {
        String helpText =
                "HOW TO USE THIS APP\n\n" +
                        "1️⃣  Select the month from the dropdown.\n\n" +
                        "2️⃣  Enter electricity units used (1 – 1000 kWh).\n\n" +
                        "3️⃣  Slide the Rebate bar (0% to 5%).\n\n" +
                        "4️⃣  Tap CALCULATE to see your bill.\n\n" +
                        "5️⃣  Tap SAVE RECORD to store the result.\n\n" +
                        "6️⃣  Tap ⋮ menu → View Records to see saved bills.\n\n" +
                        "7️⃣  Tap ⋮ menu → Toggle Theme to switch colours.\n\n" +
                        "━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                        "TARIFF RATES (TNB Domestic)\n" +
                        "━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                        "  1 – 200 kWh : RM 0.218/kWh\n" +
                        "201 – 300 kWh : RM 0.334/kWh\n" +
                        "301 – 600 kWh : RM 0.516/kWh\n" +
                        "601 – 1000 kWh: RM 0.546/kWh";

        new AlertDialog.Builder(this)
                .setTitle("ℹ️ How to Use")
                .setMessage(helpText)
                .setPositiveButton("Got it!", null)
                .show();
    }

    // ── onResume ──────────────────────────────────────────────────────────────
    @Override
    protected void onResume() {
        super.onResume();
        if (!hasResult) {
            btnSave.setEnabled(true);
            btnSave.setText("💾 Save Record");
        }
        applyFullTheme();
    }
}