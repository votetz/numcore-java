package com.numcore.numeric.graphics;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;

public final class BmpWriter {
    private static final int FILE_HEADER_SIZE = 14;
    private static final int INFO_HEADER_SIZE = 40;
    private static final int PIXEL_OFFSET = FILE_HEADER_SIZE + INFO_HEADER_SIZE;

    private BmpWriter() { }

    public static void saveBmp(Image image, Path file) throws IOException {
        if (image.channels() != 3) {
            throw new IllegalArgumentException("BMP output requires an RGB image");
        }

        int rowStride = BmpTools.rowStrideBytes(image.width());
        int pixelDataSize = Math.multiplyExact(rowStride, image.height());
        int fileSize = Math.addExact(PIXEL_OFFSET, pixelDataSize);
        ByteBuffer bmp = ByteBuffer.allocate(fileSize).order(ByteOrder.LITTLE_ENDIAN);
        writeHeaders(bmp, image, fileSize, pixelDataSize);
        writePixels(bmp, image, rowStride);
        Files.write(file, bmp.array());
    }

    private static void writeHeaders(ByteBuffer bmp, Image image, int fileSize, int pixelDataSize) {
        bmp.put((byte) 'B').put((byte) 'M');
        bmp.putInt(fileSize);
        bmp.putInt(0);
        bmp.putInt(PIXEL_OFFSET);
        bmp.putInt(INFO_HEADER_SIZE);
        bmp.putInt(image.width());
        bmp.putInt(image.height());
        bmp.putShort((short) 1);
        bmp.putShort((short) 24);
        bmp.putInt(0);
        bmp.putInt(pixelDataSize);
        bmp.putInt(2835).putInt(2835);
        bmp.putInt(0).putInt(0);
    }

    private static void writePixels(ByteBuffer bmp, Image image, int rowStride) {
        int pixelBytesPerRow = image.width() * 3;
        for (int y = image.height() - 1; y >= 0; y--) {
            writeRow(bmp, image, y);
            for (int padding = pixelBytesPerRow; padding < rowStride; padding++) {
                bmp.put((byte) 0);
            }
        }
    }

    private static void writeRow(ByteBuffer bmp, Image image, int y) {
        for (int x = 0; x < image.width(); x++) {
            bmp.put((byte) image.get(x, y, 2));
            bmp.put((byte) image.get(x, y, 1));
            bmp.put((byte) image.get(x, y, 0));
        }
    }
}
