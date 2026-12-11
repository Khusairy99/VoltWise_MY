package com.example.voltwisemy;

public class BillCalculator {

    public static class Result {
        public final double totalCharges;
        public final double finalCost;

        public Result(double totalCharges, double finalCost) {
            this.totalCharges = totalCharges;
            this.finalCost = finalCost;
        }
    }

    public static Result calculate(double units, double rebatePercent) {
        double remaining = units;
        double total = 0.0;

        // Block 1: First 200 kWh @ 21.8 sen (RM 0.218/kWh)
        double block1 = Math.max(0.0, Math.min(remaining, 200.0));
        total += block1 * 0.218;
        remaining -= block1;

        // Block 2: Next 100 kWh (201 - 300) @ 33.4 sen (RM 0.334/kWh)
        double block2 = Math.max(0.0, Math.min(remaining, 100.0));
        total += block2 * 0.334;
        remaining -= block2;

        // Block 3: Next 300 kWh (301 - 600) @ 51.6 sen (RM 0.516/kWh)
        double block3 = Math.max(0.0, Math.min(remaining, 300.0));
        total += block3 * 0.516;
        remaining -= block3;

        // Block 4: Next 400 kWh (601 - 1000) @ 54.6 sen (RM 0.546/kWh)
        double block4 = Math.max(0.0, Math.min(remaining, 400.0));
        total += block4 * 0.546;

        double discount = total * (rebatePercent / 100.0);
        double finalCost = total - discount;

        return new Result(total, finalCost);
    }
}