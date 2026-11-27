package dev.example.heldglow.config;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;

public final class GlowConfig {
    public enum Scope { ITEMS("Held Items Only"), HAND("Hand Only"), BOTH("Held Items & Hand");
        public final String label; Scope(String l){label=l;} }
    public enum View { FIRST("First-Person Only"), THIRD("Third-Person Only"), BOTH("Both");
        public final String label; View(String l){label=l;} }

    public boolean enabled = true;
    public Scope scope = Scope.BOTH;
    public String color = "#FFFFFF";
    public boolean rainbow = false;
    public float rainbowSpeed = 0.25f;
    public float intensity = 1.0f;
    public float thickness = 6.0f;
    public View view = View.BOTH;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("heldglow.json");
    private static GlowConfig INSTANCE = new GlowConfig();

    public static GlowConfig get() { return INSTANCE; }

    public static void load() {
        try {
            if (Files.exists(PATH)) INSTANCE = GSON.fromJson(Files.readString(PATH), GlowConfig.class);
            if (INSTANCE == null) INSTANCE = new GlowConfig();
        } catch (Exception e) { INSTANCE = new GlowConfig(); }
        save();
    }
    public static void save() {
        try { INSTANCE.clamp(); Files.writeString(PATH, GSON.toJson(INSTANCE)); } catch (Exception ignored) {}
    }
    private void clamp() {
        intensity = Math.max(0f, Math.min(2f, intensity));
        thickness = Math.max(1f, Math.min(24f, thickness));
        rainbowSpeed = Math.max(0.01f, Math.min(3f, rainbowSpeed));
        if (scope == null) scope = Scope.BOTH;
        if (view == null) view = View.BOTH;
    }
    public int rgb() {
        try { return Integer.parseInt(color.replace("#", ""), 16) & 0xFFFFFF; } catch (Exception e) { return 0xFFFFFF; }
    }
}
