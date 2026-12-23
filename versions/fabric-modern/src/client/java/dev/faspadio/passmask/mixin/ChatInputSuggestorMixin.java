package dev.faspadio.passmask.mixin;

import dev.faspadio.passmask.ProtectedInput;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatInputSuggestor;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatInputSuggestor.class)
public abstract class ChatInputSuggestorMixin {
    @Shadow @Final TextFieldWidget textField;

    @Inject(method = "refresh", at = @At("HEAD"), cancellable = true)
    private void passmask$stopSuggestions(CallbackInfo callback) {
        if (((ProtectedInput) textField).passmask$isProtected()) {
            textField.setSuggestion(null);
            ((ChatInputSuggestor) (Object) this).clearWindow();
            callback.cancel();
        }
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void passmask$hideRender(DrawContext context, int mouseX, int mouseY, CallbackInfo callback) {
        if (((ProtectedInput) textField).passmask$isProtected()) {
            callback.cancel();
        }
    }

    @Inject(method = "show", at = @At("HEAD"), cancellable = true)
    private void passmask$hideShow(boolean narrateFirstSuggestion, CallbackInfo callback) {
        if (((ProtectedInput) textField).passmask$isProtected()) {
            callback.cancel();
        }
    }

    @Inject(method = "getNarration", at = @At("HEAD"), cancellable = true)
    private void passmask$hideNarration(CallbackInfoReturnable<Text> callback) {
        if (((ProtectedInput) textField).passmask$isProtected()) {
            callback.setReturnValue(Text.empty());
        }
    }
}
