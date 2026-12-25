package dev.pastelsky;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Config {
    public boolean damage = true;
    public boolean levelUp = true;
    public boolean purse = true;
    public boolean rarity = true;
    public boolean chat = true;
    public boolean score = true;
    public boolean drops = true;
    public boolean sounds = true;
    public boolean paul = false;
    public float volume = 0.8f;
    public String theme = "SAKURA";

    public List<Integer> damageColors = new ArrayList<>(List.of(0xFFB3C7, 0xFFD6A5, 0xFDFFB6, 0xCAFFBF, 0xA0E7FF, 0xD7BDFF));
    public Map<String, Integer> rarityColors = new LinkedHashMap<>(Map.of(
            "COMMON", 0xF1F1F6, "UNCOMMON", 0xB9F6CA, "RARE", 0xAEC6FF, "EPIC", 0xD1B3FF,
            "LEGENDARY", 0xFFD59E, "MYTHIC", 0xFFADDB, "DIVINE", 0xA8F0FF, "SPECIAL", 0xFFB0B0,
            "VERY SPECIAL", 0xFF9AA2));

    public int purseX = 6, purseY = 6;
    public int scoreX = 6, scoreY = 28;
    public int dropsX = 6, dropsY = 110;

    /** "TIER item" -> times seen. */
    public Map<String, Integer> dropCounts = new LinkedHashMap<>();
    public List<String> recentDrops = new ArrayList<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config instance;

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("pastelsky.json");
    }

    public static Config get() {
        if (instance == null) load();
        return instance;
    }

    private static void load() {
        try {
            if (Files.exists(path())) {
                instance = GSON.fromJson(Files.readString(path(), StandardCharsets.UTF_8), Config.class);
            }
        } catch (IOException | RuntimeException e) {
            PastelSky.LOG.warn("Could not read config, keeping a backup and using defaults", e);
            try {
                Files.copy(path(), path().resolveSibling("pastelsky.json.bak"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {}
        }
        if (instance == null) instance = new Config();
        if (instance.damageColors == null || instance.damageColors.isEmpty()) instance.damageColors = new Config().damageColors;
        if (instance.rarityColors == null) instance.rarityColors = new Config().rarityColors;
        if (instance.dropCounts == null) instance.dropCounts = new LinkedHashMap<>();
        if (instance.recentDrops == null) instance.recentDrops = new ArrayList<>();
        if (instance.theme == null) instance.theme = "SAKURA";
    }

    public static void save() {
        try {
            Files.writeString(path(), GSON.toJson(get()), StandardCharsets.UTF_8);
        } catch (IOException e) {
            PastelSky.LOG.warn("Could not save config", e);
        }
    }
}
