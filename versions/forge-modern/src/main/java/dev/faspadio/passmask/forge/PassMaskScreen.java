package dev.faspadio.passmask.forge;

import dev.faspadio.passmask.ScreenLayout;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class PassMaskScreen extends Screen {
    private final Screen parent;
    private boolean saveFailed;

    private int errorY() {
        if (layout.styleY - layout.toggleY - layout.buttonHeight >= 14) {
            return layout.styleY - 12;
        }
        return layout.toggleY >= 52 ? layout.toggleY - 12 : -1;
    }
    private ScreenLayout layout;

    public PassMaskScreen(Screen parent) {
        super(Component.translatable("passmask.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        layout = new ScreenLayout(width, height, 0);
        addRenderableWidget(Button.builder(label(), button -> {
            saveFailed = !PassMaskForge.setEnabled(!PassMaskForge.enabled());
            button.setMessage(label());
        }).bounds(layout.left, layout.toggleY, layout.contentWidth, layout.buttonHeight).build());
        addRenderableWidget(Button.builder(styleLabel(), button -> {
            saveFailed = !PassMaskForge.setStyle(PassMaskForge.getStyle().next());
            button.setMessage(styleLabel());
        }).bounds(layout.left, layout.styleY, layout.contentWidth, layout.buttonHeight).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                .bounds(layout.left, layout.doneY, layout.contentWidth, layout.buttonHeight).build());
    }

    private Component styleLabel() {
        return Component.translatable("passmask.config.style").append(": ")
                .append(Component.translatable("passmask.style." + PassMaskForge.getStyle().id()));
    }

    private Component label() {
        return Component.translatable("passmask.config.enabled").append(": ")
                .append(Component.translatable(PassMaskForge.enabled() ? "passmask.config.on" : "passmask.config.off"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics);
        if (layout.toggleY >= 38) {
            graphics.drawCenteredString(font, title, width / 2, 20, 0xFFFFFFFF);
        }
        super.render(graphics, mouseX, mouseY, delta);
        if (saveFailed && errorY() >= 0) {
            graphics.drawCenteredString(font, Component.translatable("passmask.config.save_error"),
                    width / 2, errorY(), 0xFFFF8888);
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
