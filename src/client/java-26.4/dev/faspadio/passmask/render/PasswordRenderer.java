package dev.faspadio.passmask.render;

import dev.faspadio.passmask.MaskLayout;
import dev.faspadio.passmask.config.PassMaskConfig;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.resources.Identifier;

public final class PasswordRenderer {
    private static final Identifier[] TEXTURES = {
            Identifier.fromNamespaceAndPath("faspadio-chatblur", "textures/gui/mosaic-band.png"),
            Identifier.fromNamespaceAndPath("faspadio-chatblur", "textures/gui/soft-band.png"),
            Identifier.fromNamespaceAndPath("faspadio-chatblur", "textures/gui/black-band.png")
    };

    private PasswordRenderer() {
    }

    public static void render(EditBox input, Font font, GuiGraphicsExtractor graphics,
                              int displayPos, int highlightPos, int x, int y) {
        if (!input.isVisible() || input.getInnerWidth() <= 0) {
            return;
        }
        String value = input.getValue();
        int offset = Math.clamp(displayPos, 0, value.length());
        String visible = font.plainSubstrByWidth(value.substring(offset), input.getInnerWidth());
        MaskLayout layout = MaskLayout.create(value, offset, visible.length(), input.getCursorPosition(),
                highlightPos, input.getInnerWidth(), font::width);
        int right = x + input.getInnerWidth();
        graphics.enableScissor(x, input.getY() - 2, right, input.getY() + input.getHeight() + 2);
        try {
            int maskWidth = layout.maskRight - layout.maskLeft;
            if (maskWidth > 0) {
                graphics.blit(TEXTURES[PassMaskConfig.getStyle().ordinal()], x + layout.maskLeft, y - 2, maskWidth, 13,
                        0.0F, 0.0F, 1.0F, 1.0F);
            }
        } finally {
            graphics.disableScissor();
        }
    }
}
