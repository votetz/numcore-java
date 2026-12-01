package com.numcore.numeric.interpolation.spline.boundary;

public final class ClampBoundaryEquationGenerator implements IBoundaryEquationGenerator {
    private final double slope;
    public ClampBoundaryEquationGenerator(double slope) {
        if (!Double.isFinite(slope)) throw new IllegalArgumentException("Boundary slope must be finite");
        this.slope = slope;
    }
    @Override public BoundaryEquation generate(BoundaryContext context) {
        double rhs = context.side() == BoundarySide.LEFT ? 3 * (context.slope() - slope) : 3 * (slope - context.slope());
        return new BoundaryEquation(2 * context.step(), context.step(), rhs);
    }
}
