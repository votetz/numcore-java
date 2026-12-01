package com.numcore.numeric.differentiation;

public record Derivatives(double first, double second) {
    public Derivatives {
        if (!Double.isFinite(first) || !Double.isFinite(second)) {
            throw new ArithmeticException("Non-finite derivative result");
        }
    }
}
