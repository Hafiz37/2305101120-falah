package com.example.modul_5;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Perhitungan dipisahkan agar rumus dapat diuji tanpa perangkat Android.
public final class PaintCalculator {
    private PaintCalculator() { }

    public static BigDecimal wallArea(BigDecimal length, BigDecimal width, BigDecimal height) {
        return length.add(width).multiply(height).multiply(new BigDecimal("2"));
    }

    public static BigDecimal liters(BigDecimal netArea, BigDecimal layers, BigDecimal coverage) {
        return netArea.multiply(layers).divide(coverage, 60, RoundingMode.HALF_UP);
    }

    public static BigDecimal cans(BigDecimal netArea, BigDecimal layers,
                                  BigDecimal coverage, BigDecimal canSize) {
        return netArea.multiply(layers).divide(coverage.multiply(canSize), 0, RoundingMode.CEILING);
    }
}
