package com.BreadRes.DesertStorms.client.render;

import com.BreadRes.DesertStorms.DesertStorms;
import com.BreadRes.DesertStorms.client.ClientStormSettings;
import com.BreadRes.DesertStorms.client.StormAtmosphereController;
import com.BreadRes.DesertStorms.client.StormExposureTracker;
import com.BreadRes.DesertStorms.client.StormVisualTransition;
import com.BreadRes.DesertStorms.logic.SandstormManager;
import com.BreadRes.DesertStorms.logic.SandstormUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(
        modid = DesertStorms.MODID,
        value = Dist.CLIENT,
        bus = EventBusSubscriber.Bus.GAME
)
public final class StormVolumeRenderer {

    private static final Minecraft MC = Minecraft.getInstance();

    private static final int SEGMENTS = 40;
    private static final int RINGS = 12;

    private StormVolumeRenderer() {
    }

    @SubscribeEvent
    public static void onRenderLevel(
            RenderLevelStageEvent event
    ) {
        if (
                event.getStage()
                        != RenderLevelStageEvent.Stage.AFTER_WEATHER
        ) {
            return;
        }

        if (
                !ClientStormSettings.get().stormClouds
                        || !StormVisualTransition.isVisible()
        ) {
            return;
        }

        ClientLevel level = MC.level;

        if (
                level == null
                        || MC.player == null
        ) {
            return;
        }

        ShaderInstance shader =
                StormShaderRegistry
                        .getStormDomeShader();

        if (shader == null) {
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
                StormVisualTransition.getStrength()
                        * StormExposureTracker.getExposure();

        Vec3 wind =
                SandstormManager
                        .getCurrentWindVec();

        float windX = 1f;
        float windZ = 0f;

        double windLength =
                Math.sqrt(
                        wind.x * wind.x
                                + wind.z * wind.z
                );

        if (windLength > 0.000001) {
            windX =
                    (float) (
                            wind.x / windLength
                    );

            windZ =
                    (float) (
                            wind.z / windLength
                    );
        }

        int phase =
                SandstormManager
                        .getPhase()
                        .ordinal()
                        + 1;

        float radius = getRadius();

        BufferBuilder builder =
                Tesselator
                        .getInstance()
                        .begin(
                                VertexFormat.Mode.QUADS,
                                DefaultVertexFormat.POSITION
                        );

        emitSphere(
                builder,
                radius
        );

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(
                () -> shader
        );

        float partial =
                event
                        .getPartialTick()
                        .getGameTimeDeltaPartialTick(
                                false
                        );

        float time =
                (
                        level.getGameTime()
                                + partial
                ) / 20f;

        Vec3 camera =
                event
                        .getCamera()
                        .getPosition();

        setUniform(
                shader,
                "Time",
                time
        );

        setUniform(
                shader,
                "Wind",
                windX,
                windZ
        );

        setUniform(
                shader,
                "Phase",
                (float) phase
        );

        setUniform(
                shader,
                "Proximity",
                proximity
        );

        setUniform(
                shader,
                "Gust",
                StormAtmosphereController
                        .getGust()
        );

        setUniform(
                shader,
                "CameraPos",
                (float) camera.x,
                (float) camera.y,
                (float) camera.z
        );

        BufferUploader.drawWithShader(
                builder.buildOrThrow()
        );

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static float getRadius() {
        int chunks =
                Math.max(
                        4,
                        MC.options
                                .renderDistance()
                                .get()
                );

        return Mth.clamp(
                chunks * 16f * 0.58f,
                48f,
                88f
        );
    }

    private static void emitSphere(
            BufferBuilder builder,
            float radius
    ) {
        for (
                int ring = 0;
                ring < RINGS;
                ring++
        ) {
            float v0 =
                    ring / (float) RINGS;

            float v1 =
                    (ring + 1)
                            / (float) RINGS;

            float latitude0 =
                    Mth.lerp(
                            v0,
                            -Mth.HALF_PI,
                            Mth.HALF_PI
                    );

            float latitude1 =
                    Mth.lerp(
                            v1,
                            -Mth.HALF_PI,
                            Mth.HALF_PI
                    );

            float cos0 =
                    Mth.cos(latitude0);

            float cos1 =
                    Mth.cos(latitude1);

            float y0 =
                    Mth.sin(latitude0)
                            * radius;

            float y1 =
                    Mth.sin(latitude1)
                            * radius;

            float ringRadius0 =
                    cos0 * radius;

            float ringRadius1 =
                    cos1 * radius;

            for (
                    int segment = 0;
                    segment < SEGMENTS;
                    segment++
            ) {
                float u0 =
                        segment
                                / (float) SEGMENTS;

                float u1 =
                        (segment + 1)
                                / (float) SEGMENTS;

                float azimuth0 =
                        u0 * Mth.TWO_PI;

                float azimuth1 =
                        u1 * Mth.TWO_PI;

                float x00 =
                        Mth.cos(azimuth0)
                                * ringRadius0;

                float z00 =
                        Mth.sin(azimuth0)
                                * ringRadius0;

                float x01 =
                        Mth.cos(azimuth1)
                                * ringRadius0;

                float z01 =
                        Mth.sin(azimuth1)
                                * ringRadius0;

                float x10 =
                        Mth.cos(azimuth0)
                                * ringRadius1;

                float z10 =
                        Mth.sin(azimuth0)
                                * ringRadius1;

                float x11 =
                        Mth.cos(azimuth1)
                                * ringRadius1;

                float z11 =
                        Mth.sin(azimuth1)
                                * ringRadius1;

                builder.addVertex(
                        x00,
                        y0,
                        z00
                );

                builder.addVertex(
                        x01,
                        y0,
                        z01
                );

                builder.addVertex(
                        x11,
                        y1,
                        z11
                );

                builder.addVertex(
                        x10,
                        y1,
                        z10
                );
            }
        }
    }

    private static void setUniform(
            ShaderInstance shader,
            String name,
            float value
    ) {
        var uniform =
                shader.getUniform(name);

        if (uniform != null) {
            uniform.set(value);
        }
    }

    private static void setUniform(
            ShaderInstance shader,
            String name,
            float x,
            float y
    ) {
        var uniform =
                shader.getUniform(name);

        if (uniform != null) {
            uniform.set(x, y);
        }
    }

    private static void setUniform(
            ShaderInstance shader,
            String name,
            float x,
            float y,
            float z
    ) {
        var uniform =
                shader.getUniform(name);

        if (uniform != null) {
            uniform.set(x, y, z);
        }
    }
}
