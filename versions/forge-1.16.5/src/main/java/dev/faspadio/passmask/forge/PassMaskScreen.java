package dev.faspadio.passmask.forge;

import dev.faspadio.passmask.ScreenLayout;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;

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
        super(new StringTextComponent("PassMask"));
        this.parent = parent;
    }

    private TranslationTextComponent toggleLabel() {
        return new TranslationTextComponent("options.generic_value",
                new TranslationTextComponent("passmask.config.enabled"),
                new TranslationTextComponent(PassMaskForge.enabled() ? "options.on" : "options.off"));
    }

    private TranslationTextComponent styleLabel() {
        return new TranslationTextComponent("options.generic_value",
                new TranslationTextComponent("passmask.config.style"),
                new TranslationTextComponent("passmask.style." + PassMaskForge.getStyle().id()));
    }

    @Override
    protected void init() {
        layout = new ScreenLayout(width, height, 0);
        addButton(new Button(layout.left, layout.toggleY, layout.contentWidth, layout.buttonHeight,
                toggleLabel(), button -> {
                    saveFailed = !PassMaskForge.setEnabled(!PassMaskForge.enabled());
                    button.setMessage(toggleLabel());
                }));
        addButton(new Button(layout.left, layout.styleY, layout.contentWidth, layout.buttonHeight,
                styleLabel(), button -> {
                    saveFailed = !PassMaskForge.setStyle(PassMaskForge.getStyle().next());
                    button.setMessage(styleLabel());
                }));
        addButton(new Button(layout.left, layout.doneY, layout.contentWidth, layout.buttonHeight,
                new TranslationTextComponent("gui.done"), button -> onClose()));
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float delta) {
        renderBackground(stack);
        if (layout.toggleY >= 38) {
            drawCenteredString(stack, font, title, width / 2, 20, 0xFFFFFFFF);
        }
        if (saveFailed) {
            if (errorY() >= 0) {
                drawCenteredString(stack, font, new TranslationTextComponent("passmask.config.save_error"),
                        width / 2, errorY(), 0xFFFF8888);
            }
        }
        super.render(stack, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
