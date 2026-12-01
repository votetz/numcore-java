package com.numcore.numeric.interpolation.spline.boundary;

@FunctionalInterface
public interface IBoundaryEquationGenerator {
    BoundaryEquation generate(BoundaryContext context);
}
