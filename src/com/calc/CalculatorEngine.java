package com.calc;

public class CalculatorEngine {

    public double evaluate(double a, String op, double b) {
        return switch (op) {
            case "+"  -> a + b;
            case "−"  -> a - b;
            case "×"  -> a * b;
            case "÷"  -> {
                if (b == 0) throw new ArithmeticException("Деление на ноль");
                yield a / b;
            }
            default -> throw new IllegalArgumentException("Неизвестная операция: " + op);
        };
    }

    public double sin(double deg)  { return Math.sin(Math.toRadians(deg)); }
    public double cos(double deg)  { return Math.cos(Math.toRadians(deg)); }
    public double tan(double deg)  {
        if (deg % 180 == 90) throw new ArithmeticException("tan не определён");
        return Math.tan(Math.toRadians(deg));
    }
    public double log10(double x)  {
        if (x <= 0) throw new ArithmeticException("Аргумент log должен быть > 0");
        return Math.log10(x);
    }
    public double ln(double x)    {
        if (x <= 0) throw new ArithmeticException("Аргумент ln должен быть > 0");
        return Math.log(x);
    }
    public double sqrt(double x)  {
        if (x < 0) throw new ArithmeticException("Отрицательный аргумент √");
        return Math.sqrt(x);
    }
    public double pow(double a, double b) { return Math.pow(a, b); }

    public String formatResult(double v) {
        if (Double.isNaN(v))      return "Ошибка";
        if (Double.isInfinite(v)) return "∞";
        if (v == (long) v)        return String.valueOf((long) v);
        return String.format("%.8f", v).replaceAll("0+$", "").replaceAll("\\.$", "");
    }
}