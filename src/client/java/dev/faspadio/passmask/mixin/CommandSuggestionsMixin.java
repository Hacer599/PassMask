package dev.faspadio.passmask.mixin;

import com.mojang.brigadier.ParseResults;
import dev.faspadio.passmask.ProtectedInput;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(CommandSuggestions.class)
public abstract class CommandSuggestionsMixin {
    @Shadow @Final private EditBox input;
    @Shadow @Final private List<FormattedCharSequence> commandUsage;
    @Shadow private ParseResults<ClientSuggestionProvider> currentParse;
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
            commandUsage.clear();
            ci.cancel();
        }
    }

    @Inject(method = {"extractRenderState", "showSuggestions"}, at = @At("HEAD"), cancellable = true)
    private void passmask$hideSuggestions(CallbackInfo ci) {
        if (passmask$hidden()) {
            ci.cancel();
        }
    }

    @Inject(method = "updateUsageInfo", at = @At("HEAD"), cancellable = true)
    private void passmask$noUsage(CallbackInfo ci) {
        if (passmask$hidden() || currentParse == null) {
            ci.cancel();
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
