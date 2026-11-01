package com.numcore.numeric.nonlinearalgebra.equation_system;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EquationSystemTest {
    private final EquationSystem system = new TrigonometricSystem();

    @Test
    void bothMethodsFindTheSolution() {
        SystemResult simple = SystemMethods.simpleIteration(system, 1.4, -0.3, 0.063, 1e-5, 100);
        SystemResult newton = SystemMethods.newton(system, 1.4, -0.3, 1e-5, 100);
        for (SystemResult result : new SystemResult[]{simple, newton}) {
            assertTrue(result.converged());
            assertEquals(1.4307173448, result.x(), 1e-5);
            assertEquals(-0.3175227370, result.y(), 1e-5);
        }
        assertEquals(3, simple.iterations());
        assertEquals(3, newton.iterations());
    }

    @Test
    void iterationsMatchHandwrittenCalculation() {
        assertArrayEquals(new double[]{-0.01058165769, -0.04421768724},
                system.values(1.4, -0.3), 1e-10);
        assertArrayEquals(new double[]{Math.cos(0.4), 1}, system.jacobian(1.4, -0.3)[0], 1e-12);
        assertArrayEquals(new double[]{1, -Math.cos(0.7)}, system.jacobian(1.4, -0.3)[1], 1e-12);

        SystemResult first = SystemMethods.simpleIteration(system, 1.4, -0.3, 0.063, 1e-5, 1);
        assertEquals(1.43069053656, first.x(), 1e-10);
        assertEquals(-0.31768619842, first.y(), 1e-10);

        SystemResult secondFixed = SystemMethods.simpleIteration(system, 1.4, -0.3, 0.063, 1e-5, 2);
        assertEquals(1.43071611956, secondFixed.x(), 1e-10);
        assertEquals(-0.31752194057, secondFixed.y(), 1e-10);

        SystemResult secondNewton = SystemMethods.newton(system, 1.4, -0.3, 1e-5, 2);
        assertEquals(1.43071734967, secondNewton.x(), 1e-10);
        assertEquals(-0.31752274155, secondNewton.y(), 1e-10);
        assertFalse(secondNewton.converged());
    }
}
