package dev.faspadio.passmask.forge.mixin;

import dev.faspadio.passmask.PasswordMask;
import dev.faspadio.passmask.forge.PassMaskForge;
import net.minecraft.client.gui.NewChatGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NewChatGui.class)
public abstract class ChatHistoryMixin {
    @Inject(method = "addRecentChat", at = @At("HEAD"), cancellable = true)
    private void passmask$noHistory(String text, CallbackInfo ci) {
        if (PassMaskForge.enabled() && PasswordMask.start(text) >= 0) {
            ci.cancel();
        }
    }
}
