package dev.faspadio.passmask.neoforge;

import dev.faspadio.passmask.config.PassMaskConfig;
import dev.faspadio.passmask.screen.PassMaskScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = "passmask", dist = Dist.CLIENT)
public final class PassMaskNeoForge {
    public PassMaskNeoForge(ModContainer container) {
        PassMaskConfig.load();
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (mod, parent) -> new PassMaskScreen(parent));
    }
}
