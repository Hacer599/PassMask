package dev.faspadio.passmask;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

final class MaskTexture {
    private static final Identifier[] TEXTURES = {
            new Identifier("faspadio-chatblur", "textures/gui/mosaic-band.png"),
            new Identifier("faspadio-chatblur", "textures/gui/soft-band.png"),
            new Identifier("faspadio-chatblur", "textures/gui/black-band.png")
    };

    private MaskTexture() {
    }

    static void draw(DrawContext context, int x, int y, int width, int height) {
        Identifier texture = TEXTURES[PassMaskConfig.getStyle().ordinal()];
        context.drawTexture(texture, x, y, 0, 0, width, height, 256, 48);
    }
}
