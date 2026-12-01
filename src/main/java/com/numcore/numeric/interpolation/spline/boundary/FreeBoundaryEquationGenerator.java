package com.numcore.numeric.interpolation.spline.boundary;

public final class FreeBoundaryEquationGenerator implements IBoundaryEquationGenerator {
    @Override public BoundaryEquation generate(BoundaryContext context) { return new BoundaryEquation(1, -1, 0); }
}
