package dev.cosmic.fthelper.config;

import dev.cosmic.fthelper.FTHelperCosmic;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ModuleConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("ft-helper-cosmic.properties");

    public static boolean hud = true;
    public static boolean armor = true;
    public static boolean totems = true;
    public static boolean pearl = true;
    public static boolean coordinates = false;
    public static boolean ping = true;
    public static boolean effects = true;
    public static int hudYOffset = 0;
    public static int theme = 0;

    private ModuleConfig() {}

    public static boolean anyModuleEnabled() {
        return hud || armor || totems || pearl || coordinates || ping || effects;
    }

    public static void setAll(boolean enabled) {
        hud = armor = totems = pearl = coordinates = ping = effects = enabled;
    }

    public static void reset() {
        hud = armor = totems = pearl = ping = effects = true;
        coordinates = false;
        hudYOffset = 0;
        theme = 0;
    }

    public static String themeName() {
        return switch (theme) {
            case 1 -> "NEBULA";
            case 2 -> "ICE";
            default -> "GALAXY";
        };
    }

    public static void nextTheme() {
        theme = (theme + 1) % 3;
    }

    public static int accentColor() {
        return switch (theme) {
            case 1 -> 0xFFFF70C8;
            case 2 -> 0xFF69DFF5;
            default -> 0xFF9B79FF;
        };
    }

    public static void load() {
        if (!Files.exists(FILE)) {
            save();
            return;
        }
        Properties p = new Properties();
        try (InputStream input = Files.newInputStream(FILE)) {
            p.load(input);
            hud = Boolean.parseBoolean(p.getProperty("hud", "true"));
            armor = Boolean.parseBoolean(p.getProperty("armor", "true"));
            totems = Boolean.parseBoolean(p.getProperty("totems", "true"));
            pearl = Boolean.parseBoolean(p.getProperty("pearl", "true"));
            coordinates = Boolean.parseBoolean(p.getProperty("coordinates", "false"));
            ping = Boolean.parseBoolean(p.getProperty("ping", "true"));
            effects = Boolean.parseBoolean(p.getProperty("effects", "true"));
            hudYOffset = Math.max(0, Math.min(80, Integer.parseInt(p.getProperty("hudYOffset", "0"))));
            theme = Math.floorMod(Integer.parseInt(p.getProperty("theme", "0")), 3);
        } catch (IOException | NumberFormatException exception) {
            FTHelperCosmic.LOGGER.error("Could not load Cosmic settings", exception);
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("hud", Boolean.toString(hud));
        p.setProperty("armor", Boolean.toString(armor));
        p.setProperty("totems", Boolean.toString(totems));
        p.setProperty("pearl", Boolean.toString(pearl));
        p.setProperty("coordinates", Boolean.toString(coordinates));
        p.setProperty("ping", Boolean.toString(ping));
        p.setProperty("effects", Boolean.toString(effects));
        p.setProperty("hudYOffset", Integer.toString(hudYOffset));
        p.setProperty("theme", Integer.toString(theme));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                p.store(output, "FT Helper Cosmic settings");
            }
        } catch (IOException exception) {
            FTHelperCosmic.LOGGER.error("Could not save Cosmic settings", exception);
        }
    }
}
