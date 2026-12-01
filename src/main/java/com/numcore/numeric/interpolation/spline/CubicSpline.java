package com.numcore.numeric.interpolation.spline;

import com.numcore.numeric.interpolation.Point;
import com.numcore.numeric.interpolation.spline.boundary.BoundaryContext;
import com.numcore.numeric.interpolation.spline.boundary.BoundaryEquation;
import com.numcore.numeric.interpolation.spline.boundary.BoundarySide;
import com.numcore.numeric.interpolation.spline.boundary.ClampBoundaryEquationGenerator;
import com.numcore.numeric.interpolation.spline.boundary.FreeBoundaryEquationGenerator;
import com.numcore.numeric.interpolation.spline.boundary.IBoundaryEquationGenerator;
import com.numcore.numeric.interpolation.spline.boundary.NaturalBoundaryEquationGenerator;
import com.numcore.numeric.linearalgebra.tridiagonal.TridiagonalSystem;
import com.numcore.numeric.linearalgebra.tridiagonal.impl.ThomasAlgorithmSolver;
import com.numcore.numeric.linearalgebra.vector.Vector;

import java.util.List;

public final class CubicSpline {
    private final double[] x;
    private final double[] y;
    private final double[] b;
    private final double[] c;
    private final double[] d;

    public CubicSpline(List<Point> points,
                       IBoundaryEquationGenerator leftBoundary,
                       IBoundaryEquationGenerator rightBoundary) {
        checkPoints(points, leftBoundary, rightBoundary);

        int pointCount = points.size();
        x = new double[pointCount];
        y = new double[pointCount];
        for (int i = 0; i < pointCount; i++) {
            x[i] = points.get(i).x();
            y[i] = points.get(i).y();
        }

        double[] steps = new double[pointCount - 1];
        double[] slopes = new double[pointCount - 1];
        for (int i = 0; i < steps.length; i++) {
            steps[i] = x[i + 1] - x[i];
            slopes[i] = (y[i + 1] - y[i]) / steps[i];
        }

        double[] lower = new double[pointCount];
        double[] diagonal = new double[pointCount];
        double[] upper = new double[pointCount];
        double[] rightHandSide = new double[pointCount];

        BoundaryEquation first = leftBoundary.generate(
                new BoundaryContext(BoundarySide.LEFT, steps[0], slopes[0]));
        diagonal[0] = first.diagonal();
        upper[0] = first.adjacent();
        rightHandSide[0] = first.rightHandSide();

        for (int i = 1; i < pointCount - 1; i++) {
            lower[i] = steps[i - 1];
            diagonal[i] = 2 * (steps[i - 1] + steps[i]);
            upper[i] = steps[i];
            rightHandSide[i] = 3 * (slopes[i] - slopes[i - 1]);
        }

        BoundaryEquation last = rightBoundary.generate(new BoundaryContext(
                BoundarySide.RIGHT, steps[steps.length - 1], slopes[slopes.length - 1]));
        lower[pointCount - 1] = last.adjacent();
        diagonal[pointCount - 1] = last.diagonal();
        rightHandSide[pointCount - 1] = last.rightHandSide();

        Vector solution = new ThomasAlgorithmSolver().solve(
                new TridiagonalSystem(lower, diagonal, upper, rightHandSide));
        c = new double[pointCount];
        for (int i = 0; i < pointCount; i++) {
            c[i] = solution.get(i);
        }

        b = new double[pointCount - 1];
        d = new double[pointCount - 1];
        for (int i = 0; i < b.length; i++) {
            b[i] = slopes[i] - steps[i] * (2 * c[i] + c[i + 1]) / 3;
            d[i] = (c[i + 1] - c[i]) / (3 * steps[i]);
        }
    }

    public static CubicSpline natural(List<Point> points) {
        var boundary = new NaturalBoundaryEquationGenerator();
        return new CubicSpline(points, boundary, boundary);
    }

    public static CubicSpline clamped(List<Point> points, double leftSlope, double rightSlope) {
        return new CubicSpline(points, new ClampBoundaryEquationGenerator(leftSlope),
                new ClampBoundaryEquationGenerator(rightSlope));
    }

    public static CubicSpline free(List<Point> points) {
        var boundary = new FreeBoundaryEquationGenerator();
        return new CubicSpline(points, boundary, boundary);
    }

    public double evaluate(double value) {
        if (value < x[0] || value > x[x.length - 1]) {
            throw new IllegalArgumentException("Argument is outside the interpolation interval");
        }
        return evaluateSegment(value);
    }

    public double evaluateExtrapolated(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Argument must be finite");
        }
        return evaluateSegment(value);
    }

    public int segmentCount() {
        return b.length;
    }

    public double[] coefficients(int segment) {
        if (segment < 0 || segment >= b.length) {
            throw new IndexOutOfBoundsException("Invalid spline segment");
        }
        return new double[]{y[segment], b[segment], c[segment], d[segment]};
    }

    private static void checkPoints(List<Point> points,
                                    IBoundaryEquationGenerator left,
                                    IBoundaryEquationGenerator right) {
        if (points == null || points.size() < 2 || left == null || right == null) {
            throw new IllegalArgumentException("At least two points and boundary rules are required");
        }
        for (int i = 1; i < points.size(); i++) {
            if (points.get(i).x() <= points.get(i - 1).x()) {
                throw new IllegalArgumentException("X values must be strictly increasing");
            }
        }
    }

    private double evaluateSegment(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Argument must be finite");
        }
        int segment = findSegment(value);
        double offset = value - x[segment];
        return y[segment] + b[segment] * offset + c[segment] * offset * offset
                + d[segment] * offset * offset * offset;
    }

    private int findSegment(double value) {
        if (value <= x[0]) return 0;
        if (value >= x[x.length - 1]) return b.length - 1;

        int low = 0;
        int high = x.length - 1;
        while (low + 1 < high) {
            int middle = (low + high) / 2;
            if (value < x[middle]) high = middle;
            else low = middle;
        }
        return low;
    }
}
