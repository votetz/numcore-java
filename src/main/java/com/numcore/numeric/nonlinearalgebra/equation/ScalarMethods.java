package com.numcore.numeric.nonlinearalgebra.equation;

import com.numcore.numeric.nonlinearalgebra.equation.bisection.BisectionSolver;
import com.numcore.numeric.nonlinearalgebra.equation.iteration.SimpleIterationSolver;
import com.numcore.numeric.nonlinearalgebra.equation.chord.ChordSolver;
import com.numcore.numeric.nonlinearalgebra.equation.newton.NewtonSolver;
import com.numcore.numeric.nonlinearalgebra.equation.secant.SecantSolver;

public final class ScalarMethods {
    private ScalarMethods() { }

    public static RootResult bisection(Equation equation, double left, double right, double epsilon, int maxIterations) {
        return BisectionSolver.solve(equation, left, right, epsilon, maxIterations);
    }

    public static RootResult simpleIteration(Equation equation, double left, double right, double relaxation, double contractionBound, double epsilon, int maxIterations) {
        return SimpleIterationSolver.solve(equation, left, right, relaxation, contractionBound, epsilon, maxIterations);
    }

    public static RootResult chord(Equation equation, double left, double right, double fixed, double epsilon, int maxIterations) {
        return ChordSolver.solve(equation, left, right, fixed, epsilon, maxIterations);
    }

    public static RootResult newton(Equation equation, double left, double right, double initial, double epsilon, int maxIterations) {
        return NewtonSolver.solve(equation, left, right, initial, epsilon, maxIterations);
    }

    public static RootResult secant(Equation equation, double left, double right, double epsilon, int maxIterations) {
        return SecantSolver.solve(equation, left, right, epsilon, maxIterations);
    }

}
