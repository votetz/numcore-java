package com.numcore.numeric.differentiation;

public record DifferentiationComparison(
        double point,
        Derivatives approximate,
        Derivatives exact,
        double firstAbsoluteError,
        double firstRelativeErrorPercent,
        double secondAbsoluteError,
        double secondRelativeErrorPercent) {

    public static DifferentiationComparison of(double point, Derivatives approximate, Derivatives exact) {
        if (approximate == null || exact == null || !Double.isFinite(point)) {
            throw new IllegalArgumentException("Point and derivatives must be valid");
        }
        double firstAbs = Math.abs(exact.first() - approximate.first());
        double firstRel = exact.first() == 0.0
                ? Double.NaN
                : (firstAbs / Math.abs(exact.first())) * 100.0;
        double secondAbs = Math.abs(exact.second() - approximate.second());
        double secondRel = exact.second() == 0.0
                ? Double.NaN
                : (secondAbs / Math.abs(exact.second())) * 100.0;
        return new DifferentiationComparison(
                point, approximate, exact, firstAbs, firstRel, secondAbs, secondRel);
    }
}
