package com.example.easybill;

import java.util.Locale;

public class BillCalculator {
    public static double total(double units) {
        if (Double.isNaN(units) || Double.isInfinite(units) || units < 1 || units > 1000) {
            throw new IllegalArgumentException("Enter units from 1 to 1000.");
        }
        if (units <= 200) return units * 0.218;
        if (units <= 300) return 200 * 0.218 + (units - 200) * 0.334;
        if (units <= 600) return 200 * 0.218 + 100 * 0.334 + (units - 300) * 0.516;
        return 200 * 0.218 + 100 * 0.334 + 300 * 0.516 + (units - 600) * 0.546;
    }

    public static double finalCost(double units, double rebate) {
        if (Double.isNaN(rebate) || Double.isInfinite(rebate) || rebate < 0 || rebate > 5) throw new IllegalArgumentException("Rebate must be 0 to 5 percent.");
        double charges = total(units);
        return charges - charges * rebate / 100.0;
    }

    public static String money(double amount) {
        return String.format(Locale.US, "RM %.2f", amount);
    }
}