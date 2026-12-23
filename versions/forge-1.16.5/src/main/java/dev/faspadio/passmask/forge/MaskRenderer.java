package dev.faspadio.passmask.forge;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.faspadio.passmask.MaskLayout;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.util.ResourceLocation;

public final class MaskRenderer {
    private static final ResourceLocation MOSAIC = new ResourceLocation("faspadio-chatblur", "textures/gui/mosaic-band.png");
    private static final ResourceLocation SOFT = new ResourceLocation("faspadio-chatblur", "textures/gui/soft-band.png");
    private static final ResourceLocation BLACK = new ResourceLocation("faspadio-chatblur", "textures/gui/black-band.png");

    private static ResourceLocation texture() {
        switch (PassMaskForge.getStyle()) {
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

    public static void render(TextFieldWidget box, FontRenderer font, MatrixStack stack,
                              int displayPos, int highlight) {
        if (!box.isVisible() || box.getInnerWidth() <= 0) {
            return;
        }
        String raw = box.getValue();
        int offset = Math.max(0, Math.min(displayPos, raw.length()));
        int visible = font.plainSubstrByWidth(raw.substring(offset), box.getInnerWidth()).length();
        MaskLayout layout = MaskLayout.create(raw, offset, visible, box.getCursorPosition(), highlight,
                box.getInnerWidth(), font::width);
        int x = box.x;
        int y = box.y;
        if (layout.maskRight > layout.maskLeft) {
            AbstractGui.fill(stack, x + layout.maskLeft, y - 2, x + layout.maskRight, y + 11, 0xFF000000);
            Minecraft.getInstance().getTextureManager().bind(texture());
            RenderSystem.color4f(1, 1, 1, 1);
            RenderSystem.enableBlend();
            AbstractGui.blit(stack, x + layout.maskLeft, y - 2, layout.maskRight - layout.maskLeft, 13,
                    0, 0, 256, 48, 256, 48);
            RenderSystem.disableBlend();
        }
    }
}
