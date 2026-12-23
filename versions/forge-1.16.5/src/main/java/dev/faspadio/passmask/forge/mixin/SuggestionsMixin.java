package dev.faspadio.passmask.forge.mixin;

import com.mojang.brigadier.ParseResults;
import dev.faspadio.passmask.forge.ProtectedInput;
import net.minecraft.client.gui.CommandSuggestionHelper;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.command.ISuggestionProvider;
import net.minecraft.util.IReorderingProcessor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(CommandSuggestionHelper.class)
public abstract class SuggestionsMixin {
    @Shadow @Final private TextFieldWidget input;
    @Shadow @Final private List<IReorderingProcessor> commandUsage;
    @Shadow private ParseResults<ISuggestionProvider> currentParse;
    @Shadow public abstract void setAllowSuggestions(boolean allow);

    @Unique
    private boolean passmask$hidden() {
        return ((ProtectedInput) input).passmask$isProtected();
    }

    @Inject(method = "updateCommandInfo", at = @At("HEAD"), cancellable = true)
    private void passmask$noRequests(CallbackInfo ci) {
        if (passmask$hidden()) {
            input.setSuggestion(null);
            setAllowSuggestions(false);
            commandUsage.clear();
            ci.cancel();
        }
    }

    @Inject(method = {"render", "showSuggestions"}, at = @At("HEAD"), cancellable = true)
    private void passmask$hide(CallbackInfo ci) {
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
    private void passmask$narration(CallbackInfoReturnable<String> cir) {
        if (passmask$hidden()) {
            cir.setReturnValue("");
        }
    }
}
