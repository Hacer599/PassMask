package dev.faspadio.passmask.neoforge;

import dev.faspadio.passmask.MaskStyle;
import net.neoforged.fml.ModContainer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = "passmask", dist = Dist.CLIENT)
public final class PassMaskNeoForge {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final ModConfigSpec.BooleanValue ENABLED = BUILDER.define("enabled", true);
    private static final ModConfigSpec.ConfigValue<String> STYLE = BUILDER.define("style", "mosaic");
    private static final ModConfigSpec SPEC = BUILDER.build();

    public PassMaskNeoForge(ModContainer container) {
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT, SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new PassMaskScreen(parent));
    }

    public static boolean enabled() {
        return ENABLED.get();
    }

    public static MaskStyle getStyle() {
        try {
            return MaskStyle.fromId(STYLE.get());
        } catch (RuntimeException exception) {
            return MaskStyle.MOSAIC;
        }
    }

    public static boolean setStyle(MaskStyle value) {
        if (value == null) {
            return false;
        }
        String previous;
        try {
            previous = STYLE.get();
        } catch (RuntimeException exception) {
            return false;
        }
        try {
            STYLE.set(value.id());
            SPEC.save();
            return true;
        } catch (RuntimeException exception) {
            try {
                STYLE.set(previous);
            } catch (RuntimeException rollbackException) {
                exception.addSuppressed(rollbackException);
            }
            return false;
        }
    }

    public static boolean setEnabled(boolean value) {
        boolean previous = ENABLED.get();
        try {
            ENABLED.set(value);
            SPEC.save();
            return true;
        } catch (RuntimeException exception) {
            ENABLED.set(previous);
            return false;
        }
    }
}
