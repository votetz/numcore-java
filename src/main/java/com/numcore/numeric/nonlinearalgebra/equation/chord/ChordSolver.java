package com.numcore.numeric.nonlinearalgebra.equation.chord;

import com.numcore.numeric.nonlinearalgebra.equation.Equation;
import com.numcore.numeric.nonlinearalgebra.equation.RootResult;

import static com.numcore.numeric.nonlinearalgebra.equation.EquationSupport.*;

public final class ChordSolver {
    private ChordSolver() { }

    public static RootResult solve(Equation equation, double left, double right,
                                    double fixed, double epsilon, int maxIterations) {
        double minimum = validateRootMethod(equation, left, right, epsilon, maxIterations);
        if (fixed != left && fixed != right) {
            throw new IllegalArgumentException("The fixed point must be an interval endpoint");
        }
        double x = fixed == left ? right : left;
        double fFixed = equation.value(fixed);
        for (int iteration = 1; iteration <= maxIterations; iteration++) {
            double denominator = fFixed - equation.value(x);
            if (denominator == 0.0) return result(equation, x, iteration, false);
            double next = x - equation.value(x) * (fixed - x) / denominator;
            if (!inside(next, left, right)) return result(equation, x, iteration, false);
            if (Math.abs(equation.value(next)) / minimum <= epsilon) {
                return result(equation, next, iteration, true);
            }
            x = next;
        }
        return result(equation, x, maxIterations, false);
    }
}
