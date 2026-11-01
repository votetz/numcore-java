package com.numcore.numeric.nonlinearalgebra.equation_system;

import com.numcore.numeric.nonlinearalgebra.equation_system.iteration.SimpleIterationSolver;
import com.numcore.numeric.nonlinearalgebra.equation_system.newton.NewtonSolver;

public final class SystemMethods {
    private SystemMethods() { }

    public static SystemResult simpleIteration(EquationSystem system, double x, double y, double contractionBound, double epsilon, int maxIterations) {
        return SimpleIterationSolver.solve(system, x, y, contractionBound, epsilon, maxIterations);
    }

    public static SystemResult newton(EquationSystem system, double x, double y, double epsilon, int maxIterations) {
        return NewtonSolver.solve(system, x, y, epsilon, maxIterations);
    }

}
