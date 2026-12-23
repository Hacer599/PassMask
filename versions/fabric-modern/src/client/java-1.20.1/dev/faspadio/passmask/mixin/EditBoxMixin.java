package dev.faspadio.passmask.mixin;

import dev.faspadio.passmask.MaskPainter;
import dev.faspadio.passmask.PassMaskConfig;
import dev.faspadio.passmask.PasswordMask;
import dev.faspadio.passmask.ProtectedInput;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.text.OrderedText;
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
public abstract class EditBoxMixin implements ProtectedInput {
    @Shadow @Final private TextRenderer textRenderer;
    @Shadow private int firstCharacterIndex;
    @Shadow private int selectionEnd;
    @Unique private boolean passmask$chatInput;
    @Unique private String passmask$prefix = "";

    @Override
    public void passmask$markChatInput() {
        passmask$chatInput = true;
    }

    @Override
    public boolean passmask$isProtected() {
        TextFieldWidget field = (TextFieldWidget) (Object) this;
        return passmask$chatInput && PassMaskConfig.isEnabled() && PasswordMask.start(field.getText()) >= 0;
    }

    @Inject(method = "renderButton", at = @At("HEAD"))
    private void passmask$render(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo callback) {
        if (passmask$isProtected()) {
            TextFieldWidget field = (TextFieldWidget) (Object) this;
            passmask$prefix = PasswordMask.visiblePrefix(field.getText(), firstCharacterIndex);
            MaskPainter.paint(field, textRenderer, firstCharacterIndex, selectionEnd, context);
        }
    }

    @Redirect(method = "renderButton", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/OrderedText;III)I"))
    private int passmask$drawSafeText(DrawContext context, TextRenderer renderer, OrderedText text,
                                      int x, int y, int color) {
        if (!passmask$isProtected()) {
            return context.drawTextWithShadow(renderer, text, x, y, color);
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
            context.drawTextWithShadow(renderer, safe, x, y, color);
        }
        return x + (int) renderer.getTextHandler().getWidth(text) + 1;
    }

    @Inject(method = "getNarrationMessage", at = @At("HEAD"), cancellable = true)
    private void passmask$hideNarration(CallbackInfoReturnable<MutableText> callback) {
        if (passmask$isProtected()) {
            callback.setReturnValue(Text.translatable("passmask.narration.hidden").copy());
        }
    }
}
