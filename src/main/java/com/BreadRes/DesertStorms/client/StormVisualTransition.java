package com.BreadRes.DesertStorms.client;

import com.BreadRes.DesertStorms.DesertStorms;
import com.BreadRes.DesertStorms.logic.SandstormManager;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(
        modid = DesertStorms.MODID,
        value = Dist.CLIENT,
        bus = EventBusSubscriber.Bus.GAME
)
public final class StormVisualTransition {

    private static final Minecraft MC =
            Minecraft.getInstance();

    private static float strength;

    private StormVisualTransition() {
    }

    public static float getStrength() {
        float activeStrength =
                smoothstep(
                        strength
                );

        float warningStrength =
                StormWarningController.getStrength()
                        * 0.32f;

        return Math.max(
                activeStrength,
                warningStrength
        );
    }

    public static float getFogStrength() {
        float activeStrength =
                (float) Math.sqrt(
                        smoothstep(
                                strength
                        )
                );

        float warningStrength =
                StormWarningController.getStrength()
                        * 0.12f;

        return Math.max(
                activeStrength,
                warningStrength
        );
    }

    public static boolean isVisible() {
        return strength > 0.001f
                || SandstormManager.isActive()
                || StormWarningController.isWarningVisible();
    }

    @SubscribeEvent
    public static void onClientTick(
            ClientTickEvent.Post event
    ) {
        if (
                MC.level == null
                        || MC.player == null
        ) {
            reset();
            return;
        }

        boolean active =
                SandstormManager.isActive();

        ClientStormSettings.Data settings =
                ClientStormSettings.get();

        int seconds =
                active
                        ? settings.fadeInSeconds
                        : settings.fadeOutSeconds;

        if (seconds <= 0) {
            strength =
                    active
                            ? 1f
                            : 0f;
            return;
        }

        float step =
                1f
                        / (
                        seconds * 20f
                );

        if (active) {
            strength =
                    Math.min(
                            1f,
                            strength + step
                    );
        } else {
            strength =
                    Math.max(
                            0f,
                            strength - step
                    );
        }
    }

    @SubscribeEvent
    public static void onLogout(
            ClientPlayerNetworkEvent.LoggingOut event
    ) {
        reset();
    }

    private static float smoothstep(
            float value
    ) {
        float t =
                Math.max(
                        0f,
                        Math.min(
                                1f,
                                value
                        )
                );

        return t * t
                * (
                3f - 2f * t
        );
    }

    private static void reset() {
        strength = 0f;
    }
}
