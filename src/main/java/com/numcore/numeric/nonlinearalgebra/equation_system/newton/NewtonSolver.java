package com.numcore.numeric.nonlinearalgebra.equation_system.newton;

import com.numcore.numeric.nonlinearalgebra.equation_system.EquationSystem;
import com.numcore.numeric.nonlinearalgebra.equation_system.SystemResult;

import static com.numcore.numeric.nonlinearalgebra.equation_system.SystemSolverSupport.*;

public final class NewtonSolver {
    private NewtonSolver() { }

    public static SystemResult solve(EquationSystem system, double x, double y,
                                      double epsilon, int maxIterations) {
        validate(system, x, y, epsilon, maxIterations);
        for (int iteration = 1; iteration <= maxIterations; iteration++) {
            double[] next = step(system, x, y, system.jacobian(x, y));
            double distance = Math.max(Math.abs(next[0] - x), Math.abs(next[1] - y));
            x = next[0];
            y = next[1];
            double residual = residual(system, x, y);
            if (distance <= epsilon && residual <= epsilon) {
                return new SystemResult(x, y, iteration, true, residual);
            }
        }
        return new SystemResult(x, y, maxIterations, false, residual(system, x, y));
    }
}
