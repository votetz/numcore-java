package com.numcore.numeric.nonlinearalgebra.equation_system;

public final class TrigonometricSystem implements EquationSystem {
    @Override
    public double[] values(double x, double y) {
        return new double[]{Math.sin(x - 1) + y - 0.1,
                x - Math.sin(y + 1) - 0.8};
    }

    @Override
    public double[][] jacobian(double x, double y) {
        return new double[][]{{Math.cos(x - 1), 1},
                {1, -Math.cos(y + 1)}};
    }
}
