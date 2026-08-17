package com.BreadRes.DesertStorms.client.render;

import com.BreadRes.DesertStorms.logic.SandstormPhase;

public record StormRenderProfile(
        float height,
        int horizontalLayers,
        float visibilityRadius,
        float density,
        float opacity,
        float windSpeed,
        float particleScale
) {
    public static StormRenderProfile forPhase(SandstormPhase phase) {
        return switch (phase) {
            case PHASE_1 -> new StormRenderProfile(28f, 4, 52f, 0.54f, 0.30f, 0.030f, 0.75f);
            case PHASE_2 -> new StormRenderProfile(40f, 5, 40f, 0.66f, 0.38f, 0.042f, 0.90f);
            case PHASE_3 -> new StormRenderProfile(56f, 6, 28f, 0.80f, 0.48f, 0.058f, 1.05f);
            case PHASE_4 -> new StormRenderProfile(76f, 7, 18f, 0.95f, 0.60f, 0.078f, 1.25f);
            case PHASE_5 -> new StormRenderProfile(104f, 8, 10f, 1.15f, 0.74f, 0.105f, 1.50f);
        };
    }
}
