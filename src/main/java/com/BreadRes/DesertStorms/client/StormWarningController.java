package com.BreadRes.DesertStorms.client;

import com.BreadRes.DesertStorms.DesertStorms;
import com.BreadRes.DesertStorms.logic.SandstormManager;
import com.BreadRes.DesertStorms.logic.SandstormPhase;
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
public final class StormWarningController {

    private static int ticks;
    private static int totalTicks;
    private static float linger;
    private static SandstormPhase phase =
            SandstormPhase.PHASE_1;

    private StormWarningController() {
    }

    public static void trigger(
            SandstormPhase nextPhase,
            int duration
    ) {
        phase = nextPhase;
        totalTicks =
                Math.max(
                        1,
                        duration
                );
        ticks = totalTicks;
        linger = 0f;
    }

    public static float getStrength() {
        if (ticks > 0) {
            float progress =
                    1f
                            - ticks
                            / (float) totalTicks;

            return smoothstep(
                    progress
            );
        }

        return linger;
    }

    public static boolean isWarningVisible() {
        return getStrength() > 0.001f;
    }

    public static SandstormPhase getPhase() {
        return phase;
    }

    @SubscribeEvent
    public static void onClientTick(
            ClientTickEvent.Post event
    ) {
        if (SandstormManager.isActive()) {
            if (ticks > 0) {
                linger =
                        Math.max(
                                linger,
                                getStrength()
                        );

                ticks = 0;
            }

            linger *= 0.90f;

            if (linger < 0.001f) {
                linger = 0f;
            }

            return;
        }

        if (ticks > 0) {
            ticks--;
        } else {
            linger *= 0.90f;
        }
    }

    @SubscribeEvent
    public static void onLogout(
            ClientPlayerNetworkEvent.LoggingOut event
    ) {
        ticks = 0;
        totalTicks = 0;
        linger = 0f;
        phase = SandstormPhase.PHASE_1;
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
}
