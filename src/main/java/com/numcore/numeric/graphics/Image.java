package com.numcore.numeric.graphics;

public final class Image {
    private final int width;
    private final int height;
    private final int channels;
    private final byte[] pixels;

    public Image(int width, int height, int channels) {
        if (width <= 0 || height <= 0 || (channels != 3 && channels != 4)) {
            throw new IllegalArgumentException("Image must be RGB or RGBA with positive dimensions");
        }
        this.width = width;
        this.height = height;
        this.channels = channels;
        pixels = new byte[Math.multiplyExact(Math.multiplyExact(width, height), channels)];
    }

    public Image(int width, int height, int channels, byte[] pixels) {
        this(width, height, channels);
        if (pixels.length != this.pixels.length) {
            throw new IllegalArgumentException("Pixel array length does not match image dimensions");
        }
        System.arraycopy(pixels, 0, this.pixels, 0, pixels.length);
    }
    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public int channels() {
        return channels;
    }

    public byte[] pixels() {
        return pixels.clone();
    }

    public Image copy() {
        return new Image(width, height, channels, pixels);
    }

    public int get(int x, int y, int channel) {
        check(x, y, channel);
        return pixels[(y * width + x) * channels + channel] & 255;
    }

    public void set(int x, int y, int channel, int value) {
        check(x, y, channel);
        pixels[(y * width + x) * channels + channel] = (byte) Math.max(0, Math.min(255, value));
    }

    private void check(int x, int y, int channel) {
        if (x < 0 || x >= width || y < 0 || y >= height
                || channel < 0 || channel >= channels) {
            throw new IndexOutOfBoundsException("Invalid pixel coordinate or channel");
        }
    }
}
