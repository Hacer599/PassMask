package dev.faspadio.passmask;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;

public final class MaskPainter {
    private MaskPainter() {
    }

    public static void paint(TextFieldWidget field, TextRenderer renderer, int firstCharacterIndex,
                             int selectionEnd, DrawContext context) {
        String value = field.getText();
        if (!field.isVisible() || field.getInnerWidth() <= 0) {
            return;
        }
        int offset = Math.max(0, Math.min(firstCharacterIndex, value.length()));
        String visible = renderer.trimToWidth(value.substring(offset), field.getInnerWidth());
        MaskLayout layout = MaskLayout.create(value, offset, visible.length(), field.getCursor(),
                selectionEnd, field.getInnerWidth(), renderer::getWidth);
        int x = field.getX();
        int y = field.getY();
        int right = x + field.getInnerWidth();
        context.enableScissor(x, field.getY(), right, field.getY() + field.getHeight());
        try {
            if (layout.maskLeft < layout.maskRight) {
                MaskTexture.draw(context, x + layout.maskLeft, y - 2, layout.maskRight - layout.maskLeft, 13);
            }
        } finally {
            context.disableScissor();
        }
    }
}
