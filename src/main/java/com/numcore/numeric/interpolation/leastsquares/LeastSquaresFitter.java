package com.numcore.numeric.interpolation.leastsquares;

import com.numcore.numeric.interpolation.Point;
import com.numcore.numeric.linearalgebra.gaussian.impl.GaussianEliminationSolver;
import com.numcore.numeric.linearalgebra.matrix.impl.RectangleArrayMatrix;
import com.numcore.numeric.linearalgebra.vector.impl.ArrayVector;
import java.util.List;

public final class LeastSquaresFitter {
    private final GaussianEliminationSolver solver = new GaussianEliminationSolver();

    public LeastSquaresPolynomial fit(List<Point> points, int degree) {
        if (points == null || points.size() < 2 || degree < 0 || degree >= points.size()) {
            throw new IllegalArgumentException("Invalid points or polynomial degree");
        }

        int coefficientCount = degree + 1;
        double[][] normalMatrix = new double[coefficientCount][coefficientCount];
        double[] rightHandSide = new double[coefficientCount];

        for (int row = 0; row < coefficientCount; row++) {
            for (Point point : points) {
                rightHandSide[row] += point.y() * Math.pow(point.x(), row);
                for (int column = 0; column < coefficientCount; column++) {
                    normalMatrix[row][column] += Math.pow(point.x(), row + column);
                }
            }
        }

        var solution = solver.solve(new RectangleArrayMatrix(normalMatrix), new ArrayVector(rightHandSide));
        double[] coefficients = new double[coefficientCount];
        for (int i = 0; i < coefficientCount; i++) {
            coefficients[i] = solution.get(i);
        }

        LeastSquaresPolynomial polynomial = new LeastSquaresPolynomial(coefficients, 0);
        double error = points.stream()
                .mapToDouble(point -> Math.pow(point.y() - polynomial.evaluate(point.x()), 2))
                .sum();
        return new LeastSquaresPolynomial(coefficients, error);
    }
}
