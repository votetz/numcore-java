package com.numcore.numeric.nonlinearalgebra.equation_system.iteration;

import com.numcore.numeric.nonlinearalgebra.equation_system.EquationSystem;
import com.numcore.numeric.nonlinearalgebra.equation_system.SystemResult;

import static com.numcore.numeric.nonlinearalgebra.equation_system.SystemSolverSupport.*;

public final class SimpleIterationSolver {
    private SimpleIterationSolver() { }

    public static SystemResult solve(EquationSystem system, double x, double y,
                                                double contractionBound,
                                                double epsilon, int maxIterations) {
        validate(system, x, y, epsilon, maxIterations);
        if (!Double.isFinite(contractionBound) || contractionBound < 0 || contractionBound >= 1) {
            throw new IllegalArgumentException("Contraction bound must be in [0, 1)");
        }
        double[][] fixedJacobian = system.jacobian(x, y);
        for (int iteration = 1; iteration <= maxIterations; iteration++) {
            double[] next = step(system, x, y, fixedJacobian);
            double distance = Math.max(Math.abs(next[0] - x), Math.abs(next[1] - y));
            x = next[0];
            y = next[1];
            double residual = residual(system, x, y);
            if (contractionBound / (1 - contractionBound) * distance <= epsilon
                    && residual <= epsilon) {
                return new SystemResult(x, y, iteration, true, residual);
            }
        }
        return new SystemResult(x, y, maxIterations, false, residual(system, x, y));
    }
}
