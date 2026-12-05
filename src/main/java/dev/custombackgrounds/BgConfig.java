package dev.custombackgrounds;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class BgConfig {
    public static class Module {
        public boolean enabled = false;
        public String image = "preset:kelp_underwater";   // "none", "preset:<name>" or "file:<filename>"
        public int dim = 25;                        // black overlay on top of the image, 0-100 %
        public String color = "000000";             // used when image = none (hex RRGGBB)
        public int colorOpacity = 60;               // 0-100 %
    }

    public Module menu = new Module();
    public Module inventory = new Module();

    public BgConfig() {
        inventory.image = "none";
        inventory.dim = 0;
        inventory.color = "101018";
        inventory.colorOpacity = 70;
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("custombackgrounds");
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("custombackgrounds.json");
    public static BgConfig INSTANCE = new BgConfig();

    public static void load() {
        try {
            Files.createDirectories(DIR);
            if (Files.exists(FILE)) {
                BgConfig c = GSON.fromJson(Files.readString(FILE), BgConfig.class);
                if (c != null) { if (c.menu == null) c.menu = new Module(); if (c.inventory == null) c.inventory = new Module(); INSTANCE = c; }
            } else save();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void save() {
        try { Files.writeString(FILE, GSON.toJson(INSTANCE)); } catch (Exception e) { e.printStackTrace(); }
    }
}
