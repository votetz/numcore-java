package com.numcore.numeric.interpolation.chart;

import java.util.function.DoubleUnaryOperator;

public record ChartCurve(String name, DoubleUnaryOperator function) {
    public ChartCurve {
        if (name == null || name.isBlank() || function == null) {
            throw new IllegalArgumentException("Curve name and function are required");
        }
    }
}
