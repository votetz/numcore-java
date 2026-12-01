package com.numcore.numeric.graphics;

import java.io.IOException;
import java.nio.file.Path;

public final class BmpTools {
    private BmpTools() { }

    public static int rowStrideBytes(int width) {
        if (width <= 0) throw new IllegalArgumentException("Width must be positive");
        return Math.toIntExact(((long) width * 3 + 3) / 4 * 4);
    }

    public static int pixelBytes(int width, int height) {
        if (height <= 0) {
            throw new IllegalArgumentException("Height must be positive");
        }
        return Math.multiplyExact(rowStrideBytes(width), height);
    }

    public static int packedRgbBytes(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Dimensions must be positive");
        }
        return Math.multiplyExact(Math.multiplyExact(width, height), 3);
    }

    public static String pixelAt(Path path, int x, int y) throws IOException {
        Image image = BmpReader.loadBmp(path);
        return "(" + x + ", " + y + ") = RGB(" + image.get(x, y, 0) + ", "
                + image.get(x, y, 1) + ", " + image.get(x, y, 2) + ")";
    }

    public static void rotateAndSave(Image image, double degrees, int backgroundRgb, Path output)
            throws IOException {
        BmpWriter.saveBmp(ImageTransforms.rotate(image, degrees, backgroundRgb), output);
    }
}
