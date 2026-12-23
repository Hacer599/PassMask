package dev.faspadio.passmask;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

final class PassMaskBackground {
    private PassMaskBackground() {
    }

    static void render(Screen screen, DrawContext context) {
        screen.renderBackground(context);
    }
}
