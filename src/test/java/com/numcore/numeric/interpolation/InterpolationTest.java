package com.numcore.numeric.interpolation;

import com.numcore.numeric.interpolation.lagrange.LagrangeInterpolator;
import com.numcore.numeric.interpolation.leastsquares.LeastSquaresFitter;
import com.numcore.numeric.interpolation.chart.ChartCurve;
import com.numcore.numeric.interpolation.chart.ChartPlotter;
import com.numcore.numeric.interpolation.spline.CubicSpline;
import com.numcore.numeric.interpolation.spline.boundary.FreeBoundaryEquationGenerator;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InterpolationTest {
    @Test
    void calculatesLagrangeLeastSquaresAndSpline() {
        var points = tablePoints();
        assertEquals(-5.9754034042, new LagrangeInterpolator(points).evaluate(-2.43), 1e-9);

        var fitter = new LeastSquaresFitter();
        assertEquals(485.46125884, fitter.fit(points, 1).squaredError(), 1e-7);
        assertEquals(111.46234381, fitter.fit(points, 2).squaredError(), 1e-7);
        assertEquals(6.56403734, fitter.fit(points, 3).squaredError(), 1e-7);

        assertEquals(-6.8621575731, CubicSpline.natural(points).evaluate(-2.43), 1e-9);
    }

    @Test
    void calculatesTabulatedFunctionSplineAndExtrapolation() {
        var points = FunctionTable.create(InterpolationTest::function, 1, 3, 8);
        CubicSpline spline = CubicSpline.natural(points);
        assertEquals(1.4449821100, spline.evaluate(1.167), 1e-9);
        assertEquals(1.2614617827, spline.evaluateExtrapolated(0.667), 1e-9);
    }

    @Test
    void savesFunctionAndSplineChart() throws Exception {
        Path chartFile = Path.of("target", "test-output", "interpolation",
                "function-and-splines.png");
        List<ChartCurve> curves = IntStream.of(4, 6, 8)
                .mapToObj(intervals -> {
                    var table = FunctionTable.create(InterpolationTest::function, 1, 3, intervals);
                    var spline = CubicSpline.natural(table);
                    return new ChartCurve("Natural spline, " + intervals + " intervals", spline::evaluate);
                })
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        curves.add(0, new ChartCurve("f(x)", InterpolationTest::function));

        ChartPlotter.save(chartFile, "Function and natural cubic splines",
                "x", "f(x)", 1, 3, curves,
                FunctionTable.create(InterpolationTest::function, 1, 3, 4));

        assertTrue(Files.exists(chartFile));
        assertTrue(Files.size(chartFile) > 10_000);
    }

    @Test
    void constructsClampedAndFreeSplinesForArbitraryInput() {
        var points = java.util.List.of(new Point(0, 0), new Point(1, 1), new Point(2, 0));
        var clamped = CubicSpline.clamped(points, 2, -2);
        var free = new CubicSpline(points, new FreeBoundaryEquationGenerator(),
                new FreeBoundaryEquationGenerator());
        assertEquals(0, clamped.evaluate(0), 1e-12);
        assertEquals(0, clamped.evaluate(2), 1e-12);
        assertTrue(Double.isFinite(free.evaluate(1.5)));
    }

    private static java.util.List<Point> tablePoints() {
        return java.util.List.of(
                new Point(-4.911, -24.616), new Point(-3.490, -12.674),
                new Point(0.702, 0.857), new Point(3.292, 11.327),
                new Point(4.094, 17.255), new Point(5.322, 28.823),
                new Point(6.210, 39.060), new Point(7.949, 63.677));
    }

    private static double function(double x) {
        return Math.exp(0.25 * x) * Math.sin(1.5 * x) + x * x * x / 12;
    }
}

