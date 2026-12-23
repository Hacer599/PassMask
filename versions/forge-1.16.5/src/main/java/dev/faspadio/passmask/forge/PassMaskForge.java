package dev.faspadio.passmask.forge;

import dev.faspadio.passmask.MaskStyle;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import org.apache.commons.lang3.tuple.Pair;

@Mod("passmask")
public final class PassMaskForge {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    private static final ForgeConfigSpec.BooleanValue ENABLED = BUILDER.define("enabled", true);
    private static final ForgeConfigSpec.ConfigValue<String> STYLE = BUILDER.define("style", "mosaic");
    private static final ForgeConfigSpec SPEC = BUILDER.build();

    public PassMaskForge() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, SPEC);
        ModLoadingContext.get().registerExtensionPoint(ExtensionPoint.DISPLAYTEST,
                () -> Pair.of(() -> "client", (remote, server) -> server));
        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> ClientSetup::initialize);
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
