package com.BreadRes.DesertStorms.client;

import com.BreadRes.DesertStorms.DesertStorms;
import com.BreadRes.DesertStorms.client.screenshake.Easing;
import com.BreadRes.DesertStorms.client.screenshake.ScreenShakeHandler;
import com.BreadRes.DesertStorms.client.screenshake.ScreenshakeBuilder;
import com.BreadRes.DesertStorms.config.StormConfig;
import com.BreadRes.DesertStorms.logic.SandstormManager;
import com.BreadRes.DesertStorms.logic.SandstormUtils;
import com.BreadRes.DesertStorms.registry.ModParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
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
public final class StormAtmosphereController {

    private static final Minecraft MC = Minecraft.getInstance();

    private static float gust;
    private static float gustTarget;
    private static int gustHoldTicks;
    private static long gustSeed;

    private StormAtmosphereController() {
    }

    public static float getGust() {
        return gust;
    }

    public static long getGustSeed() {
        return gustSeed;
    }

    public static void triggerNetworkGust(
            float strength,
            int duration,
            long seed
    ) {
        gustTarget =
                Math.max(
                        gustTarget,
                        Math.max(
                                0f,
                                Math.min(
                                        1f,
                                        strength
                                )
                        )
                );

        gustHoldTicks =
                Math.max(
                        gustHoldTicks,
                        Math.max(
                                1,
                                duration
                        )
                );

        gustSeed = seed;

        StormEnvironmentalAudio.playGustWhistle(
                strength
        );

        float phaseT =
                (
                        SandstormManager
                                .getPhase()
                                .ordinal()
                                + 1
                                - 1f
                ) / 4f;

        ClientStormSettings.Data settings =
                ClientStormSettings.get();

        float visualExposure =
                StormExposureTracker.getExposure();

        if (
                settings.lightningShake
                        && settings.shakeIntensity > 0.001f
                        && gustTarget > 0.45f
                        && phaseT >= 0.25f
                        && visualExposure > 0.08f
        ) {
            ScreenShakeHandler.add(
                    ScreenshakeBuilder.create()
                            .duration(
                                    8
                                            + Math.round(
                                            phaseT * 12f
                                    )
                            )
                            .strength(
                                    (
                                            0.06f
                                                    + phaseT
                                                    * 0.13f
                                                    * gustTarget
                                    ) * settings.shakeIntensity
                                            * visualExposure,
                                    (
                                            0.04f
                                                    + phaseT
                                                    * 0.08f
                                                    * gustTarget
                                    ) * settings.shakeIntensity
                                            * visualExposure,
                                    (
                                            0.018f
                                                    + phaseT
                                                    * 0.045f
                                                    * gustTarget
                                    ) * settings.shakeIntensity
                                            * visualExposure
                            )
                            .easing(
                                    Easing.SINE_OUT,
                                    Easing.QUAD_OUT
                            )
                            .build()
            );
        }
    }

    @SubscribeEvent
    public static void onClientTick(
            ClientTickEvent.Post event
    ) {
        LocalPlayer player = MC.player;
        ClientLevel level = MC.level;

        if (
                player == null
                        || level == null
                        || !StormVisualTransition.isVisible()
        ) {
            reset();
            return;
        }

        float proximity =
                SandstormUtils.getDesertProximity(
                        player
                );

        if (proximity <= 0.05f) {
            gust *= 0.84f;
            return;
        }

        float exposure =
                StormExposureTracker.getExposure();

        float visualStrength =
                StormVisualTransition.getStrength();

        int phase =
                SandstormManager
                        .getPhase()
                        .ordinal()
                        + 1;

        float phaseT =
                (phase - 1f) / 4f;

        updateGust(
                proximity,
                exposure
        );

        if (!MC.isPaused()) {
            spawnDust(
                    level,
                    player,
                    phase,
                    phaseT,
                    proximity,
                    exposure,
                    visualStrength
            );


        }
    }

    private static void updateGust(
            float proximity,
            float exposure
    ) {
        if (gustHoldTicks > 0) {
            gustHoldTicks--;
        } else {
            gustTarget *= 0.88f;
        }

        float effectiveTarget =
                gustTarget
                        * proximity
                        * exposure;

        float response =
                effectiveTarget > gust
                        ? 0.22f
                        : 0.085f;

        gust +=
                (
                        effectiveTarget
                                - gust
                ) * response;

        if (gust < 0.001f) {
            gust = 0f;
        }
    }

