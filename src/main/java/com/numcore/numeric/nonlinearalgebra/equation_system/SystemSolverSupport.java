package com.numcore.numeric.nonlinearalgebra.equation_system;

import com.numcore.numeric.linearalgebra.gaussian.impl.GaussianEliminationSolver;
import com.numcore.numeric.linearalgebra.matrix.impl.RectangleArrayMatrix;
import com.numcore.numeric.linearalgebra.vector.Vector;
import com.numcore.numeric.linearalgebra.vector.impl.ArrayVector;

import java.util.Objects;

public final class SystemSolverSupport {
    private static final GaussianEliminationSolver GAUSSIAN = new GaussianEliminationSolver();

    private SystemSolverSupport() { }

    public static double[] step(EquationSystem system, double x, double y, double[][] jacobian) {
        Vector correction = GAUSSIAN.solve(new RectangleArrayMatrix(jacobian),
                new ArrayVector(system.values(x, y)));
        double nextX = x - correction.get(0), nextY = y - correction.get(1);
        if (!Double.isFinite(nextX) || !Double.isFinite(nextY)) {
            throw new ArithmeticException("Iteration produced a non-finite value");
        }
        return new double[]{nextX, nextY};
    }

    public static double residual(EquationSystem system, double x, double y) {
        double[] values = system.values(x, y);
        if (values.length != 2) throw new IllegalArgumentException("Expected two equations");
        return Math.max(Math.abs(values[0]), Math.abs(values[1]));
    }

    public static void validate(EquationSystem system, double x, double y,
                                 double epsilon, int maxIterations) {
        Objects.requireNonNull(system, "system");
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(epsilon)
                || epsilon <= 0 || maxIterations <= 0) {
            throw new IllegalArgumentException("Invalid initial point, tolerance, or iteration limit");
        }
    }
}
