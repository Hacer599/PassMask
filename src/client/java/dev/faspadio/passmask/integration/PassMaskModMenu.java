package dev.faspadio.passmask.integration;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.faspadio.passmask.screen.PassMaskScreen;

public final class PassMaskModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return PassMaskScreen::new;
    }
}