    private static void spawnDust(
            ClientLevel level,
            LocalPlayer player,
            int phase,
            float phaseT,
            float proximity,
            float exposure,
            float visualStrength
    ) {
        if (exposure <= 0.03f) {
            return;
        }

        float particleDensity =
                ClientStormSettings.get().particleDensity;

        if (particleDensity <= 0.001f) {
            return;
        }

        Vec3 wind =
                SandstormManager
                        .getCurrentWindVec();

        if (wind.lengthSqr() < 0.000001) {
            wind =
                    new Vec3(
                            1,
                            0,
                            0
                    );
        } else {
            wind = wind.normalize();
        }

        Vec3 tangent =
                new Vec3(
                        -wind.z,
                        0,
                        wind.x
                );

        float intensity =
                proximity
                        * exposure
                        * visualStrength
                        * (
                        0.55f
                                + phaseT * 1.15f
                                + gust * 1.55f
                );

        int count =
                Math.min(
                        18,
                        Math.max(
                                1,
                                Math.round(
                                        1.5f
                                                + intensity
                                                * (
                                                2.6f
                                                        + phase * 1.2f
                                        )
                                                * particleDensity
                                )
                        )
                );

        double px = player.getX();
        double py = player.getEyeY();
        double pz = player.getZ();

        for (int i = 0; i < count; i++) {
            double side =
                    (
                            level.random.nextDouble()
                                    - 0.5
                    )
                            * (
                            10.0
                                    + phase * 1.6
                    );

            double vertical =
                    -1.45
                            + level.random.nextDouble()
                            * (
                            3.3
                                    + phase * 0.42
                    );

            double forward =
                    -1.5
                            + level.random.nextDouble()
                            * (
                            6.0
                                    + phase * 1.25
                    );

            double x =
                    px
                            - wind.x * forward
                            + tangent.x * side;

            double y =
                    py + vertical;

            double z =
                    pz
                            - wind.z * forward
                            + tangent.z * side;

            double speed =
                    0.12
                            + phaseT * 0.22
                            + gust * 0.34
                            + level.random.nextDouble()
                            * 0.10;

            double cross =
                    (
                            level.random.nextDouble()
                                    - 0.5
                    )
                            * 0.045;

            double vx =
                    wind.x * speed
                            + tangent.x * cross;

            double vy =
                    (
                            level.random.nextDouble()
                                    - 0.44
                    )
                            * (
                            0.018
                                    + phaseT * 0.012
                    );

            double vz =
                    wind.z * speed
                            + tangent.z * cross;

            float pick =
                    level.random.nextFloat();

            if (pick < 0.56f) {
                level.addParticle(
                        ModParticles
                                .STORM_GRAIN
                                .get(),
                        x,
                        y,
                        z,
                        vx,
                        vy,
                        vz
                );
            } else if (pick < 0.86f) {
                level.addParticle(
                        ModParticles
                                .STORM_STREAK
                                .get(),
                        x,
                        y,
                        z,
                        vx * 1.35,
                        vy * 0.55,
                        vz * 1.35
                );
            } else {
                level.addParticle(
                        ModParticles
                                .STORM_CLUMP
                                .get(),
                        x,
                        y,
                        z,
                        vx * 0.62,
                        vy,
                        vz * 0.62
                );
            }
        }

        if (
                gust > 0.50f
                        && level.random.nextFloat()
                        < (
                        0.24f
                                + gust * 0.32f
                ) * Math.min(
                        1.5f,
                        particleDensity
                )
        ) {
            int burst =
                    Math.max(
                            1,
                            Math.round(
                                    (
                                            2
                                                    + level.random.nextInt(
                                                    3 + phase
                                            )
                                    ) * particleDensity
                            )
                    );

            for (int i = 0; i < burst; i++) {
                double side =
                        (
                                level.random.nextDouble()
                                        - 0.5
                        ) * 8.0;

                double x =
                        px
                                - wind.x * 2.5
                                + tangent.x * side;

                double y =
                        player.getY()
                                + 0.25
                                + level.random.nextDouble()
                                * 1.8;

                double z =
                        pz
                                - wind.z * 2.5
                                + tangent.z * side;

                double speed =
                        0.23
                                + gust * 0.30
                                + level.random.nextDouble()
                                * 0.12;

                level.addParticle(
                        ModParticles
                                .STORM_CLUMP
                                .get(),
                        x,
                        y,
                        z,
                        wind.x * speed,
                        0.006
                                + level.random.nextDouble()
                                * 0.020,
                        wind.z * speed
                );
            }
        }
    }

    @SubscribeEvent
    public static void onLogout(
            ClientPlayerNetworkEvent.LoggingOut event
    ) {
        reset();
    }

    private static void reset() {
        gust = 0f;
        gustTarget = 0f;
        gustHoldTicks = 0;
        gustSeed = 0L;
    }
}
