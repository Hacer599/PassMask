package dev.faspadio.passmask;

import java.util.Locale;

public final class PasswordMask {
    private PasswordMask() {
    }

    public static int start(String text) {
        int slash = 0;
        while (slash < text.length() && isSpace(text.charAt(slash))) {
            slash++;
        }
        if (slash >= text.length() || text.charAt(slash) != '/') {
            return -1;
        }
        int end = slash + 1;
        while (end < text.length() && !isSpace(text.charAt(end))) {
            end++;
        }
        String command = text.substring(slash + 1, end).toLowerCase(Locale.ROOT);
        boolean protectedCommand = command.equals("login") || command.equals("l")
                || command.equals("register") || command.equals("reg");
        return protectedCommand && end < text.length() ? end + 1 : -1;
    }

    public static String redact(String text) {
        int start = start(text);
        return start < 0 ? text : text.substring(0, start) + "••••••••";
    }

    public static String narration(String text) {
        return start(text) < 0 ? text : "";
    }

    public static String visiblePrefix(String text, int displayPosition) {
        int start = start(text);
        if (start < 0) {
            return "";
        }
        int offset = Math.max(0, Math.min(displayPosition, text.length()));
        return offset < start ? text.substring(offset, start) : "";
    }

    private static boolean isSpace(char character) {
        return character <= ' ' || Character.isWhitespace(character) || Character.isSpaceChar(character);
    }
}
