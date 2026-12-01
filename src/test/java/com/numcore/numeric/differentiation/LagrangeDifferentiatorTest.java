package com.numcore.numeric.differentiation;

import com.numcore.numeric.interpolation.FunctionTable;
import com.numcore.numeric.interpolation.Point;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LagrangeDifferentiatorTest {
    @Test
    void evaluatesVariantSevenExperimentalNodes() {
        LagrangeDifferentiator differentiator = new LagrangeDifferentiator(variantSevenExperimentalNodes());

        Derivatives firstPoint = differentiator.evaluate(0.2);
        assertEquals(0.982474682181, firstPoint.first(), 1e-9);
        assertEquals(-0.196433958199, firstPoint.second(), 1e-9);

        Derivatives secondPoint = differentiator.evaluate(1.3);
        assertEquals(0.265880736910, secondPoint.first(), 1e-9);
        assertEquals(-0.944817927171, secondPoint.second(), 1e-9);

        Derivatives thirdPoint = differentiator.evaluate(2.2);
        assertEquals(-0.584062702004, thirdPoint.first(), 1e-9);
        assertEquals(-0.835735832795, thirdPoint.second(), 1e-9);
    }

    @Test
    void comparesVariantSevenTabulatedFunctionDerivatives() {
        List<Point> table = FunctionTable.create(
                LagrangeDifferentiatorTest::variantSevenFunction, -1.0, 2.0, 10);
        LagrangeDifferentiator differentiator = new LagrangeDifferentiator(table);

        checkComparison(differentiator, -0.4,
                0.772856419851, 0.782847423708, 0.009991003856, 1.276238964815,
                15.769981320609, 15.686341700965, 0.083639619644, 0.533200291304);

        checkComparison(differentiator, 0.8,
                -4.628292680323, -4.626887743647, 0.001404936676, 0.030364615563,
                1.129567610480, 1.135550618350, 0.005983007870, 0.526881653155);

        checkComparison(differentiator, 1.7,
                3.242819300256, 3.184566986719, 0.058252313537, 1.829206726697,
                -6.847885444248, -7.609766081721, 0.761880637473, 10.011879856637);
    }

    @Test
    void differentiatesPolynomialExactlyOnNonUniformUnsortedNodes() {
        List<Point> points = List.of(
                new Point(1.5, polynomial(1.5)),
                new Point(-1.0, polynomial(-1.0)),
                new Point(0.2, polynomial(0.2)),
                new Point(2.3, polynomial(2.3)),
                new Point(-0.3, polynomial(-0.3))
        );
        LagrangeDifferentiator differentiator = new LagrangeDifferentiator(points);

        for (double x : new double[]{-0.7, 0.0, 1.1, 2.0}) {
            Derivatives result = differentiator.evaluate(x);
            assertEquals(polynomialFirstDerivative(x), result.first(), 1e-10);
            assertEquals(polynomialSecondDerivative(x), result.second(), 1e-10);
        }
    }

    @Test
    void rejectsInvalidNodesAndArguments() {
        assertThrows(IllegalArgumentException.class, () -> new LagrangeDifferentiator(null));
        assertThrows(IllegalArgumentException.class, () -> new LagrangeDifferentiator(
                List.of(new Point(0, 0), new Point(1, 1))));
        assertThrows(IllegalArgumentException.class, () -> new LagrangeDifferentiator(
                Arrays.asList(new Point(0, 0), null, new Point(2, 4))));
        assertThrows(IllegalArgumentException.class, () -> new LagrangeDifferentiator(
                List.of(new Point(0, 0), new Point(1, 1), new Point(1, 2))));

        LagrangeDifferentiator valid = new LagrangeDifferentiator(
                List.of(new Point(0, 0), new Point(1, 1), new Point(2, 4)));
        assertThrows(IllegalArgumentException.class, () -> valid.evaluate(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> valid.evaluate(Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> DifferentiationComparison.of(Double.NaN,
                new Derivatives(1, 2), new Derivatives(1, 2)));
    }

    private static void checkComparison(
            LagrangeDifferentiator differentiator,
            double t,
            double expectedApproxFirst,
            double expectedExactFirst,
            double expectedDelta1,
            double expectedRel1Percent,
            double expectedApproxSecond,
            double expectedExactSecond,
            double expectedDelta2,
            double expectedRel2Percent) {
        Derivatives approx = differentiator.evaluate(t);
        Derivatives exact = new Derivatives(
                variantSevenFirstDerivative(t),
                variantSevenSecondDerivative(t));
        DifferentiationComparison comparison = DifferentiationComparison.of(t, approx, exact);

        assertEquals(expectedApproxFirst, comparison.approximate().first(), 1e-9);
        assertEquals(expectedExactFirst, comparison.exact().first(), 1e-9);
        assertEquals(expectedDelta1, comparison.firstAbsoluteError(), 1e-9);
        assertEquals(expectedRel1Percent, comparison.firstRelativeErrorPercent(), 1e-8);

        assertEquals(expectedApproxSecond, comparison.approximate().second(), 1e-9);
        assertEquals(expectedExactSecond, comparison.exact().second(), 1e-9);
        assertEquals(expectedDelta2, comparison.secondAbsoluteError(), 1e-9);
        assertEquals(expectedRel2Percent, comparison.secondRelativeErrorPercent(), 1e-8);
    }

    private static List<Point> variantSevenExperimentalNodes() {
        return List.of(
                new Point(0.0, 0.0),
                new Point(0.4, 0.39),
                new Point(1.0, 0.84),
                new Point(1.7, 0.99),
                new Point(2.5, 0.60)
        );
    }

    private static double variantSevenFunction(double x) {
        return Math.log(x + 3.0) / (1.0 + x * x) + Math.sin(4.0 * x);
    }

    private static double variantSevenFirstDerivative(double x) {
        double u = x + 3.0;
        double v = 1.0 + x * x;
        return 1.0 / (u * v)
                - (2.0 * x * Math.log(u)) / (v * v)
                + 4.0 * Math.cos(4.0 * x);
    }

    private static double variantSevenSecondDerivative(double x) {
        double u = x + 3.0;
        double v = 1.0 + x * x;
        return -1.0 / (u * u * v)
                - (4.0 * x) / (u * v * v)
                + ((6.0 * x * x - 2.0) * Math.log(u)) / (v * v * v)
                - 16.0 * Math.sin(4.0 * x);
    }

    private static double polynomial(double x) {
        return 0.5 * Math.pow(x, 4) - 2.0 * Math.pow(x, 3) + 3.0 * x * x - x + 4.0;
    }

    private static double polynomialFirstDerivative(double x) {
        return 2.0 * Math.pow(x, 3) - 6.0 * x * x + 6.0 * x - 1.0;
    }

    private static double polynomialSecondDerivative(double x) {
        return 6.0 * x * x - 12.0 * x + 6.0;
    }
}
