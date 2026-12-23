package dev.faspadio.passmask.mixin;

import dev.faspadio.passmask.ProtectedInput;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CommandSuggestions.class)
public abstract class CommandSuggestionsMixin {
    @Shadow @Final private EditBox input;
    @Shadow private boolean commandsAllowed;
    @Shadow public abstract void hide();

    @Unique
    private boolean passmask$hidden() {
        return ((ProtectedInput) input).passmask$isProtected();
    }

    @Inject(method = "updateCommandInfo", at = @At("HEAD"), cancellable = true)
    private void passmask$noCompletionRequests(CallbackInfo ci) {
        if (passmask$hidden()) {
            input.setSuggestion(null);
            hide();
            ci.cancel();
        }
    }

    @Inject(method = "updateUsageInfo", at = @At("HEAD"), cancellable = true)
    private void passmask$noUsage(CallbackInfo ci) {
        if (passmask$hidden()) {
            ci.cancel();
        }
    }

    @Inject(method = {"extractRenderState", "showSuggestions"}, at = @At("HEAD"), cancellable = true)
    private void passmask$hideUsage(CallbackInfo ci) {
        if (passmask$hidden()) {
            ci.cancel();
        }
    }

    @Inject(method = "extractSuggestions", at = @At("HEAD"), cancellable = true)
    private void passmask$hideSuggestions(GuiGraphicsExtractor graphics, CallbackInfoReturnable<Boolean> cir) {
        if (passmask$hidden()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getNarrationMessage", at = @At("HEAD"), cancellable = true)
    private void passmask$noNarration(CallbackInfoReturnable<Component> cir) {
        if (passmask$hidden()) {
            cir.setReturnValue(Component.empty());
        }
    }

    @Inject(method = "hasAllowedInput", at = @At("HEAD"), cancellable = true)
    private void passmask$allowSubmit(CallbackInfoReturnable<Boolean> cir) {
        if (passmask$hidden()) {
            cir.setReturnValue(commandsAllowed);
        }
    }
}
