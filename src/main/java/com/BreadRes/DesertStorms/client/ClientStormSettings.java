package com.BreadRes.DesertStorms.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ClientStormSettings {

    private static final Gson GSON =
            new GsonBuilder()
                    .setPrettyPrinting()
                    .create();

    private static final Path FILE =
            Minecraft.getInstance()
                    .gameDirectory
                    .toPath()
                    .resolve("config")
                    .resolve("desertstorms-client.json");

    private static Data data = load();

    private ClientStormSettings() {
    }

    public static Data get() {
        return data;
    }

    public static void save() {
        sanitize(data);

        try {
            Files.createDirectories(
                    FILE.getParent()
            );

            try (
                    Writer writer =
                            Files.newBufferedWriter(
                                    FILE
                            )
            ) {
                GSON.toJson(
                        data,
                        writer
                );
            }
        } catch (IOException ignored) {
        }
    }

    public static void applyPreset(
            Preset preset
    ) {
        Data d = data;
        d.preset = preset;

        switch (preset) {
            case LOW -> {
                d.stormClouds = true;
                d.renderDistanceChunks = 7;
                d.cloudDensity = 0.34f;
                d.particleDensity = 0.45f;
                d.debris = true;
                d.debrisDensity = 0.30f;
                d.cinematicCloudShader = false;
                d.worldDarkness = true;
                d.darknessIntensity = 0.68f;
                d.vignette = true;
                d.fog = true;
                d.lightningFlash = true;
                d.lightningShake = true;
                d.shakeIntensity = 0.62f;
                d.stormSounds = true;
                d.soundVolume = 0.85f;
                d.fadeInSeconds = 8;
                d.fadeOutSeconds = 7;
            }
            case MEDIUM -> {
                d.stormClouds = true;
                d.renderDistanceChunks = 10;
                d.cloudDensity = 0.62f;
                d.particleDensity = 0.75f;
                d.debris = true;
                d.debrisDensity = 0.62f;
                d.cinematicCloudShader = false;
                d.worldDarkness = true;
                d.darknessIntensity = 0.82f;
                d.vignette = true;
                d.fog = true;
                d.lightningFlash = true;
                d.lightningShake = true;
                d.shakeIntensity = 0.82f;
                d.stormSounds = true;
                d.soundVolume = 0.95f;
                d.fadeInSeconds = 10;
                d.fadeOutSeconds = 8;
            }
            case HIGH -> {
                d.stormClouds = true;
                d.renderDistanceChunks = 18;
                d.cloudDensity = 1.00f;
                d.particleDensity = 1.00f;
                d.debris = true;
                d.debrisDensity = 1.00f;
                d.cinematicCloudShader = true;
                d.worldDarkness = true;
                d.darknessIntensity = 1.00f;
                d.vignette = true;
                d.fog = true;
                d.lightningFlash = true;
                d.lightningShake = true;
                d.shakeIntensity = 1.00f;
                d.stormSounds = true;
                d.soundVolume = 1.00f;
                d.fadeInSeconds = 12;
                d.fadeOutSeconds = 10;
            }
            case ULTRA -> {
                d.stormClouds = true;
                d.renderDistanceChunks = 18;
                d.cloudDensity = 1.20f;
                d.particleDensity = 1.35f;
                d.debris = true;
                d.debrisDensity = 1.30f;
                d.cinematicCloudShader = true;
                d.worldDarkness = true;
                d.darknessIntensity = 1.08f;
                d.vignette = true;
                d.fog = true;
                d.lightningFlash = true;
                d.lightningShake = true;
                d.shakeIntensity = 1.12f;
                d.stormSounds = true;
                d.soundVolume = 1.00f;
                d.fadeInSeconds = 12;
                d.fadeOutSeconds = 10;
            }
            case CUSTOM -> {
            }
        }

        sanitize(d);
        save();
    }

    public static void markCustom() {
        data.preset = Preset.CUSTOM;
    }

    public static int getCloudMaxClumps(
            int phase
    ) {
        Data d = data;

        return switch (d.preset) {
            case LOW -> 150 + phase * 25;
            case MEDIUM -> 320 + phase * 60;
            case HIGH -> 900 + phase * 180;
            case ULTRA -> 1120 + phase * 220;
            case CUSTOM ->
                    Math.max(
                            120,
                            Math.round(
                                    (
                                            360f
                                                    + phase * 72f
                                    ) * d.cloudDensity
                            )
                    );
        };
    }

    public static float getCloudKeepChance() {
        Data d = data;

        return switch (d.preset) {
            case LOW -> 0.34f;
            case MEDIUM -> 0.62f;
            case HIGH, ULTRA -> 1.0f;
            case CUSTOM ->
                    clamp(
                            d.cloudDensity,
                            0.18f,
                            1.0f
                    );
        };
    }

    public static float getSecondClumpChance() {
        Data d = data;

        return switch (d.preset) {
            case LOW -> 0.08f;
            case MEDIUM -> 0.24f;
            case HIGH -> 0.56f;
            case ULTRA -> 0.68f;
            case CUSTOM ->
                    clamp(
                            0.10f
                                    + (
                                    d.cloudDensity - 0.25f
                            ) * 0.46f,
                            0.04f,
                            0.68f
                    );
        };
    }

    public static int getRenderDistanceChunks() {
        return Math.max(
                4,
                Math.min(
                        18,
                        data.renderDistanceChunks
                )
        );
    }

    public static int getDebrisMaxObjects() {
        Data d = data;

        if (!d.debris) {
            return 0;
        }

        return switch (d.preset) {
            case LOW -> 14;
            case MEDIUM -> 30;
            case HIGH -> 58;
            case ULTRA -> 88;
            case CUSTOM ->
                    Math.max(
                            0,
                            Math.min(
                                    96,
                                    Math.round(
                                            58f
                                                    * d.debrisDensity
                                    )
                            )
                    );
        };
    }

    private static Data load() {
        if (!Files.exists(FILE)) {
            Data d = new Data();
            data = d;
            applyPresetTo(
                    d,
                    Preset.MEDIUM
            );
            return d;
        }

        try (
                Reader reader =
                        Files.newBufferedReader(
                                FILE
                        )
        ) {
            Data loaded =
                    GSON.fromJson(
                            reader,
                            Data.class
                    );

            if (loaded == null) {
                loaded = new Data();
                applyPresetTo(
                        loaded,
                        Preset.MEDIUM
                );
            }

            sanitize(loaded);
            return loaded;
        } catch (Exception ignored) {
            Data d = new Data();
            applyPresetTo(
                    d,
                    Preset.MEDIUM
            );
            return d;
        }
    }

    private static void applyPresetTo(
            Data d,
            Preset preset
    ) {
        data = d;
        applyPreset(preset);
        data = d;
    }

    private static void sanitize(
            Data d
    ) {
        if (d.preset == null) {
            d.preset = Preset.MEDIUM;
        }

        d.renderDistanceChunks =
                Math.max(
                        4,
                        Math.min(
                                18,
                                d.renderDistanceChunks
                        )
                );

        d.cloudDensity =
                clamp(
                        d.cloudDensity,
                        0.15f,
                        1.20f
                );

        d.particleDensity =
                clamp(
                        d.particleDensity,
                        0f,
                        1.50f
                );

        d.debrisDensity =
                clamp(
                        d.debrisDensity,
                        0f,
                        1.50f
                );

        d.darknessIntensity =
                clamp(
                        d.darknessIntensity,
                        0f,
                        1.25f
                );

        d.shakeIntensity =
                clamp(
                        d.shakeIntensity,
                        0f,
                        1.50f
                );

        d.soundVolume =
                clamp(
                        d.soundVolume,
                        0f,
                        1f
                );

        d.fadeInSeconds =
                Math.max(
                        0,
                        Math.min(
                                60,
                                d.fadeInSeconds
                        )
                );

        d.fadeOutSeconds =
                Math.max(
                        0,
                        Math.min(
                                60,
                                d.fadeOutSeconds
                        )
                );
    }

    private static float clamp(
            float value,
            float min,
            float max
    ) {
        return Math.max(
                min,
                Math.min(
                        max,
                        value
                )
        );
    }

    public enum Preset {
        LOW,
        MEDIUM,
        HIGH,
        ULTRA,
        CUSTOM
    }

    public static final class Data {
        public Preset preset = Preset.MEDIUM;
        public boolean stormClouds = true;
        public boolean fog = true;
        public boolean vignette = true;
        public boolean worldDarkness = true;
        public float darknessIntensity = 0.82f;
        public boolean cinematicCloudShader = false;
        public int renderDistanceChunks = 10;
        public float cloudDensity = 0.62f;
        public float particleDensity = 0.75f;
        public boolean debris = true;
        public float debrisDensity = 0.62f;
        public boolean lightningFlash = true;
        public boolean lightningShake = true;
        public float shakeIntensity = 0.82f;
        public boolean stormSounds = true;
        public float soundVolume = 0.95f;
        public int fadeInSeconds = 10;
        public int fadeOutSeconds = 8;
        public boolean coordinateInterference = true;
    }
}
