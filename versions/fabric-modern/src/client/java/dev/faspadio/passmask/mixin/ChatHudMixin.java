package dev.faspadio.passmask.mixin;

import dev.faspadio.passmask.PasswordMask;
import dev.faspadio.passmask.PassMaskConfig;
import net.minecraft.client.gui.hud.ChatHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatHud.class)
public abstract class ChatHudMixin {
    @Inject(method = "addToMessageHistory", at = @At("HEAD"), cancellable = true)
    private void passmask$skipSecretHistory(String text, CallbackInfo callback) {
        if (PassMaskConfig.isEnabled() && PasswordMask.start(text) >= 0) {
            callback.cancel();
        }
    }
}
