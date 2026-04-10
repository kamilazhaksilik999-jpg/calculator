package com.calc;

public class UnitConverter {

    public enum Category { LENGTH, WEIGHT }

    // ---------- LENGTH ----------
    // базовая единица: метр
    public static final String[] LENGTH_UNITS = {"м", "км", "мили", "футы", "дюймы"};
    private static final double[] TO_METER = {1.0, 1000.0, 1609.344, 0.3048, 0.0254};

    // ---------- WEIGHT ----------
    // базовая единица: килограмм
    public static final String[] WEIGHT_UNITS = {"кг", "г", "фунты", "унции", "стоун"};
    private static final double[] TO_KG = {1.0, 0.001, 0.453592, 0.0283495, 6.35029};

    public double convert(Category cat, double value, int fromIdx, int toIdx) {
        double[] factors = (cat == Category.LENGTH) ? TO_METER : TO_KG;
        double base = value * factors[fromIdx];
        return base / factors[toIdx];
    }
}