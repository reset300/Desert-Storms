package com.BreadRes.DesertStorms.client;

import com.BreadRes.DesertStorms.DesertStorms;
import com.BreadRes.DesertStorms.logic.ShelterDetector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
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
public final class StormExposureTracker {

    private static final Minecraft MC =
            Minecraft.getInstance();

    private static float exposure = 1f;

    private StormExposureTracker() {
    }

    public static float getExposure() {
        return exposure;
    }

    public static boolean isExposed() {
        return exposure > 0.02f;
    }

    @SubscribeEvent
    public static void onClientTick(
            ClientTickEvent.Post event
    ) {
        LocalPlayer player =
                MC.player;

        if (
                player == null
                        || MC.level == null
        ) {
            exposure = 1f;
            return;
        }

        float target =
                ShelterDetector.getVisualExposure(
                        player
                );

        float response =
                target < exposure
                        ? 0.42f
                        : 0.16f;

        exposure +=
                (
                        target - exposure
                ) * response;

        if (
                Math.abs(
                        target - exposure
                ) < 0.002f
        ) {
            exposure = target;
        }
    }

    @SubscribeEvent
    public static void onLogout(
            ClientPlayerNetworkEvent.LoggingOut event
    ) {
        exposure = 1f;
    }
}
