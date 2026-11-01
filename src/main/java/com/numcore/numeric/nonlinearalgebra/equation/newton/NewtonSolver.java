package com.numcore.numeric.nonlinearalgebra.equation.newton;

import com.numcore.numeric.nonlinearalgebra.equation.Equation;
import com.numcore.numeric.nonlinearalgebra.equation.RootResult;

import static com.numcore.numeric.nonlinearalgebra.equation.EquationSupport.*;

public final class NewtonSolver {
    private NewtonSolver() { }

    public static RootResult solve(Equation equation, double left, double right,
                                     double initial, double epsilon, int maxIterations) {
        double minimum = validateRootMethod(equation, left, right, epsilon, maxIterations);
        if (!Double.isFinite(initial) || initial < left || initial > right) {
            throw new IllegalArgumentException("Initial point must be inside the interval");
        }
        double x = initial;
        for (int iteration = 1; iteration <= maxIterations; iteration++) {
            double derivative = equation.derivative(x);
            if (derivative == 0.0 || !Double.isFinite(derivative)) {
                return result(equation, x, iteration, false);
            }
            double next = x - equation.value(x) / derivative;
            if (!inside(next, left, right)) return result(equation, x, iteration, false);
            if (Math.abs(equation.value(next)) / minimum <= epsilon) {
                return result(equation, next, iteration, true);
            }
            x = next;
        }
        return result(equation, x, maxIterations, false);
    }
}
