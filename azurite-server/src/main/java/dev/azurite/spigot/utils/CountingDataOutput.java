package dev.azurite.spigot.utils;

import java.io.DataOutput;
import java.io.IOException;

public class CountingDataOutput implements DataOutput {
    private int byteCount = 0;

    public int getByteCount() {
        return byteCount;
    }

    @Override
    public void write(int b) throws IOException {
        byteCount += 1;
    }

    @Override
    public void write(byte[] b) throws IOException {
        byteCount += b.length;
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        byteCount += len;
    }

    @Override
    public void writeBoolean(boolean v) throws IOException {
        byteCount += 1;
    }

    @Override
    public void writeByte(int v) throws IOException {
        byteCount += 1;
    }

    @Override
    public void writeShort(int v) throws IOException {
        byteCount += 2;
    }

    @Override
    public void writeChar(int v) throws IOException {
        byteCount += 2;
    }

    @Override
    public void writeInt(int v) throws IOException {
        byteCount += 4;
    }

    @Override
    public void writeLong(long v) throws IOException {
        byteCount += 8;
    }

    @Override
    public void writeFloat(float v) throws IOException {
        byteCount += 4;
    }

    @Override
    public void writeDouble(double v) throws IOException {
        byteCount += 8;
    }

    @Override
    public void writeBytes(String s) throws IOException {
        byteCount += s.length(); // 1 byte per character
    }

    @Override
    public void writeChars(String s) throws IOException {
        byteCount += s.length() * 2; // 2 bytes per character
    }

    @Override
    public void writeUTF(String s) throws IOException {
        int utfLength = getUTFLength(s);
        byteCount += 2 + utfLength; // 2 bytes for length, then UTF-encoded content
    }

    private int getUTFLength(String s) {
        int utfLength = 0;
        for (int i = 0; i < s.length(); i++) {
            int c = s.charAt(i);
            if (c >= 0x0001 && c <= 0x007F) {
                utfLength += 1;
            } else if (c > 0x07FF) {
                utfLength += 3;
            } else {
                utfLength += 2;
            }
        }
        return utfLength;
    }
}