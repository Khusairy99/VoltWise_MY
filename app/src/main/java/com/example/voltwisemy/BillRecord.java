package com.example.voltwisemy;

public class BillRecord {
    public final int id;
    public final String month;
    public final double units;
    public final double rebate;
    public final double totalCharges;
    public final double finalCost;

    public BillRecord(int id, String month, double units, double rebate, double totalCharges, double finalCost) {
        this.id = id;
        this.month = month;
        this.units = units;
        this.rebate = rebate;
        this.totalCharges = totalCharges;
        this.finalCost = finalCost;
    }
}