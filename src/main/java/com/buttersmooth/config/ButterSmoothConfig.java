package com.buttersmooth.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ButterSmoothConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("buttersmooth.json");

    public enum Preset {
        SUBTLE(28.0, 32.0, 0.25, true),
        BALANCED(19.0, 24.0, 0.45, true),
        CINEMATIC(11.0, 14.0, 0.65, true),
        LOW_FPS_BOOST(14.0, 18.0, 0.85, true);

        public final double mouseResponsiveness;
        public final double cameraPosResponsiveness;
        public final double lowFpsBoostStrength;
        public final boolean spikeDampening;

        Preset(double mouseResponsiveness, double cameraPosResponsiveness,
               double lowFpsBoostStrength, boolean spikeDampening) {
            this.mouseResponsiveness = mouseResponsiveness;
            this.cameraPosResponsiveness = cameraPosResponsiveness;
            this.lowFpsBoostStrength = lowFpsBoostStrength;
            this.spikeDampening = spikeDampening;
        }

        public Preset next() {
            Preset[] values = values();
            return values[(this.ordinal() + 1) % values.length];
        }
    }

    public boolean enabled = true;
    public Preset preset = Preset.BALANCED;
    public double mouseResponsiveness = Preset.BALANCED.mouseResponsiveness;
    public double cameraPosResponsiveness = Preset.BALANCED.cameraPosResponsiveness;
    public double lowFpsBoostStrength = Preset.BALANCED.lowFpsBoostStrength;
    public boolean adaptiveFlickProtection = true;
    public boolean spikeDampening = true;

    public void applyPreset(Preset newPreset) {
        this.preset = newPreset;
        this.mouseResponsiveness = newPreset.mouseResponsiveness;
        this.cameraPosResponsiveness = newPreset.cameraPosResponsiveness;
        this.lowFpsBoostStrength = newPreset.lowFpsBoostStrength;
        this.spikeDampening = newPreset.spikeDampening;
        save();
    }

    public static ButterSmoothConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                ButterSmoothConfig loaded = GSON.fromJson(json, ButterSmoothConfig.class);
                if (loaded != null) {
                    return loaded;
                }
            } catch (Exception ignored) {
            }
        }
        ButterSmoothConfig defaults = new ButterSmoothConfig();
        defaults.save();
        return defaults;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(this));
        } catch (IOException ignored) {
        }
    }
}
