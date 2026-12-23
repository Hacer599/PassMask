package dev.faspadio.passmask.neoforge.mixin;

import dev.faspadio.passmask.PasswordMask;
import dev.faspadio.passmask.neoforge.PassMaskNeoForge;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatComponent.class)
public abstract class ChatHistoryMixin {
    @Inject(method = "addRecentChat", at = @At("HEAD"), cancellable = true)
    private void passmask$skip(String text, CallbackInfo ci) {
        if (PassMaskNeoForge.enabled() && PasswordMask.start(text) >= 0) {
            ci.cancel();
        }
    }
}
