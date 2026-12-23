package dev.faspadio.passmask.mixin;

import dev.faspadio.passmask.PasswordMask;
import dev.faspadio.passmask.ProtectedInput;
import dev.faspadio.passmask.config.PassMaskConfig;
import dev.faspadio.passmask.render.PasswordRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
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
    @Shadow private int textX;
    @Shadow private int textY;
    @Unique private boolean passmask$chatInput;
    @Unique private String passmask$prefix = "";
    @Unique private boolean passmask$painted;

    @Override
    public void passmask$markChatInput() {
        passmask$chatInput = true;
    }

    @Override
    public boolean passmask$isProtected() {
        return passmask$chatInput && PassMaskConfig.isEnabled()
                && PasswordMask.start(((EditBox) (Object) this).getValue()) >= 0;
    }

    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"))
    private void passmask$render(CallbackInfo ci) {
        passmask$painted = false;
        if (passmask$isProtected()) {
            passmask$prefix = PasswordMask.visiblePrefix(((EditBox) (Object) this).getValue(), displayPos);
        }
    }

    @Redirect(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V"))
    private void passmask$drawSafeText(GuiGraphicsExtractor graphics, Font renderer, FormattedCharSequence text,
                                      int x, int y, int color, boolean shadow) {
        if (!passmask$isProtected()) {
            graphics.text(renderer, text, x, y, color, shadow);
            return;
        }
        if (!passmask$painted) {
            PasswordRenderer.render((EditBox) (Object) this, font, graphics,
                    displayPos, highlightPos, textX, textY);
            passmask$painted = true;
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
            graphics.text(renderer, safe, x, y, color, shadow);
        }
    }

    @Redirect(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;setPreeditOverlay(Lnet/minecraft/client/gui/components/Renderable;)V"))
    private void passmask$hidePreedit(GuiGraphicsExtractor graphics, Renderable overlay) {
        if (!passmask$isProtected()) {
            graphics.setPreeditOverlay(overlay);
        }
    }

    @Inject(method = "createNarrationMessage", at = @At("HEAD"), cancellable = true)
    private void passmask$narration(CallbackInfoReturnable<MutableComponent> cir) {
        if (passmask$isProtected()) {
            cir.setReturnValue(Component.translatable("passmask.narration.hidden"));
        }
    }
}
