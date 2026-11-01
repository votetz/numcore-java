package com.numcore.numeric.nonlinearalgebra.equation.bisection;

import com.numcore.numeric.nonlinearalgebra.equation.Equation;
import com.numcore.numeric.nonlinearalgebra.equation.RootResult;

import static com.numcore.numeric.nonlinearalgebra.equation.EquationSupport.*;

public final class BisectionSolver {
    private BisectionSolver() { }

    public static RootResult solve(Equation equation, double left, double right,
                                        double epsilon, int maxIterations) {
        validate(equation, left, right, epsilon, maxIterations);
        double fLeft = equation.value(left);
        double fRight = equation.value(right);
        if (fLeft == 0.0) return result(equation, left, 0, true);
        if (fRight == 0.0) return result(equation, right, 0, true);
        requireBracket(fLeft, fRight);

        double middle = (left + right) / 2.0;
        for (int iteration = 1; iteration <= maxIterations; iteration++) {
            middle = (left + right) / 2.0;
            double fMiddle = equation.value(middle);
            if (fMiddle == 0.0) return result(equation, middle, iteration, true);
            if (Math.signum(fLeft) != Math.signum(fMiddle)) {
                right = middle;
            } else {
                left = middle;
                fLeft = fMiddle;
            }
            double estimate = (left + right) / 2.0;
            if ((right - left) / 2.0 <= epsilon) {
                return result(equation, estimate, iteration, true);
            }
        }
        return result(equation, (left + right) / 2.0, maxIterations, false);
    }
}
