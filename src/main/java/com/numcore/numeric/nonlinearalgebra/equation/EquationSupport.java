package com.numcore.numeric.nonlinearalgebra.equation;

import java.util.Objects;

public final class EquationSupport {
    private EquationSupport() { }

    public static void validate(Equation equation, double left, double right,
                                 double epsilon, int maxIterations) {
        Objects.requireNonNull(equation, "equation");
        if (!Double.isFinite(left) || !Double.isFinite(right) || left >= right
                || !Double.isFinite(epsilon) || epsilon <= 0.0 || maxIterations <= 0) {
            throw new IllegalArgumentException("Invalid interval, tolerance, or iteration limit");
        }
    }

    public static double validateRootMethod(Equation equation, double left, double right,
                                               double epsilon, int maxIterations) {
        validate(equation, left, right, epsilon, maxIterations);
        requireBracket(equation.value(left), equation.value(right));
        double minimum = equation.minimumAbsoluteDerivative(left, right);
        if (!Double.isFinite(minimum) || minimum <= 0.0) {
            throw new IllegalArgumentException("A positive derivative bound is required");
        }
        return minimum;
    }

    public static void requireBracket(double fLeft, double fRight) {
        if (!Double.isFinite(fLeft) || !Double.isFinite(fRight)
                || Math.signum(fLeft) == Math.signum(fRight)) {
            throw new IllegalArgumentException("Function values must have opposite signs");
        }
    }

    public static RootResult result(Equation equation, double x, int iterations, boolean converged) {
        return new RootResult(x, iterations, converged, Math.abs(equation.value(x)));
    }

    public static boolean inside(double x, double left, double right) {
        return Double.isFinite(x) && x >= left && x <= right;
    }
}
