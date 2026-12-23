package dev.faspadio.passmask.forge;

import dev.faspadio.passmask.MaskLayout;
import dev.faspadio.passmask.PasswordMask;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

final class PasswordFont extends FontRenderer {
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
    private final FontRenderer delegate;
    private final GuiTextField input;
    private MaskLayout layout;
    private String prefix = "";
    private int remaining;
    private boolean painted;

    PasswordFont(FontRenderer delegate, GuiTextField input) {
        super(Minecraft.getMinecraft().gameSettings, new ResourceLocation("textures/font/ascii.png"),
                Minecraft.getMinecraft().getTextureManager(), delegate.getUnicodeFlag());
        this.delegate = delegate;
        this.input = input;
        FONT_HEIGHT = delegate.FONT_HEIGHT;
    }

    void beginFrame(int displayPosition) {
        layout = null;
        painted = false;
        prefix = "";
        remaining = 0;
        String value = input.getText();
        if (!PassMaskForge.enabled() || PasswordMask.start(value) < 0) {
            return;
        }
        int offset = Math.max(0, Math.min(displayPosition, value.length()));
        int width = Math.max(0, input.getWidth());
        remaining = delegate.trimStringToWidth(value.substring(offset), width).length();
        prefix = PasswordMask.visiblePrefix(value, offset);
        layout = MaskLayout.create(value, offset, remaining, input.getCursorPosition(),
                input.getSelectionEnd(), width, delegate::getStringWidth);
    }

    @Override
    public int drawStringWithShadow(String text, float positionX, float positionY, int color) {
        if (layout == null) {
            return delegate.drawStringWithShadow(text, positionX, positionY, color);
        }
        if (!painted) {
            paintMask();
            painted = true;
        }
        if (remaining == 0 && "_".equals(text)) {
            return delegate.drawStringWithShadow(text, positionX, positionY, color);
        }
        int count = Math.min(text.length(), prefix.length());
        String safe = prefix.substring(0, count);
        prefix = prefix.substring(count);
        remaining = Math.max(0, remaining - text.length());
        if (!safe.isEmpty()) {
            delegate.drawStringWithShadow(safe, positionX, positionY, color);
        }
        return (int) (positionX + delegate.getStringWidth(text)) + 1;
    }

    private void paintMask() {
        if (!input.getVisible() || layout.maskLeft >= layout.maskRight) {
            return;
        }
        int originX = input.x + (input.getEnableBackgroundDrawing() ? 4 : 0);
        int originY = input.getEnableBackgroundDrawing() ? input.y + (input.height - 8) / 2 : input.y;
        Gui.drawRect(originX + layout.maskLeft, originY - 2, originX + layout.maskRight, originY + 11, 0xFF000000);
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture());
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableBlend();
        Gui.drawScaledCustomSizeModalRect(originX + layout.maskLeft, originY - 2, 0, 0, 256, 48,
                layout.maskRight - layout.maskLeft, 13, 256, 48);
        GlStateManager.disableBlend();
    }

    @Override
    public int getStringWidth(String text) {
        return delegate.getStringWidth(text);
    }

    @Override
    public int getCharWidth(char character) {
        return delegate.getCharWidth(character);
    }

    @Override
    public String trimStringToWidth(String text, int width) {
        return delegate.trimStringToWidth(text, width);
    }

    @Override
    public String trimStringToWidth(String text, int width, boolean reverse) {
        return delegate.trimStringToWidth(text, width, reverse);
    }
}
