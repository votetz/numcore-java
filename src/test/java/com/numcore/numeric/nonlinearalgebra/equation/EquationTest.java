package com.numcore.numeric.nonlinearalgebra.equation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EquationTest {
    private final Equation equation = new ExponentialQuadraticEquation();

    @Test
    void fiveMethodsFindBothRoots() {
        checkRoots(-0.6, -0.5, -0.35, -0.53727444918);
        checkRoots(1.3, 1.4, 0.42, 1.31597377781);
    }

    @Test
    void solversAreReusableForAnotherEquation() {
        Equation another = new Equation() {
            public double value(double x) { return x * x - 2; }
            public double derivative(double x) { return 2 * x; }
            public double minimumAbsoluteDerivative(double a, double b) { return 2 * a; }
        };
        RootResult result = ScalarMethods.newton(another, 1.4, 1.5, 1.5, 1e-6, 100);
        assertTrue(result.converged());
        assertEquals(Math.sqrt(2), result.value(), 1e-6);
    }

    @Test
    void iterationLimitAndInvalidBracketAreReported() {
        RootResult result = ScalarMethods.bisection(equation, -0.6, -0.5, 1e-6, 1);
        assertFalse(result.converged());
        assertEquals(1, result.iterations());
        assertThrows(IllegalArgumentException.class,
                () -> ScalarMethods.bisection(equation, -0.6, 1.4, 1e-6, 100));
    }

    private void checkRoots(double left, double right, double relaxation, double expected) {
        double fixed = left < 0 ? left : right;
        RootResult[] results = {
                ScalarMethods.bisection(equation, left, right, 1e-6, 100),
                ScalarMethods.simpleIteration(equation, left, right, relaxation, 0.073, 1e-6, 100),
                ScalarMethods.chord(equation, left, right, fixed, 1e-6, 100),
                ScalarMethods.newton(equation, left, right, fixed, 1e-6, 100),
                ScalarMethods.secant(equation, left, right, 1e-6, 100)
        };
        for (RootResult result : results) {
            assertTrue(result.converged(), result.toString());
            assertEquals(expected, result.value(), 1e-6);
        }
    }
}
