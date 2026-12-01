package com.numcore.numeric.interpolation.chart;

import com.numcore.numeric.interpolation.Point;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.IntStream;

public final class ChartPlotter {
    private static final int SAMPLE_COUNT = 500;

    private ChartPlotter() { }

    public static void save(Path file, String title, String xLabel, String yLabel,
                            double from, double to, List<ChartCurve> curves,
                            List<Point> samplePoints) throws IOException {
        checkArguments(file, from, to, curves);

        XYSeriesCollection curveDataset = createCurveDataset(from, to, curves);
        JFreeChart chart = ChartFactory.createXYLineChart(
                title, xLabel, yLabel, curveDataset,
                PlotOrientation.VERTICAL, true, true, false);

        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(java.awt.Color.WHITE);
        plot.setDomainGridlinePaint(new java.awt.Color(210, 210, 210));
        plot.setRangeGridlinePaint(new java.awt.Color(210, 210, 210));
        setCurveColors(plot, curves.size());

        if (samplePoints != null && !samplePoints.isEmpty()) {
            plot.setDataset(1, createPointDataset(samplePoints));
            plot.setRenderer(1, createPointRenderer());
        }

        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        ChartUtils.saveChartAsPNG(file.toFile(), chart, 1200, 800);
    }

    private static XYSeriesCollection createCurveDataset(double from, double to,
                                                          List<ChartCurve> curves) {
        XYSeriesCollection dataset = new XYSeriesCollection();
        curves.forEach(curve -> dataset.addSeries(createCurve(curve, from, to)));
        return dataset;
    }

    private static XYSeries createCurve(ChartCurve curve, double from, double to) {
        XYSeries series = new XYSeries(curve.name());
        IntStream.rangeClosed(0, SAMPLE_COUNT)
                .mapToDouble(index -> from + (to - from) * index / SAMPLE_COUNT)
                .forEach(x -> series.add(x, curve.function().applyAsDouble(x)));
        return series;
    }

    private static XYSeriesCollection createPointDataset(List<Point> points) {
        XYSeries samples = new XYSeries("Input points");
        points.forEach(point -> samples.add(point.x(), point.y()));
        return new XYSeriesCollection(samples);
    }

    private static void setCurveColors(XYPlot plot, int curveCount) {
        XYLineAndShapeRenderer renderer = (XYLineAndShapeRenderer) plot.getRenderer();
        List<java.awt.Color> colors = List.of(
                new java.awt.Color(35, 105, 190),
                new java.awt.Color(220, 75, 60),
                new java.awt.Color(35, 150, 100),
                new java.awt.Color(145, 75, 175));
        IntStream.range(0, curveCount)
                .forEach(index -> renderer.setSeriesPaint(index, colors.get(index % colors.size())));
    }

    private static XYLineAndShapeRenderer createPointRenderer() {
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer(false, true);
        renderer.setSeriesPaint(0, java.awt.Color.BLACK);
        renderer.setSeriesShape(0, new java.awt.geom.Ellipse2D.Double(-4, -4, 8, 8));
        return renderer;
    }

    private static void checkArguments(Path file, double from, double to, List<ChartCurve> curves) {
        if (file == null || !Double.isFinite(from) || !Double.isFinite(to) || to <= from
                || curves == null || curves.isEmpty()) {
            throw new IllegalArgumentException("File, range and at least one curve are required");
        }
    }
}
