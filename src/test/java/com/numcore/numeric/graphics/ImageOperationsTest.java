package com.numcore.numeric.graphics;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImageOperationsTest {
    private static final Path IMAGE_OUTPUT = Path.of("target", "test-output", "graphics");

    @Test
    void calculatesBmpStrideAndPackedPixelArraySize() {
        assertEquals(48, BmpTools.pixelBytes(5, 3));
        assertEquals(45, BmpTools.packedRgbBytes(5, 3));
    }

    @Test
    void savesAndLoadsBmpWithPaddedRows() throws Exception {
        Image image = new Image(2, 2, 3);
        image.set(0, 0, 0, 255);
        image.set(1, 1, 2, 128);
        Path file = Files.createTempFile("image", ".bmp");
        BmpWriter.saveBmp(image, file);
        Image copy = BmpReader.loadBmp(file);
        assertEquals(255, copy.get(0, 0, 0));
        assertEquals(128, copy.get(1, 1, 2));
    }

    @Test
    void implementsResizingRotationAndPremultipliedAlpha() {
        Image image = new Image(2, 1, 3);
        image.set(0, 0, 0, 255);
        assertEquals(4, ImageResampler.resizeNearest(image, 4, 2).width());
        assertEquals(4, ImageResampler.resizeBilinear(image, 4, 2).width());
        assertEquals(4, ImageResampler.resizeBicubic(image, 4, 2).width());
        assertEquals(1, ImageTransforms.resizeWithAntialias(image, 1, 1).width());
        assertEquals(3, ImageTransforms.rotate(image, 45, 0).channels());

        Image rgba = new Image(2, 1, 4);
        rgba.set(0, 0, 0, 255);
        rgba.set(0, 0, 3, 255);
        rgba.set(1, 0, 2, 255);
        rgba.set(1, 0, 3, 0);
        Image premultiplied = ImageTransforms.resizeRgbaPremultiplied(rgba, 3, 1);
        Image straight = ImageTransforms.resizeRgbaStraight(rgba, 3, 1);
        assertNotEquals(straight.get(1, 0, 0), premultiplied.get(1, 0, 0));
    }

    @Test
    void savesImageExamplesForInspection() throws Exception {
        Files.createDirectories(IMAGE_OUTPUT);
        Image source = createExampleImage(128, 96);
        BmpWriter.saveBmp(source, IMAGE_OUTPUT.resolve("source.bmp"));

        BmpWriter.saveBmp(ImageResampler.resizeNearest(source, 64, 48),
                IMAGE_OUTPUT.resolve("nearest.bmp"));
        BmpWriter.saveBmp(ImageResampler.resizeBilinear(source, 64, 48),
                IMAGE_OUTPUT.resolve("bilinear.bmp"));
        BmpWriter.saveBmp(ImageResampler.resizeBicubic(source, 64, 48),
                IMAGE_OUTPUT.resolve("bicubic.bmp"));
        BmpTools.rotateAndSave(source, 30, 0xFFFFFF, IMAGE_OUTPUT.resolve("rotated.bmp"));

        for (int factor : new int[]{2, 4, 8}) {
            Image reduced = ImageTransforms.resizeWithAntialias(
                    source, source.width() / factor, source.height() / factor);
            BmpWriter.saveBmp(reduced, IMAGE_OUTPUT.resolve("antialias-x" + factor + ".bmp"));
        }

        Image rgba = createAlphaExample();
        saveOnCheckerboard(ImageTransforms.resizeRgbaStraight(rgba, 128, 96),
                IMAGE_OUTPUT.resolve("alpha-straight.bmp"));
        saveOnCheckerboard(ImageTransforms.resizeRgbaPremultiplied(rgba, 128, 96),
                IMAGE_OUTPUT.resolve("alpha-premultiplied.bmp"));

        assertEquals(128, BmpReader.loadBmp(IMAGE_OUTPUT.resolve("source.bmp")).width());
        assertTrue(Files.exists(IMAGE_OUTPUT.resolve("nearest.bmp")));
        assertTrue(Files.exists(IMAGE_OUTPUT.resolve("bilinear.bmp")));
        assertTrue(Files.exists(IMAGE_OUTPUT.resolve("bicubic.bmp")));
        assertTrue(Files.exists(IMAGE_OUTPUT.resolve("rotated.bmp")));
        assertTrue(Files.exists(IMAGE_OUTPUT.resolve("antialias-x2.bmp")));
        assertTrue(Files.exists(IMAGE_OUTPUT.resolve("antialias-x4.bmp")));
        assertTrue(Files.exists(IMAGE_OUTPUT.resolve("antialias-x8.bmp")));
        assertTrue(Files.exists(IMAGE_OUTPUT.resolve("alpha-straight.bmp")));
        assertTrue(Files.exists(IMAGE_OUTPUT.resolve("alpha-premultiplied.bmp")));
    }

    private static Image createExampleImage(int width, int height) {
        Image image = new Image(width, height, 3);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.set(x, y, 0, x * 255 / (width - 1));
                image.set(x, y, 1, y * 255 / (height - 1));
                image.set(x, y, 2, (x / 8 + y / 8) % 2 == 0 ? 220 : 35);
            }
        }
        return image;
    }

    private static Image createAlphaExample() {
        Image image = new Image(2, 1, 4);
        image.set(0, 0, 0, 255);
        image.set(0, 0, 3, 255);
        image.set(1, 0, 2, 255);
        image.set(1, 0, 3, 0);
        return image;
    }

    private static void saveOnCheckerboard(Image rgba, Path path) throws Exception {
        Image rgb = new Image(rgba.width(), rgba.height(), 3);
        for (int y = 0; y < rgba.height(); y++) {
            for (int x = 0; x < rgba.width(); x++) {
                int background = ((x / 12 + y / 12) % 2 == 0) ? 245 : 185;
                double alpha = rgba.get(x, y, 3) / 255.0;
                for (int channel = 0; channel < 3; channel++) {
                    int color = (int) Math.round(rgba.get(x, y, channel) * alpha
                            + background * (1 - alpha));
                    rgb.set(x, y, channel, color);
                }
            }
        }
        BmpWriter.saveBmp(rgb, path);
    }
}
