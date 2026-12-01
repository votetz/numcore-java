package com.numcore.numeric.graphics;

public final class ImageTransforms {
    private ImageTransforms() { }

    public static Image rotate(Image source, double degrees, int backgroundRgb) {
        if (source.channels() != 3) {
            throw new IllegalArgumentException("Rotation currently requires an RGB image");
        }

        double radians = Math.toRadians(degrees);
        double cosine = Math.cos(radians);
        double sine = Math.sin(radians);
        int width = (int) Math.ceil(Math.abs(source.width() * cosine)
                + Math.abs(source.height() * sine));
        int height = (int) Math.ceil(Math.abs(source.width() * sine)
                + Math.abs(source.height() * cosine));
        Image result = new Image(width, height, 3);
        int[] background = {
                (backgroundRgb >> 16) & 255,
                (backgroundRgb >> 8) & 255,
                backgroundRgb & 255
        };

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double centeredX = x - (width - 1) / 2.0;
                double centeredY = y - (height - 1) / 2.0;
                double sourceX = cosine * centeredX + sine * centeredY
                        + (source.width() - 1) / 2.0;
                double sourceY = -sine * centeredX + cosine * centeredY
                        + (source.height() - 1) / 2.0;

                if (isInside(source, sourceX, sourceY)) {
                    for (int channel = 0; channel < 3; channel++) {
                        result.set(x, y, channel,
                                (int) Math.round(sampleBilinear(source, sourceX, sourceY, channel)));
                    }
                } else {
                    for (int channel = 0; channel < 3; channel++) {
                        result.set(x, y, channel, background[channel]);
                    }
                }
            }
        }
        return result;
    }

    public static Image resizeWithAntialias(Image source, int width, int height) {
        if (width >= source.width() && height >= source.height()) {
            return ImageResampler.resizeBilinear(source, width, height);
        }

        double scaleX = (double) source.width() / width;
        double scaleY = (double) source.height() / height;
        Image result = new Image(width, height, source.channels());

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double left = x * scaleX;
                double right = (x + 1) * scaleX;
                double top = y * scaleY;
                double bottom = (y + 1) * scaleY;
                double area = (right - left) * (bottom - top);

                for (int channel = 0; channel < source.channels(); channel++) {
                    double sum = 0;
                    for (int sourceY = (int) top; sourceY < (int) Math.ceil(bottom); sourceY++) {
                        for (int sourceX = (int) left; sourceX < (int) Math.ceil(right); sourceX++) {
                            double overlapX = Math.max(0,
                                    Math.min(right, sourceX + 1) - Math.max(left, sourceX));
                            double overlapY = Math.max(0,
                                    Math.min(bottom, sourceY + 1) - Math.max(top, sourceY));
                            sum += source.get(sourceX, sourceY, channel) * overlapX * overlapY;
                        }
                    }
                    result.set(x, y, channel, (int) Math.round(sum / area));
                }
            }
        }
        return result;
    }

    public static Image resizeRgbaPremultiplied(Image source, int width, int height) {
        checkRgba(source);
        Image result = new Image(width, height, 4);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double sourceX = (x + 0.5) * source.width() / width - 0.5;
                double sourceY = (y + 0.5) * source.height() / height - 0.5;
                double alpha = sampleBilinear(source, sourceX, sourceY, 3) / 255.0;
                result.set(x, y, 3, (int) Math.round(alpha * 255));

                for (int channel = 0; channel < 3; channel++) {
                    double premultiplied = samplePremultiplied(source, sourceX, sourceY, channel);
                    int color = alpha == 0 ? 0 : (int) Math.round(premultiplied / alpha);
                    result.set(x, y, channel, color);
                }
            }
        }
        return result;
    }

    public static Image resizeRgbaStraight(Image source, int width, int height) {
        checkRgba(source);
        Image result = new Image(width, height, 4);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double sourceX = (x + 0.5) * source.width() / width - 0.5;
                double sourceY = (y + 0.5) * source.height() / height - 0.5;
                for (int channel = 0; channel < 4; channel++) {
                    result.set(x, y, channel,
                            (int) Math.round(sampleBilinear(source, sourceX, sourceY, channel)));
                }
            }
        }
        return result;
    }

    private static boolean isInside(Image image, double x, double y) {
        return x >= 0 && x <= image.width() - 1 && y >= 0 && y <= image.height() - 1;
    }

    private static void checkRgba(Image image) {
        if (image.channels() != 4) {
            throw new IllegalArgumentException("RGBA image is required");
        }
    }

    private static double samplePremultiplied(Image image, double x, double y, int channel) {
        x = clamp(x, 0, image.width() - 1);
        y = clamp(y, 0, image.height() - 1);
        int x0 = (int) x;
        int y0 = (int) y;
        int x1 = Math.min(x0 + 1, image.width() - 1);
        int y1 = Math.min(y0 + 1, image.height() - 1);
        double dx = x - x0;
        double dy = y - y0;
        double top = premultipliedColor(image, x0, y0, channel) * (1 - dx)
                + premultipliedColor(image, x1, y0, channel) * dx;
        double bottom = premultipliedColor(image, x0, y1, channel) * (1 - dx)
                + premultipliedColor(image, x1, y1, channel) * dx;
        return top * (1 - dy) + bottom * dy;
    }

    private static double premultipliedColor(Image image, int x, int y, int channel) {
        return image.get(x, y, channel) * image.get(x, y, 3) / 255.0;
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

    private static double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
