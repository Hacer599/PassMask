package dev.faspadio.passmask.forge.mixin;

import com.mojang.blaze3d.matrix.MatrixStack;
import dev.faspadio.passmask.PasswordMask;
import dev.faspadio.passmask.forge.MaskRenderer;
import dev.faspadio.passmask.forge.PassMaskForge;
import dev.faspadio.passmask.forge.ProtectedInput;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.util.IReorderingProcessor;
import net.minecraft.util.text.IFormattableTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TextFieldWidget.class)
public abstract class TextFieldMixin implements ProtectedInput {
    @Shadow @Final private FontRenderer font;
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
        return passmask$chat && PassMaskForge.enabled()
                && PasswordMask.start(((TextFieldWidget) (Object) this).getValue()) >= 0;
    }

    @Inject(method = "renderButton", at = @At("HEAD"))
    private void passmask$render(MatrixStack stack, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (passmask$isProtected()) {
            TextFieldWidget box = (TextFieldWidget) (Object) this;
            passmask$prefix = PasswordMask.visiblePrefix(box.getValue(), displayPos);
            MaskRenderer.render(box, font, stack, displayPos, highlightPos);
        }
    }

    @Redirect(method = "renderButton", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/FontRenderer;drawShadow(Lcom/mojang/blaze3d/matrix/MatrixStack;Lnet/minecraft/util/IReorderingProcessor;FFI)I"))
    private int passmask$drawSafeText(FontRenderer renderer, MatrixStack stack, IReorderingProcessor text,
                                      float x, float y, int color) {
        if (!passmask$isProtected()) {
            return renderer.drawShadow(stack, text, x, y, color);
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
            renderer.drawShadow(stack, safe, x, y, color);
        }
        return (int) (x + renderer.getSplitter().stringWidth(text)) + 1;
    }

    @Inject(method = "createNarrationMessage", at = @At("HEAD"), cancellable = true)
    private void passmask$narration(CallbackInfoReturnable<IFormattableTextComponent> cir) {
        if (passmask$isProtected()) {
            cir.setReturnValue(new TranslationTextComponent("passmask.narration.hidden"));
        }
    }
}
