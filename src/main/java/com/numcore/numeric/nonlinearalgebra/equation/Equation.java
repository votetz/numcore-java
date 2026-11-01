package com.numcore.numeric.nonlinearalgebra.equation;

public interface Equation {
    double value(double x);
    double derivative(double x);
    double minimumAbsoluteDerivative(double left, double right);
}
