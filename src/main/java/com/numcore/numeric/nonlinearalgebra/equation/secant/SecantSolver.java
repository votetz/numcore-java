package com.numcore.numeric.nonlinearalgebra.equation.secant;

import com.numcore.numeric.nonlinearalgebra.equation.Equation;
import com.numcore.numeric.nonlinearalgebra.equation.RootResult;

import static com.numcore.numeric.nonlinearalgebra.equation.EquationSupport.*;

public final class SecantSolver {
    private SecantSolver() { }

    public static RootResult solve(Equation equation, double left, double right,
                                     double epsilon, int maxIterations) {
        double minimum = validateRootMethod(equation, left, right, epsilon, maxIterations);
        double previous = left;
        double x = right;
        for (int iteration = 1; iteration <= maxIterations; iteration++) {
            double fPrevious = equation.value(previous);
            double fCurrent = equation.value(x);
            double denominator = fCurrent - fPrevious;
            if (denominator == 0.0) return result(equation, x, iteration, false);
            double next = x - fCurrent * (x - previous) / denominator;
            if (!inside(next, left, right)) return result(equation, x, iteration, false);
            if (Math.abs(equation.value(next)) / minimum <= epsilon) {
                return result(equation, next, iteration, true);
            }
            previous = x;
            x = next;
        }
        return result(equation, x, maxIterations, false);
    }
}
