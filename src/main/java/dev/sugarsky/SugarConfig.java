package dev.sugarsky;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public final class SugarConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path file = FabricLoader.getInstance().getConfigDir().resolve("sugarsky.json");

    public boolean hud = true;
    public boolean trackers = true;
    public boolean purse = true;
    public boolean popups = true;
    public boolean sounds = true;
    public int theme = 0;

    public String purseText = "—";
    public int dungeonScore = 0;
    public int rngDrops = 0;
    public int skillUps = 0;

    public String themeName() {
        return switch (theme) {
            case 1 -> "Cotton Candy";
            case 2 -> "Lavender";
            case 3 -> "Mint";
            default -> "Rose Quartz";
        };
    }

    public int accent() {
        return switch (theme) {
            case 1 -> 0xFFFF9FCB;
            case 2 -> 0xFFC7A6FF;
            case 3 -> 0xFF9DE8C5;
            default -> 0xFFFFB6C8;
        };
    }

    public void load() {
        try {
            if (!Files.exists(file)) return;
            SugarConfig loaded = GSON.fromJson(Files.readString(file), SugarConfig.class);
            if (loaded == null) return;
            hud = loaded.hud;
            trackers = loaded.trackers;
            purse = loaded.purse;
            popups = loaded.popups;
            sounds = loaded.sounds;
            theme = Math.floorMod(loaded.theme, 4);
            purseText = loaded.purseText == null ? "—" : loaded.purseText;
            dungeonScore = loaded.dungeonScore;
            rngDrops = loaded.rngDrops;
            skillUps = loaded.skillUps;
        } catch (Exception ignored) {
            // Keep safe defaults if the config is malformed.
        }
    }

    public void save() {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(this));
        } catch (Exception ignored) {
            // Config persistence must never crash the client.
        }
    }
}
