package com.numcore.numeric.nonlinearalgebra.equation;

public final class ExponentialQuadraticEquation implements Equation {
    @Override
    public double value(double x) {
        return Math.exp(-x) + x * x - 2;
    }

    @Override
    public double derivative(double x) {
        return 2 * x - Math.exp(-x);
    }

    @Override
    public double minimumAbsoluteDerivative(double left, double right) {
        double first = derivative(left), last = derivative(right);
        if (first <= 0 && last >= 0) return 0;
        return Math.min(Math.abs(first), Math.abs(last));
    }
}
