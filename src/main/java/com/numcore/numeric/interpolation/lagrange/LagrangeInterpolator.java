package com.numcore.numeric.interpolation.lagrange;

import com.numcore.numeric.interpolation.Point;

import java.util.List;

public final class LagrangeInterpolator {
    private final double[] xValues;
    private final double[] yValues;
    private final double[] weights;

    public LagrangeInterpolator(List<Point> points) {
        if (points == null || points.size() < 2) {
            throw new IllegalArgumentException("At least two points are required");
        }

        xValues = new double[points.size()];
        yValues = new double[points.size()];
        weights = new double[points.size()];

        for (int i = 0; i < points.size(); i++) {
            Point point = points.get(i);
            xValues[i] = point.x();
            yValues[i] = point.y();
            if (i > 0 && xValues[i] <= xValues[i - 1]) {
                throw new IllegalArgumentException("X values must be distinct and increasing");
            }
        }

        calculateWeights();
    }

    public double evaluate(double x) {
        if (!Double.isFinite(x)) {
            throw new IllegalArgumentException("Argument must be finite");
        }

        double numerator = 0;
        double denominator = 0;
        for (int i = 0; i < xValues.length; i++) {
            if (x == xValues[i]) {
                return yValues[i];
            }

            double term = weights[i] / (x - xValues[i]);
            numerator += term * yValues[i];
            denominator += term;
        }
        return numerator / denominator;
    }

    private void calculateWeights() {
        for (int i = 0; i < xValues.length; i++) {
            double denominator = 1;
            for (int j = 0; j < xValues.length; j++) {
                if (i != j) {
                    denominator *= xValues[i] - xValues[j];
                }
            }
            weights[i] = 1 / denominator;
        }
    }
}
