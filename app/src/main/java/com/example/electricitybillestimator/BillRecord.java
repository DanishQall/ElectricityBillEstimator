package com.example.electricitybillestimator;

/**
 * BillRecord.java
 * Model class representing one electricity bill entry.
 * Stores all fields that go into the SQLite database.
 */
public class BillRecord {

    // ── Fields ────────────────────────────────────────────────────────────────
    private int    id;            // auto-increment primary key
    private String month;         // e.g. "January"
    private double units;         // kWh used (1 – 1000)
    private double totalCharges;  // computed total before rebate
    private double rebate;        // rebate percentage 0–5
    private double finalCost;     // total charges after rebate deduction

    // ── Constructors ──────────────────────────────────────────────────────────

    /** Full constructor (used when reading from database) */
    public BillRecord(int id, String month, double units,
                      double totalCharges, double rebate, double finalCost) {
        this.id           = id;
        this.month        = month;
        this.units        = units;
        this.totalCharges = totalCharges;
        this.rebate       = rebate;
        this.finalCost    = finalCost;
    }

    /** Constructor without id (used when inserting new record) */
    public BillRecord(String month, double units,
                      double totalCharges, double rebate, double finalCost) {
        this.month        = month;
        this.units        = units;
        this.totalCharges = totalCharges;
        this.rebate       = rebate;
        this.finalCost    = finalCost;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public int    getId()           { return id; }
    public void   setId(int id)     { this.id = id; }

    public String getMonth()              { return month; }
    public void   setMonth(String month)  { this.month = month; }

    public double getUnits()              { return units; }
    public void   setUnits(double units)  { this.units = units; }

    public double getTotalCharges()                   { return totalCharges; }
    public void   setTotalCharges(double totalCharges){ this.totalCharges = totalCharges; }

    public double getRebate()               { return rebate; }
    public void   setRebate(double rebate)  { this.rebate = rebate; }

    public double getFinalCost()                { return finalCost; }
    public void   setFinalCost(double finalCost){ this.finalCost = finalCost; }

    // ── toString (handy for debugging) ────────────────────────────────────────
    @Override
    public String toString() {
        return "BillRecord{id=" + id + ", month=" + month +
                ", units=" + units + ", totalCharges=" + totalCharges +
                ", rebate=" + rebate + ", finalCost=" + finalCost + "}";
    }
}
