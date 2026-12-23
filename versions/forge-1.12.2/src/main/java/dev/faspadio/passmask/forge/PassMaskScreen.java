package dev.faspadio.passmask.forge;

import dev.faspadio.passmask.ScreenLayout;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

public final class PassMaskScreen extends GuiScreen {
    private final GuiScreen parent;
    private ScreenLayout layout;
    private boolean saveFailed;

    private int errorY() {
        if (layout.styleY - layout.toggleY - layout.buttonHeight >= 14) {
            return layout.styleY - 12;
        }
        return layout.toggleY >= 52 ? layout.toggleY - 12 : -1;
    }

    public PassMaskScreen(GuiScreen parent) {
        this.parent = parent;
    }

    private String toggleLabel() {
        return I18n.format("options.generic_value", I18n.format("passmask.config.enabled"),
                I18n.format(PassMaskForge.enabled() ? "options.on" : "options.off"));
    }

    private String styleLabel() {
        return I18n.format("options.generic_value", I18n.format("passmask.config.style"),
                I18n.format("passmask.style." + PassMaskForge.getStyle().id()));
    }

    @Override
    public void initGui() {
        layout = new ScreenLayout(width, height, 0);
        buttonList.clear();
        buttonList.add(new GuiButton(0, layout.left, layout.toggleY, layout.contentWidth,
                layout.buttonHeight, toggleLabel()));
        buttonList.add(new GuiButton(1, layout.left, layout.styleY, layout.contentWidth,
                layout.buttonHeight, styleLabel()));
        buttonList.add(new GuiButton(2, layout.left, layout.doneY, layout.contentWidth,
                layout.buttonHeight, I18n.format("gui.done")));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 0) {
            saveFailed = !PassMaskForge.setEnabled(!PassMaskForge.enabled());
            button.displayString = toggleLabel();
        } else if (button.id == 1) {
            saveFailed = !PassMaskForge.setStyle(PassMaskForge.getStyle().next());
            button.displayString = styleLabel();
        } else if (button.id == 2) {
            mc.displayGuiScreen(parent);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        if (layout.toggleY >= 38) {
            drawCenteredString(fontRenderer, "PassMask", width / 2, 20, 0xFFFFFFFF);
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
        if (saveFailed && errorY() >= 0) {
            drawCenteredString(fontRenderer, I18n.format("passmask.config.save_error"),
                    width / 2, errorY(), 0xFFFF8888);
        }
    }
}
