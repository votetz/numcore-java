package com.numcore.numeric.nonlinearalgebra.equation.iteration;

import com.numcore.numeric.nonlinearalgebra.equation.Equation;
import com.numcore.numeric.nonlinearalgebra.equation.RootResult;

import static com.numcore.numeric.nonlinearalgebra.equation.EquationSupport.*;

public final class SimpleIterationSolver {
    private SimpleIterationSolver() { }

    public static RootResult solve(Equation equation, double left, double right,
                                               double relaxation, double contractionBound,
                                               double epsilon, int maxIterations) {
        double minimum = validateRootMethod(equation, left, right, epsilon, maxIterations);
        if (!Double.isFinite(relaxation) || !Double.isFinite(contractionBound)
                || contractionBound < 0.0 || contractionBound >= 1.0) {
            throw new IllegalArgumentException("A finite relaxation and contraction bound below 1 are required");
        }
        double x = (left + right) / 2.0;
        for (int iteration = 1; iteration <= maxIterations; iteration++) {
            double next = x - relaxation * equation.value(x);
            if (!Double.isFinite(next) || next < left || next > right) {
                return result(equation, x, iteration, false);
            }
            double errorBound = contractionBound / (1.0 - contractionBound) * Math.abs(next - x);
            if (errorBound <= epsilon && Math.abs(equation.value(next)) / minimum <= epsilon) {
                return result(equation, next, iteration, true);
            }
            x = next;
        }
        return result(equation, x, maxIterations, false);
    }
}
