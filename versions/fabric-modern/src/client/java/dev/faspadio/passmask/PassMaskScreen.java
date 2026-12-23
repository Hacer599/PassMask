package dev.faspadio.passmask;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.text.OrderedText;

import java.util.List;

public final class PassMaskScreen extends Screen {
    private final Screen parent;
    private int contentWidth;
    private ScreenLayout layout;
    private List<OrderedText> description;
    private boolean saveFailed;

    public PassMaskScreen(Screen parent) {
        super(Text.translatable("passmask.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        contentWidth = new ScreenLayout(width, height, 0).contentWidth;
        description = textRenderer.wrapLines(Text.translatable("passmask.config.description"), contentWidth);
        layout = new ScreenLayout(width, height, description.size());
        int left = layout.left;
        addDrawableChild(ButtonWidget.builder(label(PassMaskConfig.isEnabled()), button -> {
            boolean next = !PassMaskConfig.isEnabled();
            saveFailed = !PassMaskConfig.setEnabled(next);
            if (!saveFailed) {
                button.setMessage(label(next));
            }
        }).dimensions(left, layout.toggleY, layout.contentWidth, layout.buttonHeight).build());
        addDrawableChild(ButtonWidget.builder(styleLabel(), button -> {
            saveFailed = !PassMaskConfig.setStyle(PassMaskConfig.getStyle().next());
            if (!saveFailed) {
                button.setMessage(styleLabel());
            }
        }).dimensions(left, layout.styleY, layout.contentWidth, layout.buttonHeight).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), button -> close())
                .dimensions(left, layout.doneY, layout.contentWidth, layout.buttonHeight).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        PassMaskBackground.render(this, context);
        super.render(context, mouseX, mouseY, delta);
        if (layout.toggleY >= 38) {
            context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 20, 0xFFFFFFFF);
        }
        int left = (width - contentWidth) / 2;
        if (layout.showDescription) {
            for (int index = 0; index < description.size(); index++) {
                context.drawTextWithShadow(textRenderer, description.get(index), left, 46 + index * 11, 0xFFD0DCD9);
            }
            drawWrapped(context, Text.translatable("passmask.config.commands"), left, layout.commandsY, 0xFF7EDAC6);
        }
        if (saveFailed && layout.showDescription) {
            int errorY = layout.styleY + layout.buttonHeight + 4;
            List<OrderedText> errorLines = textRenderer.wrapLines(Text.translatable("passmask.config.save_error"), contentWidth);
            for (int index = 0; index < errorLines.size() && errorY + index * 9 + 9 <= layout.doneY; index++) {
                context.drawTextWithShadow(textRenderer, errorLines.get(index), left, errorY + index * 9, 0xFFFF8888);
            }
        }
    }

    private void drawWrapped(DrawContext context, Text text, int left, int top, int color) {
        List<OrderedText> lines = textRenderer.wrapLines(text, contentWidth);
        for (int index = 0; index < lines.size(); index++) {
            context.drawTextWithShadow(textRenderer, lines.get(index), left, top + index * 9, color);
        }
    }

    private static Text label(boolean enabled) {
        return Text.translatable("passmask.config.enabled", enabled
                ? Text.translatable("passmask.config.on") : Text.translatable("passmask.config.off"));
    }

    private static Text styleLabel() {
        return Text.translatable("passmask.config.style_value",
                Text.translatable("passmask.style." + PassMaskConfig.getStyle().id()));
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
