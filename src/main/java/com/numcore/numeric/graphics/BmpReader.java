package com.numcore.numeric.graphics;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;

public final class BmpReader {
    private static final int BMP_HEADER_SIZE = 54;
    private static final int BITS_PER_PIXEL = 24;

    private BmpReader() { }

    public static Image loadBmp(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        if (bytes.length < BMP_HEADER_SIZE) {
            throw new IOException("BMP header is incomplete");
        }

        ByteBuffer header = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        validateSignature(header);

        int pixelOffset = header.getInt(10);
        int headerSize = header.getInt(14);
        int width = header.getInt(18);
        int signedHeight = header.getInt(22);
        int planes = Short.toUnsignedInt(header.getShort(26));
        int bitsPerPixel = Short.toUnsignedInt(header.getShort(28));
        int compression = header.getInt(30);
        validateFormat(headerSize, width, signedHeight, planes, bitsPerPixel, compression);

        int height = Math.abs(signedHeight);
        int rowStride = BmpTools.rowStrideBytes(width);
        long pixelEnd = (long) pixelOffset + (long) rowStride * height;
        if (pixelOffset < BMP_HEADER_SIZE || pixelEnd > bytes.length) {
            throw new IOException("BMP pixel data is incomplete");
        }

        Image image = new Image(width, height, 3);
        boolean rowsStartAtBottom = signedHeight > 0;
        for (int fileRow = 0; fileRow < height; fileRow++) {
            int imageY = rowsStartAtBottom ? height - 1 - fileRow : fileRow;
            int rowOffset = pixelOffset + fileRow * rowStride;
            readRow(bytes, rowOffset, image, imageY);
        }
        return image;
    }

    private static void validateSignature(ByteBuffer header) throws IOException {
        if (header.getShort(0) != 0x4D42) {
            throw new IOException("File is not a BMP image");
        }
    }

    private static void validateFormat(int headerSize, int width, int signedHeight,
                                       int planes, int bitsPerPixel, int compression)
            throws IOException {
        if (headerSize < 40 || width <= 0 || signedHeight == 0
                || signedHeight == Integer.MIN_VALUE || planes != 1
                || bitsPerPixel != BITS_PER_PIXEL || compression != 0) {
            throw new IOException("Only uncompressed 24-bit BMP images are supported");
        }
    }

    private static void readRow(byte[] bytes, int rowOffset, Image image, int y) {
        for (int x = 0; x < image.width(); x++) {
            int pixelOffset = rowOffset + x * 3;
            image.set(x, y, 0, bytes[pixelOffset + 2] & 255);
            image.set(x, y, 1, bytes[pixelOffset + 1] & 255);
            image.set(x, y, 2, bytes[pixelOffset] & 255);
        }
    }
}
