package dev.faspadio.passmask.neoforge;

import dev.faspadio.passmask.PasswordMask;
import dev.faspadio.passmask.MaskLayout;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.Font;
import net.minecraft.resources.ResourceLocation;

public final class MaskRenderer {
    private static final ResourceLocation MOSAIC = ResourceLocation.fromNamespaceAndPath("faspadio-chatblur", "textures/gui/mosaic-band.png");
    private static final ResourceLocation SOFT = ResourceLocation.fromNamespaceAndPath("faspadio-chatblur", "textures/gui/soft-band.png");
    private static final ResourceLocation BLACK = ResourceLocation.fromNamespaceAndPath("faspadio-chatblur", "textures/gui/black-band.png");

    private static ResourceLocation texture() {
        switch (PassMaskNeoForge.getStyle()) {
            case SOFT:
                return SOFT;
            case BLACK:
                return BLACK;
            default:
                return MOSAIC;
        }
    }

    private MaskRenderer() {
    }

    public static void render(EditBox box, Font font, GuiGraphics graphics, int displayPos, int highlightPos) {
        String raw = box.getValue();
        int start = PasswordMask.start(raw);
        int width = box.getInnerWidth();
        if (start < 0 || !box.isVisible() || width <= 0) {
            return;
        }
        int originX = box.getX();
        int originY = box.getY();
        int offset = Math.max(0, Math.min(displayPos, raw.length()));
        int visible = font.plainSubstrByWidth(raw.substring(offset), width).length();
        MaskLayout layout = MaskLayout.create(
                raw, offset, visible, box.getCursorPosition(), highlightPos, width, font::width);
        graphics.enableScissor(originX, originY - 2, originX + width, originY + box.getHeight() + 2);
        try {
            if (layout.maskLeft < layout.maskRight) {
                graphics.fill(originX + layout.maskLeft, originY - 2, originX + layout.maskRight, originY + 11, 0xFF000000);
                graphics.blit(texture(), originX + layout.maskLeft, originY - 2, 0, 0f, 0f,
                        layout.maskRight - layout.maskLeft, 13, 256, 48);
            }
        } finally {
            graphics.disableScissor();
        }
    }
}
