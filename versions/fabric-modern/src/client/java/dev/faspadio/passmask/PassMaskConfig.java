package dev.faspadio.passmask;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;

public final class PassMaskConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("PassMask");
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("faspadio-chatblur.json");
    private static boolean enabled = true;
    private static MaskStyle style = MaskStyle.MOSAIC;

    private PassMaskConfig() {
    }

    public static void load() {
        enabled = true;
        style = MaskStyle.MOSAIC;
        if (Files.notExists(FILE)) {
            return;
        }
        try {
            JsonObject object = JsonParser.parseString(Files.readString(FILE, StandardCharsets.UTF_8)).getAsJsonObject();
            if (object.has("enabled") && object.get("enabled").isJsonPrimitive()
                    && object.get("enabled").getAsJsonPrimitive().isBoolean()) {
                enabled = object.get("enabled").getAsBoolean();
            }
            if (object.has("style") && object.get("style").isJsonPrimitive()
                    && object.get("style").getAsJsonPrimitive().isString()) {
                style = MaskStyle.fromId(object.get("style").getAsString());
            }
        } catch (IOException | RuntimeException exception) {
            enabled = true;
            style = MaskStyle.MOSAIC;
            LOGGER.warn("Unable to read PassMask settings; password masking remains enabled ({}).",
                    exception.getClass().getSimpleName());
        }
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static boolean setEnabled(boolean value) {
        return save(value, style);
    }

    public static MaskStyle getStyle() {
        return style;
    }

    public static boolean setStyle(MaskStyle value) {
        return save(enabled, value == null ? MaskStyle.MOSAIC : value);
    }

    private static boolean save(boolean enabledValue, MaskStyle styleValue) {
        Path temporary = null;
        try {
            Files.createDirectories(FILE.getParent());
            JsonObject object = new JsonObject();
            object.addProperty("enabled", enabledValue);
            object.addProperty("style", styleValue.id());
            temporary = Files.createTempFile(FILE.getParent(), "passmask-", ".tmp");
            Files.writeString(temporary, object.toString() + System.lineSeparator(), StandardCharsets.UTF_8);
            try {
                Files.move(temporary, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, FILE, StandardCopyOption.REPLACE_EXISTING);
            }
            enabled = enabledValue;
            style = styleValue;
            return true;
        } catch (IOException | SecurityException exception) {
            LOGGER.warn("Unable to save PassMask settings ({}).", exception.getClass().getSimpleName());
            return false;
        } finally {
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException | SecurityException exception) {
                    LOGGER.warn("Unable to remove a temporary PassMask settings file ({}).",
                            exception.getClass().getSimpleName());
                }
            }
        }
    }
}
