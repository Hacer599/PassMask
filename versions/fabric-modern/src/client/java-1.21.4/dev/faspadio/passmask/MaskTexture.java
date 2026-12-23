package dev.faspadio.passmask;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;

final class MaskTexture {
    private static final Identifier[] TEXTURES = {
            Identifier.of("faspadio-chatblur", "textures/gui/mosaic-band.png"),
            Identifier.of("faspadio-chatblur", "textures/gui/soft-band.png"),
            Identifier.of("faspadio-chatblur", "textures/gui/black-band.png")
    };

    private MaskTexture() {
    }

    static void draw(DrawContext context, int x, int y, int width, int height) {
        Identifier texture = TEXTURES[PassMaskConfig.getStyle().ordinal()];
        context.drawTexture(RenderLayer::getGuiTextured, texture, x, y, 0.0F, 0.0F, width, height, 256, 48);
    }
}
