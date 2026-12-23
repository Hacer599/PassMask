package dev.faspadio.passmask;

public final class ScreenLayout {
    public final int contentWidth;
    public final int left;
    public final int buttonHeight;
    public final int toggleY;
    public final int styleY;
    public final int doneY;
    public final int commandsY;
    public final boolean showDescription;

    public ScreenLayout(int width, int height, int descriptionLines) {
        contentWidth = Math.max(1, Math.min(320, width - Math.min(32, Math.max(0, width - 1))));
        left = Math.max(0, (width - contentWidth) / 2);
        buttonHeight = Math.max(1, Math.min(20, height / 5));
        commandsY = 46 + Math.max(0, descriptionLines) * 11 + 12;
        int gap = Math.min(8, Math.max(0, (height - buttonHeight * 3) / 4));
        showDescription = commandsY + 24 + buttonHeight * 3 + 40 <= height - 8;
        toggleY = showDescription ? commandsY + 24 : Math.max(0, (height - buttonHeight * 3 - gap * 2) / 2);
        styleY = toggleY + buttonHeight + gap;
        doneY = styleY + buttonHeight + (showDescription ? 32 : gap);
    }
}
