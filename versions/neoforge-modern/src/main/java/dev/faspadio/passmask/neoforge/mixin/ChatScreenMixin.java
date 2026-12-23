package dev.faspadio.passmask.neoforge.mixin;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import dev.faspadio.passmask.PasswordMask;
import dev.faspadio.passmask.neoforge.ProtectedInput;
import dev.faspadio.passmask.neoforge.PassMaskNeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {
    @Shadow protected EditBox input;

    @Inject(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/EditBox;setMaxLength(I)V"))
    private void passmask$mark(CallbackInfo ci) {
        ((ProtectedInput) input).passmask$markChatInput();
    }

    @Redirect(method = "updateNarrationState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/EditBox;getValue()Ljava/lang/String;"))
    private String passmask$hideNarration(EditBox box) {
        return PassMaskNeoForge.enabled() ? PasswordMask.narration(box.getValue()) : box.getValue();
    }
}
