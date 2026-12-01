package com.numcore.numeric.interpolation.spline.boundary;

public final class NaturalBoundaryEquationGenerator implements IBoundaryEquationGenerator {
    @Override public BoundaryEquation generate(BoundaryContext context) { return new BoundaryEquation(1, 0, 0); }
}
