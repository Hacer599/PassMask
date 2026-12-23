package dev.faspadio.passmask.forge;

import dev.faspadio.passmask.PasswordMask;
import dev.faspadio.passmask.MaskStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiTextField;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;

import java.lang.reflect.Field;

@Mod(modid = "passmask", name = "PassMask", version = "1.0", clientSideOnly = true,
        acceptedMinecraftVersions = "[1.12.2]", guiFactory = "dev.faspadio.passmask.forge.PassMaskGuiFactory")
public final class PassMaskForge {
    static Configuration settings;
    private static final Field INPUT = ObfuscationReflectionHelper.findField(GuiChat.class, "field_146415_a");
    private static final Field DISPLAY = ObfuscationReflectionHelper.findField(GuiTextField.class, "field_146225_q");
    private static final Field FONT = ObfuscationReflectionHelper.findField(GuiTextField.class, "field_146211_a");

    @Mod.EventHandler
    public void initialize(FMLPreInitializationEvent event) {
        settings = new Configuration(event.getSuggestedConfigurationFile());
        settings.load();
        settings.get("general", "enabled", true).setLanguageKey("passmask.config.enabled");
        settings.get("general", "style", "mosaic").setLanguageKey("passmask.config.style");
        settings.save();
        MinecraftForge.EVENT_BUS.register(this);
    }

    static boolean enabled() {
        return settings.get("general", "enabled", true).getBoolean();
    }

    public static MaskStyle getStyle() {
        try {
            return MaskStyle.fromId(settings.get("general", "style", "mosaic").getString());
        } catch (RuntimeException exception) {
            return MaskStyle.MOSAIC;
        }
    }

    public static boolean setStyle(MaskStyle value) {
        return value != null && saveSetting("style", value.id());
    }

    public static boolean setEnabled(boolean value) {
        return saveSetting("enabled", Boolean.toString(value));
    }

    private static boolean saveSetting(String name, String value) {
        net.minecraftforge.common.config.Property property;
        String previous;
        try {
            property = settings.getCategory("general").get(name);
            previous = property.getString();
        } catch (RuntimeException exception) {
            return false;
        }
        try {
            property.set(value);
            settings.save();
            if (!settings.hasChanged()) {
                return true;
            }
        } catch (RuntimeException exception) {
            property.set(previous);
            return false;
        }
        property.set(previous);
        return false;
    }

    @SubscribeEvent
    public void settingsChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if ("passmask".equals(event.getModID())) {
            settings.save();
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void draw(GuiScreenEvent.DrawScreenEvent.Pre event) throws IllegalAccessException {
        if (!(event.getGui() instanceof GuiChat)) {
            return;
        }
        GuiTextField input = (GuiTextField) INPUT.get(event.getGui());
        if (input == null) {
            return;
        }
        FontRenderer renderer = (FontRenderer) FONT.get(input);
        if (!(renderer instanceof PasswordFont)) {
            renderer = new PasswordFont(renderer, input);
            FONT.set(input, renderer);
        }
        ((PasswordFont) renderer).beginFrame(DISPLAY.getInt(input));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void key(GuiScreenEvent.KeyboardInputEvent.Pre event) throws IllegalAccessException {
        if (!enabled() || !(event.getGui() instanceof GuiChat) || !Keyboard.getEventKeyState()) {
            return;
        }
        String raw = ((GuiTextField) INPUT.get(event.getGui())).getText();
        if (PasswordMask.start(raw) < 0) {
            return;
        }
        int key = Keyboard.getEventKey();
        if (key == Keyboard.KEY_TAB) {
            event.setCanceled(true);
            return;
        }
        if (key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER) {
            event.setCanceled(true);
            event.getGui().sendChatMessage(raw.trim(), false);
            Minecraft.getMinecraft().displayGuiScreen(null);
        }
    }
}
