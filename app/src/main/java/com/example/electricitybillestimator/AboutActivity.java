package com.example.electricitybillestimator;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import com.google.android.material.button.MaterialButton;

public class AboutActivity extends BaseActivity {

    private static final String STUDENT_NAME   = "MOHAMMAD DANISH HAIQAL BIN MOHAMMAD NIZAN";
    private static final String STUDENT_ID     = "2025179525";
    private static final String COURSE_CODE    = "ICT602";
    private static final String COURSE_NAME    = "MOBILE TECHNOLOGY";
    private static final String GITHUB_URL     = "https://github.com/DanishQall/ElectricityBillEstimator";
    private static final String COPYRIGHT_YEAR = "2026";

    // ── Views ─────────────────────────────────────────────────────────────────
    private CardView   profileCard;
    private CardView   infoCard;
    private CardView   instructionCard;
    private TextView   tvName;
    private TextView   tvStudentId;
    private TextView   tvCourseCode;
    private TextView   tvCourseName;
    private TextView   tvCopyright;
    private TextView   tvInstructions;
    private TextView   tvProfileTitle;
    private TextView   tvProfileSubtitle;
    private TextView   tvInfoHeader;
    private TextView   tvInstructionHeader;
    private MaterialButton btnGithub;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("ℹ️ About");
        }

        bindViews();
        populateContent();
        applyAboutTheme();
    }

    // ── Bind views ────────────────────────────────────────────────────────────
    private void bindViews() {
        profileCard        = findViewById(R.id.profileCard);
        infoCard           = findViewById(R.id.infoCard);
        instructionCard    = findViewById(R.id.instructionCard);
        tvName             = findViewById(R.id.tvAboutName);
        tvStudentId        = findViewById(R.id.tvAboutStudentId);
        tvCourseCode       = findViewById(R.id.tvAboutCourseCode);
        tvCourseName       = findViewById(R.id.tvAboutCourseName);
        tvCopyright        = findViewById(R.id.tvAboutCopyright);
        tvInstructions     = findViewById(R.id.tvAboutInstructions);
        tvProfileTitle     = findViewById(R.id.tvProfileTitle);
        tvProfileSubtitle  = findViewById(R.id.tvProfileSubtitle);
        tvInfoHeader       = findViewById(R.id.tvInfoHeader);
        tvInstructionHeader= findViewById(R.id.tvInstructionHeader);
        btnGithub          = findViewById(R.id.btnGithub);
    }

    // ── Populate text content ─────────────────────────────────────────────────
    private void populateContent() {
        tvName.setText("👤 " + STUDENT_NAME);
        tvStudentId.setText("🪪 Student ID: " + STUDENT_ID);
        tvCourseCode.setText("📚 Course Code: " + COURSE_CODE);
        tvCourseName.setText("📖 Course Name: " + COURSE_NAME);
        tvCopyright.setText("© " + COPYRIGHT_YEAR + " " + STUDENT_NAME
                + ". All rights reserved.");
        tvInstructions.setText(buildInstructions());

        btnGithub.setOnClickListener(v -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse(GITHUB_URL));
            startActivity(browserIntent);
        });
    }

    // ── Apply theme to all about page views ───────────────────────────────────
    private void applyAboutTheme() {

        // Reload colors
        loadThemeColors();

        android.content.res.ColorStateList primaryStateList =
                android.content.res.ColorStateList.valueOf(primaryColor);

        // Profile card (top banner)
        profileCard.setCardBackgroundColor(primaryColor);

        // GitHub button
        btnGithub.setBackgroundTintList(primaryStateList);

        // Info card header text
        tvInfoHeader.setTextColor(primaryColor);

        // Instruction card header text
        tvInstructionHeader.setTextColor(primaryColor);

        // Base theme (action bar, status bar, background)
        applyBaseTheme();
    }

    // ── Build instructions text ───────────────────────────────────────────────
    private String buildInstructions() {
        return
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                        "        HOW TO USE THE APP\n" +
                        "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n" +
                        "STEP 1 – Select Month\n" +
                        "  Tap the dropdown and choose billing month.\n\n" +
                        "STEP 2 – Enter Units Used\n" +
                        "  Type kWh consumed (min 1, max 1000).\n\n" +
                        "STEP 3 – Set Rebate Percentage\n" +
                        "  Drag the slider to set rebate (0% to 5%).\n\n" +
                        "STEP 4 – Calculate\n" +
                        "  Tap CALCULATE to see your estimated bill.\n\n" +
                        "STEP 5 – Save Record\n" +
                        "  Tap SAVE RECORD to store in local database.\n\n" +
                        "STEP 6 – View All Records\n" +
                        "  Tap ⋮ menu → View Records.\n\n" +
                        "STEP 7 – View / Edit / Delete\n" +
                        "  Tap any row to see full details.\n" +
                        "  Use EDIT or DELETE buttons.\n\n" +
                        "STEP 8 – Toggle Theme\n" +
                        "  Tap ⋮ menu → Toggle Theme to switch\n" +
                        "  between Dark Red and Yellow themes.\n\n" +
                        "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                        "        ELECTRICITY TARIFF RATES\n" +
                        "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n" +
                        "  Block 1 :   1–200  kWh → RM 0.218/kWh\n" +
                        "  Block 2 : 201–300  kWh → RM 0.334/kWh\n" +
                        "  Block 3 : 301–600  kWh → RM 0.516/kWh\n" +
                        "  Block 4 : 601–1000 kWh → RM 0.546/kWh\n\n" +
                        "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                        "        FINAL COST FORMULA\n" +
                        "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n" +
                        "  Final Cost = Total − (Total × Rebate%)\n\n" +
                        "  Example (5% rebate on RM32.00):\n" +
                        "  = 32.00 − (32.00 × 0.05) = RM 30.40";
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyAboutTheme();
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