package dev.faspadio.passmask;

import java.util.function.ToIntFunction;

public final class MaskLayout {
    public final String prefix;
    public final int maskLeft;
    public final int maskRight;
    public final int selectionLeft;
    public final int selectionRight;
    public final int cursorX;
    public final boolean cursorVisible;

    private MaskLayout(String prefix, int maskLeft, int maskRight, int selectionLeft,
                       int selectionRight, int cursorX, boolean cursorVisible) {
        this.prefix = prefix;
        this.maskLeft = maskLeft;
        this.maskRight = maskRight;
        this.selectionLeft = selectionLeft;
        this.selectionRight = selectionRight;
        this.cursorX = cursorX;
        this.cursorVisible = cursorVisible;
    }

    public static MaskLayout create(String value, int displayPos, int visibleLength, int cursor,
                                    int highlight, int width, ToIntFunction<String> measure) {
        int start = PasswordMask.start(value);
        if (start < 0) {
            throw new IllegalArgumentException("Expected a protected command");
        }
        int available = Math.max(0, width);
        int offset = clamp(displayPos, 0, value.length());
        int end = offset + clamp(visibleLength, 0, value.length() - offset);
        String prefix = offset < start ? value.substring(offset, Math.min(start, end)) : "";
        int maskLeft = clamp(measure.applyAsInt(prefix), 0, available);
        int maskRight = end > start
                ? clamp(Math.max(maskLeft + 8, measure.applyAsInt(value.substring(offset, end)) + 1), maskLeft, available)
                : maskLeft;
        int selectionStart = clamp(Math.min(cursor, highlight), offset, end);
        int selectionEnd = clamp(Math.max(cursor, highlight), offset, end);
        int selectionLeft = clamp(measure.applyAsInt(value.substring(offset, selectionStart)), 0, available);
        int selectionRight = clamp(measure.applyAsInt(value.substring(offset, selectionEnd)), selectionLeft, available);
        int cursorX = clamp(measure.applyAsInt(value.substring(offset, clamp(cursor, offset, end))), 0, available);
        return new MaskLayout(prefix, maskLeft, maskRight, selectionLeft, selectionRight,
                cursorX, cursor >= offset && cursor <= end);
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
