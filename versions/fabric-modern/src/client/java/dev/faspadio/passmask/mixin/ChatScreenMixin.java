package dev.faspadio.passmask.mixin;

import dev.faspadio.passmask.PasswordMask;
import dev.faspadio.passmask.PassMaskConfig;
import dev.faspadio.passmask.ProtectedInput;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {
    @Shadow protected TextFieldWidget chatField;

    @Inject(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/widget/TextFieldWidget;setMaxLength(I)V"))
    private void passmask$markInput(CallbackInfo callback) {
        ((ProtectedInput) chatField).passmask$markChatInput();
    }

    @Redirect(method = "addScreenNarrations", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/widget/TextFieldWidget;getText()Ljava/lang/String;"))
    private String passmask$hideNarration(TextFieldWidget field) {
        return PassMaskConfig.isEnabled() ? PasswordMask.narration(field.getText()) : field.getText();
    }
}
