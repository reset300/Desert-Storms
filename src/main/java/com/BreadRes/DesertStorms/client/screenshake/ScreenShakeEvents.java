package com.BreadRes.DesertStorms.client.screenshake;

import com.BreadRes.DesertStorms.DesertStorms;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = DesertStorms.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class ScreenShakeEvents {
    private ScreenShakeEvents() {}

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        float intensity = ScreenShakeHandler.getIntensity(Minecraft.getInstance().gameRenderer.getMainCamera());
        if (intensity <= 0f) return;

        long t = System.nanoTime();
        double time = t / 1_000_000_000.0;

        float yaw = (float) ((Math.sin(time * 33.0) * 0.72 + Math.sin(time * 51.0) * 0.28) * intensity);
        float pitch = (float) ((Math.sin(time * 29.0) * 0.68 + Math.sin(time * 47.0) * 0.32) * intensity * 0.75);
        float roll = (float) ((Math.sin(time * 25.0) * 0.65 + Math.sin(time * 43.0) * 0.35) * intensity * 0.45);

        event.setYaw(event.getYaw() + yaw);
        event.setPitch(event.getPitch() + pitch);
        event.setRoll(event.getRoll() + roll);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (Minecraft.getInstance().level == null) {
            ScreenShakeHandler.clear();
            return;
        }
        ScreenShakeHandler.tick();
    }
}
