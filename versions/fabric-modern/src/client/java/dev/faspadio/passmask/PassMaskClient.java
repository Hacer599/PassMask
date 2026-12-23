package dev.faspadio.passmask;

import net.fabricmc.api.ClientModInitializer;

public final class PassMaskClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        PassMaskConfig.load();
    }
}
