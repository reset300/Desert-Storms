package com.BreadRes.DesertStorms.client;

import com.BreadRes.DesertStorms.DesertStorms;
import com.BreadRes.DesertStorms.logic.SandstormManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(
        modid = DesertStorms.MODID,
        value = Dist.CLIENT,
        bus = EventBusSubscriber.Bus.GAME
)
public final class StormEnvironmentalAudio {

    private static final Minecraft MC =
            Minecraft.getInstance();

    private static int impactTimer;

    private StormEnvironmentalAudio() {
    }

    public static void playGustWhistle(
            float strength
    ) {
        if (
                MC.level == null
                        || MC.player == null
                        || !ClientStormSettings
                        .get()
                        .stormSounds
        ) {
            return;
        }

        float exposure =
                StormExposureTracker.getExposure();

        if (exposure <= 0.08f) {
            return;
        }

        float volume =
                Math.min(
                        0.55f,
                        (
                                0.10f
                                        + strength * 0.32f
                        )
                                * exposure
                                * ClientStormSettings
                                .get()
                                .soundVolume
                );

        MC.getSoundManager()
                .play(
                        SimpleSoundInstance
                                .forLocalAmbience(
                                        SoundEvents.BREEZE_WHIRL,
                                        volume,
                                        0.78f
                                                + strength * 0.34f
                                )
                );
    }

    @SubscribeEvent
    public static void onClientTick(
            ClientTickEvent.Post event
    ) {
        if (
                MC.level == null
                        || MC.player == null
                        || !SandstormManager.isActive()
                        || !ClientStormSettings
                        .get()
                        .stormSounds
        ) {
            impactTimer = 0;
            return;
        }

        if (impactTimer > 0) {
            impactTimer--;
            return;
        }

        float exposure =
                StormExposureTracker.getExposure();

        if (
                exposure < 0.05f
                        || exposure > 0.78f
        ) {
            return;
        }

        float gust =
                StormAtmosphereController.getGust();

        int phase =
                SandstormManager
                        .getPhase()
                        .ordinal()
                        + 1;

        float chance =
                0.025f
                        + phase * 0.010f
                        + gust * 0.055f;

        if (
                MC.level.random.nextFloat()
                        > chance
        ) {
            return;
        }

        impactTimer =
                14
                        + MC.level.random.nextInt(
                        30
                );

        boolean glass =
                MC.level.random.nextFloat()
                        < 0.30f;

        float volume =
                (
                        0.08f
                                + gust * 0.14f
                )
                        * ClientStormSettings
                        .get()
                        .soundVolume;

        MC.getSoundManager()
                .play(
                        SimpleSoundInstance
                                .forLocalAmbience(
                                        glass
                                                ? SoundEvents.GLASS_HIT
                                                : SoundEvents.SAND_HIT,
                                        volume,
                                        glass
                                                ? 0.65f
                                                + MC.level.random.nextFloat()
                                                * 0.18f
                                                : 0.85f
                                                + MC.level.random.nextFloat()
                                                * 0.20f
                                )
                );
    }
}
