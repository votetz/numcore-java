package com.numcore.numeric.nonlinearalgebra.equation_system;

public interface EquationSystem {
    double[] values(double x, double y);
    double[][] jacobian(double x, double y);
}
