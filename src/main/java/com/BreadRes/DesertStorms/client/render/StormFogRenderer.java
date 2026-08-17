package com.BreadRes.DesertStorms.client.render;

import com.BreadRes.DesertStorms.DesertStorms;
import com.BreadRes.DesertStorms.client.ClientStormSettings;
import com.BreadRes.DesertStorms.client.StormAtmosphereController;
import com.BreadRes.DesertStorms.client.StormExposureTracker;
import com.BreadRes.DesertStorms.client.StormVisualTransition;
import com.BreadRes.DesertStorms.logic.SandstormManager;
import com.BreadRes.DesertStorms.logic.SandstormUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(
        modid = DesertStorms.MODID,
        value = Dist.CLIENT,
        bus = EventBusSubscriber.Bus.GAME
)
public final class StormFogRenderer {

    private static final Minecraft MC = Minecraft.getInstance();

    private StormFogRenderer() {
    }

    @SubscribeEvent
    public static void onRenderFog(
            ViewportEvent.RenderFog event
    ) {
        if (
                !ClientStormSettings.get().fog
                        || !StormVisualTransition.isVisible()
                        || MC.player == null
                        || event.getType() != FogType.NONE
        ) {
            return;
        }

        float proximity =
                SandstormUtils.getDesertProximity(
                        MC.player
                );

        if (proximity <= 0.01f) {
            return;
        }

        proximity *=
                StormVisualTransition.getFogStrength()
                        * StormExposureTracker.getExposure();

        int phase =
                SandstormManager
                        .getPhase()
                        .ordinal()
                        + 1;

        float gust =
                StormAtmosphereController.getGust();

        float targetNear =
                switch (phase) {
                    case 1 -> 8.0f;
                    case 2 -> 5.0f;
                    case 3 -> 2.5f;
                    case 4 -> 0.8f;
                    default -> 0.0f;
                };

        float targetFar =
                switch (phase) {
                    case 1 -> 30.0f;
                    case 2 -> 20.0f;
                    case 3 -> 12.0f;
                    case 4 -> 6.5f;
                    default -> 3.4f;
                };

        targetNear *=
                1f
                        - gust * 0.32f;

        targetFar *=
                1f
                        - gust * 0.42f;

        targetFar =
                Math.max(
                        targetNear + 2.5f,
                        targetFar
                );

        float near =
                lerp(
                        event.getNearPlaneDistance(),
                        targetNear,
                        proximity
                );

        float far =
                lerp(
                        event.getFarPlaneDistance(),
                        targetFar,
                        proximity
                );

        event.setNearPlaneDistance(near);
        event.setFarPlaneDistance(far);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onFogColor(
            ViewportEvent.ComputeFogColor event
    ) {
        if (
                !ClientStormSettings.get().fog
                        || !StormVisualTransition.isVisible()
                        || MC.player == null
        ) {
            return;
        }

        float proximity =
                SandstormUtils.getDesertProximity(
                        MC.player
                );

        if (proximity <= 0.01f) {
            return;
        }

        proximity *=
                StormVisualTransition.getFogStrength()
                        * StormExposureTracker.getExposure();

        int phase =
                SandstormManager
                        .getPhase()
                        .ordinal()
                        + 1;

        float phaseT =
                (phase - 1f) / 4f;

        float gust =
                StormAtmosphereController.getGust();

        float r =
                lerp(
                        0.60f,
                        0.27f,
                        phaseT
                );

        float g =
                lerp(
                        0.45f,
                        0.17f,
                        phaseT
                );

        float b =
                lerp(
                        0.27f,
                        0.075f,
                        phaseT
                );

        r *= 1f - gust * 0.08f;
        g *= 1f - gust * 0.12f;
        b *= 1f - gust * 0.16f;

        float mix =
                Math.min(
                        1f,
                        proximity
                                * (
                                0.80f
                                        + phaseT * 0.20f
                        )
                );

        event.setRed(
                lerp(
                        event.getRed(),
                        r,
                        mix
                )
        );

        event.setGreen(
                lerp(
                        event.getGreen(),
                        g,
                        mix
                )
        );

        event.setBlue(
                lerp(
                        event.getBlue(),
                        b,
                        mix
                )
        );
    }

    private static float lerp(
            float a,
            float b,
            float t
    ) {
        return a + (b - a) * t;
    }
}
