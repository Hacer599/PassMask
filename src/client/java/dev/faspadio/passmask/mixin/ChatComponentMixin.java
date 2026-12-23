package dev.faspadio.passmask.mixin;

import dev.faspadio.passmask.PasswordMask;
import dev.faspadio.passmask.config.PassMaskConfig;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin {
    @Inject(method = {"addRecentChat", "saveAsDraft"}, at = @At("HEAD"), cancellable = true)
    private void passmask$skipSecrets(String text, CallbackInfo ci) {
        if (PassMaskConfig.isEnabled() && PasswordMask.start(text) >= 0) {
            ci.cancel();
        }
    }
}
