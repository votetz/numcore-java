package com.numcore.numeric.interpolation;

import java.util.List;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.IntStream;

public final class FunctionTable {
    private FunctionTable() { }

    public static List<Point> create(DoubleUnaryOperator function, double from, double to, int intervals) {
        if (function == null || !Double.isFinite(from) || !Double.isFinite(to)
                || to <= from || intervals < 1) {
            throw new IllegalArgumentException("A function, increasing interval and positive interval count are required");
        }
        double step = (to - from) / intervals;
        return IntStream.rangeClosed(0, intervals)
                .mapToObj(index -> {
                    double x = index == intervals ? to : from + index * step;
                    return new Point(x, function.applyAsDouble(x));
                })
                .toList();
    }
}
