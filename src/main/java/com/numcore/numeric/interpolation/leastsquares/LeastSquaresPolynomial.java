package com.numcore.numeric.interpolation.leastsquares;

public record LeastSquaresPolynomial(double[] coefficients, double squaredError) {
    public LeastSquaresPolynomial {
        coefficients = coefficients.clone();
    }
    @Override public double[] coefficients() { return coefficients.clone(); }
    public double evaluate(double x) {
        double value = 0;
        for (int i = coefficients.length - 1; i >= 0; i--) value = value * x + coefficients[i];
        return value;
    }
}