package dev.faspadio.passmask.forge;

import dev.faspadio.passmask.config.PassMaskConfig;
import dev.faspadio.passmask.screen.PassMaskScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(value = "passmask", dist = Dist.CLIENT)
public final class PassMaskForge {
    public PassMaskForge(FMLJavaModLoadingContext context) {
        PassMaskConfig.load();
        ConfigScreenHandler.ConfigScreenFactory.register(context, PassMaskScreen::new);
    }
}
