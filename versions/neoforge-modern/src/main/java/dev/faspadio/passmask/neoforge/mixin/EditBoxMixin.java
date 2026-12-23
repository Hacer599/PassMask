package dev.faspadio.passmask.neoforge.mixin;

import dev.faspadio.passmask.PasswordMask;
import dev.faspadio.passmask.neoforge.MaskRenderer;
import dev.faspadio.passmask.neoforge.PassMaskNeoForge;
import dev.faspadio.passmask.neoforge.ProtectedInput;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EditBox.class)
public abstract class EditBoxMixin implements ProtectedInput {
    @Shadow @Final private Font font;
    @Shadow private int displayPos;
    @Shadow private int highlightPos;
    @Unique private boolean passmask$chat;
    @Unique private String passmask$prefix = "";

    @Override
    public void passmask$markChatInput() {
        passmask$chat = true;
    }

    @Override
    public boolean passmask$isProtected() {
        EditBox input = (EditBox) (Object) this;
        return passmask$chat && PassMaskNeoForge.enabled() && PasswordMask.start(input.getValue()) >= 0;
    }

    @Inject(method = "renderWidget", at = @At("HEAD"))
    private void passmask$render(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (passmask$isProtected()) {
            EditBox box = (EditBox) (Object) this;
            passmask$prefix = PasswordMask.visiblePrefix(box.getValue(), displayPos);
            MaskRenderer.render(box, font, graphics, displayPos, highlightPos);
        }
    }

    @Redirect(method = "renderWidget", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;III)I"))
    private int passmask$drawSafeText(GuiGraphics graphics, Font renderer, FormattedCharSequence text,
                                      int x, int y, int color) {
        if (!passmask$isProtected()) {
            return graphics.drawString(renderer, text, x, y, color);
        }
        int[] length = {0};
        text.accept((index, style, point) -> {
            length[0] += Character.charCount(point);
            return true;
        });
        int count = Math.min(length[0], passmask$prefix.length());
        String safe = passmask$prefix.substring(0, count);
        passmask$prefix = passmask$prefix.substring(count);
        if (!safe.isEmpty()) {
            graphics.drawString(renderer, safe, x, y, color);
        }
        return x + (int) renderer.getSplitter().stringWidth(text) + 1;
    }

    @Inject(method = "createNarrationMessage", at = @At("HEAD"), cancellable = true)
    private void passmask$narration(CallbackInfoReturnable<MutableComponent> cir) {
        if (passmask$isProtected()) {
            cir.setReturnValue(Component.translatable("passmask.narration.hidden"));
        }
    }
}
