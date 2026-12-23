package dev.faspadio.passmask.config;

import dev.faspadio.passmask.MaskStyle;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class PassMaskConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("PassMask");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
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

        try (Reader reader = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
            JsonElement root = JsonParser.parseReader(reader);
            if (!root.isJsonObject()) {
                LOGGER.warn("Invalid PassMask settings; password masking remains enabled.");
                return;
            }
            JsonElement value = root.getAsJsonObject().get("enabled");
            JsonElement selectedStyle = root.getAsJsonObject().get("style");
            if (selectedStyle != null && selectedStyle.isJsonPrimitive()
                    && selectedStyle.getAsJsonPrimitive().isString()) {
                style = MaskStyle.fromId(selectedStyle.getAsString());
            }
            if (value == null) {
                return;
            }
            if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean()) {
                LOGGER.warn("Invalid PassMask setting; password masking remains enabled.");
                return;
            }
            enabled = value.getAsBoolean();
        } catch (IOException | RuntimeException exception) {
            enabled = true;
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

    private static boolean save(boolean value, MaskStyle selectedStyle) {
        Path temporary = null;
        try {
            Files.createDirectories(FILE.getParent());
            temporary = Files.createTempFile(FILE.getParent(), "passmask-", ".tmp");
            JsonObject settings = new JsonObject();
            settings.addProperty("enabled", value);
            settings.addProperty("style", selectedStyle.id());
            Files.writeString(temporary, GSON.toJson(settings) + System.lineSeparator(), StandardCharsets.UTF_8);
            try {
                Files.move(temporary, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, FILE, StandardCopyOption.REPLACE_EXISTING);
            }
            enabled = value;
            style = selectedStyle;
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
