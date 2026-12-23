package dev.faspadio.passmask.screen;

import dev.faspadio.passmask.config.PassMaskConfig;
import dev.faspadio.passmask.ScreenLayout;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class PassMaskScreen extends Screen {
    private final Screen parent;
    private MultiLineLabel description = MultiLineLabel.EMPTY;
    private MultiLineLabel saveError = MultiLineLabel.EMPTY;
    private boolean saveFailed;
    private int commandsY;
    private int toggleY;
    private ScreenLayout layout;

    public PassMaskScreen(Screen parent) {
        super(Component.translatable("passmask.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int contentWidth = Math.clamp(width - 32, 1, 320);
        description = MultiLineLabel.create(font, contentWidth, 4,
                Component.translatable("passmask.config.description").withStyle(ChatFormatting.GRAY));
        saveError = MultiLineLabel.create(font, contentWidth, 2,
                Component.translatable("passmask.config.save_error").withStyle(ChatFormatting.RED));
        layout = new ScreenLayout(width, height, description.getLineCount());
        commandsY = layout.commandsY;
        toggleY = layout.toggleY;

        addRenderableWidget(CycleButton.onOffBuilder(PassMaskConfig.isEnabled()).create(
                layout.left, toggleY, layout.contentWidth, layout.buttonHeight,
                Component.translatable("passmask.config.enabled"), (button, value) -> {
                    saveFailed = !PassMaskConfig.setEnabled(value);
                    button.setValue(PassMaskConfig.isEnabled());
                }));
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, _ -> onClose())
                .bounds(layout.left, layout.doneY, layout.contentWidth, layout.buttonHeight)
                .build());
        addRenderableWidget(Button.builder(styleLabel(), button -> {
                    saveFailed = !PassMaskConfig.setStyle(PassMaskConfig.getStyle().next());
                    button.setMessage(styleLabel());
                })
                .bounds(layout.left, layout.styleY, layout.contentWidth, layout.buttonHeight)
                .build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        if (layout.toggleY >= 38) {
            graphics.centeredText(font, title, width / 2, 20, 0xFFFFFFFF);
        }
        if (layout.showDescription) {
            description.visitLines(TextAlignment.CENTER, width / 2, 46, 11, graphics.textRenderer());
            graphics.centeredText(font, Component.translatable("passmask.config.commands"),
                    width / 2, commandsY, 0xFF7EDAC6);
        }
        if (saveFailed && layout.showDescription) {
            saveError.visitLines(TextAlignment.CENTER, width / 2, layout.styleY + layout.buttonHeight + 4, 11, graphics.textRenderer());
        }
        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    private static Component styleLabel() {
        return Component.translatable("passmask.config.style_value",
                Component.translatable("passmask.style." + PassMaskConfig.getStyle().id()));
    }
}
