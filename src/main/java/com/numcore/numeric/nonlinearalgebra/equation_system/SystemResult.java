package com.numcore.numeric.nonlinearalgebra.equation_system;

public record SystemResult(double x, double y, int iterations, boolean converged, double residualNorm) {}
