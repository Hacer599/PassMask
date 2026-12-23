package dev.faspadio.passmask.forge;

import net.minecraftforge.fml.ExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;

public final class ClientSetup {
    private ClientSetup() {
    }

    public static void initialize() {
        ModLoadingContext.get().registerExtensionPoint(ExtensionPoint.CONFIGGUIFACTORY,
                () -> (client, parent) -> new PassMaskScreen(parent));
    }
}
