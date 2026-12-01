package com.numcore.numeric.differentiation;

import com.numcore.numeric.interpolation.Point;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class LagrangeDifferentiator {
    private final double[] xValues;
    private final double[] nodeWeights;

    public LagrangeDifferentiator(List<Point> points) {
        validateNodes(points);

        int count = points.size();
        xValues = new double[count];
        double[] yValues = new double[count];
        for (int i = 0; i < count; i++) {
            Point point = points.get(i);
            xValues[i] = point.x();
            yValues[i] = point.y();
        }
        nodeWeights = computeNodeWeights(xValues, yValues);
    }

    public Derivatives evaluate(double x) {
        if (!Double.isFinite(x)) {
            throw new IllegalArgumentException("Evaluation point must be finite");
        }

        double first = 0.0;
        double second = 0.0;
        for (int i = 0; i < xValues.length; i++) {
            Derivatives basis = basisDerivatives(i, x);
            first += nodeWeights[i] * basis.first();
            second += nodeWeights[i] * basis.second();
        }
        return new Derivatives(first, second);
    }

    private Derivatives basisDerivatives(int excludedIndex, double x) {
        double basis = 1.0;
        double first = 0.0;
        double second = 0.0;

        for (int j = 0; j < xValues.length; j++) {
            if (j != excludedIndex) {
                double delta = x - xValues[j];
                second = delta * second + 2.0 * first;
                first = delta * first + basis;
                basis *= delta;
            }
        }
        return new Derivatives(first, second);
    }

    private static void validateNodes(List<Point> points) {
        if (points == null || points.size() < 3) {
            throw new IllegalArgumentException("At least three nodes are required");
        }

        Set<Double> seenX = new HashSet<>();
        for (Point point : points) {
            if (point == null) {
                throw new IllegalArgumentException("Points must not contain null");
            }
            if (!seenX.add(point.x() + 0.0)) {
                throw new IllegalArgumentException("Node coordinates must be distinct");
            }
        }
    }

    private static double[] computeNodeWeights(double[] xValues, double[] yValues) {
        double[] weights = new double[xValues.length];
        for (int i = 0; i < xValues.length; i++) {
            double denominator = 1.0;
            for (int j = 0; j < xValues.length; j++) {
                if (j != i) {
                    denominator *= xValues[i] - xValues[j];
                }
            }
            weights[i] = yValues[i] / denominator;
        }
        return weights;
    }
}
