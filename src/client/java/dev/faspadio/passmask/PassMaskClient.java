package dev.faspadio.passmask;

import dev.faspadio.passmask.config.PassMaskConfig;
import net.fabricmc.api.ClientModInitializer;

public final class PassMaskClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        PassMaskConfig.load();
    }
}
