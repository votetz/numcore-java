package com.numcore.numeric.nonlinearalgebra.equation;

public record RootResult(double value, int iterations,
                         boolean converged, double residual) {
}
