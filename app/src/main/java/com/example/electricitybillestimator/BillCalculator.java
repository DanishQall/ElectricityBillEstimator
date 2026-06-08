package com.example.electricitybillestimator;

/**
 * BillCalculator.java
 * Contains all electricity bill calculation logic.
 *
 * TARIFF BLOCKS (TNB domestic tariff):
 * ┌──────────────────────────────────┬──────────────────┐
 * │ Block                            │ Rate (RM/kWh)    │
 * ├──────────────────────────────────┼──────────────────┤
 * │ First 200 kWh  (1 – 200)         │ 0.218            │
 * │ Next  100 kWh  (201 – 300)       │ 0.334            │
 * │ Next  300 kWh  (301 – 600)       │ 0.516            │
 * │ Next  300 kWh  (601 – 1000)      │ 0.546            │
 * └──────────────────────────────────┴──────────────────┘
 *
 * FINAL COST FORMULA:
 *   finalCost = totalCharges - (totalCharges × rebate%)
 */
public class BillCalculator {

    // ── Tariff rates (RM per kWh) ─────────────────────────────────────────────
    private static final double RATE_BLOCK_1 = 0.218;   // 1   – 200  kWh
    private static final double RATE_BLOCK_2 = 0.334;   // 201 – 300  kWh
    private static final double RATE_BLOCK_3 = 0.516;   // 301 – 600  kWh
    private static final double RATE_BLOCK_4 = 0.546;   // 601 – 1000 kWh

    // ── Block thresholds ──────────────────────────────────────────────────────
    private static final double BLOCK_1_LIMIT = 200;
    private static final double BLOCK_2_LIMIT = 300;
    private static final double BLOCK_3_LIMIT = 600;
    private static final double BLOCK_4_LIMIT = 1000;

    // ══════════════════════════════════════════════════════════════════════════
    /**
     * Calculates the total electricity charges using progressive block billing.
     *
     * EXAMPLE (467 kWh):
     *   Block 1 → 200 × 0.218 = 43.60
     *   Block 2 → 100 × 0.334 = 33.40
     *   Block 3 → 167 × 0.516 = 86.172
     *   Total   → RM 163.172
     *
     * @param units kWh used (must be 1 – 1000)
     * @return total charges in RM before rebate
     */
    public static double calculateTotalCharges(double units) {
        double total = 0.0;

        if (units <= 0) return 0.0;  // safety guard

        // ── Block 1: first 200 kWh ────────────────────────────────────────────
        if (units <= BLOCK_1_LIMIT) {
            // All usage falls in block 1
            total += units * RATE_BLOCK_1;
        } else {
            // Full block 1 used
            total += BLOCK_1_LIMIT * RATE_BLOCK_1;

            // ── Block 2: next 100 kWh (201–300) ──────────────────────────────
            double remainingAfterBlock1 = units - BLOCK_1_LIMIT;

            if (remainingAfterBlock1 <= (BLOCK_2_LIMIT - BLOCK_1_LIMIT)) {
                // Stays within block 2
                total += remainingAfterBlock1 * RATE_BLOCK_2;
            } else {
                // Full block 2 used
                total += (BLOCK_2_LIMIT - BLOCK_1_LIMIT) * RATE_BLOCK_2;

                // ── Block 3: next 300 kWh (301–600) ──────────────────────────
                double remainingAfterBlock2 = units - BLOCK_2_LIMIT;

                if (remainingAfterBlock2 <= (BLOCK_3_LIMIT - BLOCK_2_LIMIT)) {
                    // Stays within block 3
                    total += remainingAfterBlock2 * RATE_BLOCK_3;
                } else {
                    // Full block 3 used
                    total += (BLOCK_3_LIMIT - BLOCK_2_LIMIT) * RATE_BLOCK_3;

                    // ── Block 4: next 300 kWh (601–1000) ─────────────────────
                    double remainingAfterBlock3 = units - BLOCK_3_LIMIT;

                    // Cap at block 4 limit (max 1000 kWh)
                    double block4Usage = Math.min(
                            remainingAfterBlock3,
                            BLOCK_4_LIMIT - BLOCK_3_LIMIT
                    );
                    total += block4Usage * RATE_BLOCK_4;
                }
            }
        }

        return total;
    }

    // ══════════════════════════════════════════════════════════════════════════
    /**
     * Calculates the final cost after applying rebate.
     *
     * FORMULA:
     *   finalCost = totalCharges - (totalCharges × rebatePercent / 100)
     *
     * EXAMPLE:
     *   totalCharges = 32.00, rebate = 5%
     *   finalCost    = 32.00 - (32.00 × 0.05) = RM 30.40
     *
     * @param totalCharges amount before rebate
     * @param rebatePercent rebate percentage (0–5)
     * @return final cost after rebate deduction
     */
    public static double calculateFinalCost(double totalCharges, double rebatePercent) {
        double rebateAmount = totalCharges * (rebatePercent / 100.0);
        return totalCharges - rebateAmount;
    }

    // ══════════════════════════════════════════════════════════════════════════
    /**
     * Builds a human-readable breakdown string for display on the UI.
     * Shows exactly which blocks were used and what each cost.
     *
     * @param units kWh used
     * @return multi-line breakdown string
     */
    public static String getCalculationBreakdown(double units) {
        StringBuilder sb = new StringBuilder();

        if (units <= 0) return "No units entered.";

        sb.append("📊 Calculation Breakdown:\n");
        sb.append("─────────────────────────────\n");

        if (units <= BLOCK_1_LIMIT) {
            // Only block 1
            sb.append(String.format("Block 1: %.0f kWh × RM0.218 = RM%.3f\n",
                    units, units * RATE_BLOCK_1));

        } else {
            // Full block 1
            sb.append(String.format("Block 1: 200 kWh × RM0.218 = RM%.3f\n",
                    200 * RATE_BLOCK_1));

            double rem1 = units - BLOCK_1_LIMIT;

            if (units <= BLOCK_2_LIMIT) {
                // Partial block 2
                sb.append(String.format("Block 2: %.0f kWh × RM0.334 = RM%.3f\n",
                        rem1, rem1 * RATE_BLOCK_2));

            } else {
                // Full block 2
                sb.append(String.format("Block 2: 100 kWh × RM0.334 = RM%.3f\n",
                        100 * RATE_BLOCK_2));

                double rem2 = units - BLOCK_2_LIMIT;

                if (units <= BLOCK_3_LIMIT) {
                    // Partial block 3
                    sb.append(String.format("Block 3: %.0f kWh × RM0.516 = RM%.3f\n",
                            rem2, rem2 * RATE_BLOCK_3));

                } else {
                    // Full block 3
                    sb.append(String.format("Block 3: 300 kWh × RM0.516 = RM%.3f\n",
                            300 * RATE_BLOCK_3));

                    double rem3 = units - BLOCK_3_LIMIT;
                    double b4   = Math.min(rem3, 400);
                    sb.append(String.format("Block 4: %.0f kWh × RM0.546 = RM%.3f\n",
                            b4, b4 * RATE_BLOCK_4));
                }
            }
        }

        sb.append("─────────────────────────────");
        return sb.toString();
    }
}
