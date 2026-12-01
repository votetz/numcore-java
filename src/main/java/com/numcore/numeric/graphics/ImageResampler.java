package com.numcore.numeric.graphics;

public final class ImageResampler {
    private ImageResampler() { }

    public static Image resizeNearest(Image source, int width, int height) {
        Image result = new Image(width, height, source.channels());
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int sourceX = Math.min(source.width() - 1,
                        (int) ((x + 0.5) * source.width() / width));
                int sourceY = Math.min(source.height() - 1,
                        (int) ((y + 0.5) * source.height() / height));
                copyPixel(source, result, sourceX, sourceY, x, y);
            }
        }
        return result;
    }

    public static Image resizeBilinear(Image source, int width, int height) {
        return resize(source, width, height, false);
    }

    public static Image resizeBicubic(Image source, int width, int height) {
        return resize(source, width, height, true);
    }

    private static Image resize(Image source, int width, int height, boolean bicubic) {
        Image result = new Image(width, height, source.channels());
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double sourceX = (x + 0.5) * source.width() / width - 0.5;
                double sourceY = (y + 0.5) * source.height() / height - 0.5;
                for (int channel = 0; channel < source.channels(); channel++) {
                    double value = bicubic
                            ? sampleBicubic(source, sourceX, sourceY, channel)
                            : sampleBilinear(source, sourceX, sourceY, channel);
                    result.set(x, y, channel, (int) Math.round(value));
                }
            }
        }
        return result;
    }

    private static double sampleBilinear(Image image, double x, double y, int channel) {
        x = clamp(x, 0, image.width() - 1);
        y = clamp(y, 0, image.height() - 1);
        int x0 = (int) x;
        int y0 = (int) y;
        int x1 = Math.min(x0 + 1, image.width() - 1);
        int y1 = Math.min(y0 + 1, image.height() - 1);
        double dx = x - x0;
        double dy = y - y0;

        double top = image.get(x0, y0, channel) * (1 - dx)
                + image.get(x1, y0, channel) * dx;
        double bottom = image.get(x0, y1, channel) * (1 - dx)
                + image.get(x1, y1, channel) * dx;
        return top * (1 - dy) + bottom * dy;
    }

    private static double sampleBicubic(Image image, double x, double y, int channel) {
        int left = (int) Math.floor(x);
        int top = (int) Math.floor(y);
        double value = 0;
        double totalWeight = 0;

        for (int row = top - 1; row <= top + 2; row++) {
            for (int column = left - 1; column <= left + 2; column++) {
                double weight = cubicWeight(x - column) * cubicWeight(y - row);
                int sampleX = clamp(column, 0, image.width() - 1);
                int sampleY = clamp(row, 0, image.height() - 1);
                value += image.get(sampleX, sampleY, channel) * weight;
                totalWeight += weight;
            }
        }

        return totalWeight == 0 ? 0 : value / totalWeight;
    }

    private static double cubicWeight(double distance) {
        double value = Math.abs(distance);
        if (value < 1) return 1 - 2.5 * value * value + 1.5 * value * value * value;
        if (value < 2) return 2 - 4 * value + 2.5 * value * value - 0.5 * value * value * value;
        return 0;
    }

    private static void copyPixel(Image source, Image destination,
                                  int sourceX, int sourceY, int x, int y) {
        for (int channel = 0; channel < source.channels(); channel++) {
            destination.set(x, y, channel, source.get(sourceX, sourceY, channel));
        }
    }

    private static double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
