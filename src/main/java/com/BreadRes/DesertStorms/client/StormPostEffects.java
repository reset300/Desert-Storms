package com.BreadRes.DesertStorms.client;

import com.BreadRes.DesertStorms.DesertStorms;
import com.BreadRes.DesertStorms.client.render.StormShaderRegistry;
import com.BreadRes.DesertStorms.logic.SandstormManager;
import com.BreadRes.DesertStorms.logic.SandstormUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(
        modid = DesertStorms.MODID,
        value = Dist.CLIENT,
        bus = EventBusSubscriber.Bus.GAME
)
public final class StormPostEffects {

    private static final Minecraft MC =
            Minecraft.getInstance();

    private StormPostEffects() {
    }

    @SubscribeEvent
    public static void onRenderGui(
            RenderGuiEvent.Post event
    ) {
        if (
                !StormVisualTransition.isVisible()
                        || MC.player == null
                        || MC.level == null
        ) {
            return;
        }

        ClientStormSettings.Data settings =
                ClientStormSettings.get();

        float visualExposure =
                StormExposureTracker.getExposure();

        float flash =
                settings.lightningFlash
                        ? SandstormClientEffects
                        .getLightningFlashStrength()
                        * visualExposure
                        : 0f;

        if (
                !settings.vignette
                        && flash <= 0.001f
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
                StormVisualTransition.getStrength()
                        * visualExposure;

        int w =
                MC.getWindow()
                        .getGuiScaledWidth();

        int h =
                MC.getWindow()
                        .getGuiScaledHeight();

        if (settings.vignette) {
            renderVignette(
                    event,
                    proximity,
                    w,
                    h
            );
        }

        if (flash > 0.001f) {
            renderFlash(
                    flash,
                    w,
                    h
            );
        }

        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private static void renderVignette(
            RenderGuiEvent.Post event,
            float proximity,
            int w,
            int h
    ) {
        ShaderInstance shader =
                StormShaderRegistry
                        .getStormVignetteShader();

        if (shader == null) {
            return;
        }

        int phase =
                SandstormManager
                        .getPhase()
                        .ordinal()
                        + 1;

        float phaseT =
                (phase - 1f) / 4f;

        float gust =
                StormAtmosphereController.getGust();

        float strength =
                Math.min(
                        1f,
                        proximity
                                * (
                                0.55f
                                        + phaseT * 0.45f
                        )
                );

        Vec3 wind =
                SandstormManager
                        .getCurrentWindVec();

        double windLength =
                Math.sqrt(
                        wind.x * wind.x
                                + wind.z * wind.z
                );

        float windX = 1f;
        float windZ = 0f;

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

        BufferBuilder builder =
                fullscreenQuad(
                        w,
                        h
                );

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(
                () -> shader
        );

        setUniform(
                shader,
                "ScreenSize",
                w,
                h
        );

        setUniform(
                shader,
                "Phase",
                (float) phase
        );

        setUniform(
                shader,
                "Proximity",
                strength
        );

        setUniform(
                shader,
                "Gust",
                gust
        );

        setUniform(
                shader,
                "Wind",
                windX,
                windZ
        );

        float partial =
                event
                        .getPartialTick()
                        .getGameTimeDeltaPartialTick(
                                false
                        );

        setUniform(
                shader,
                "Time",
                (
                        MC.level.getGameTime()
                                + partial
                ) / 20f
        );

        BufferUploader.drawWithShader(
                builder.buildOrThrow()
        );
    }

    private static void renderFlash(
            float flash,
            int w,
            int h
    ) {
        ShaderInstance shader =
                StormShaderRegistry
                        .getStormFlashShader();

        if (shader == null) {
            return;
        }

        BufferBuilder builder =
                fullscreenQuad(
                        w,
                        h
                );

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(
                () -> shader
        );

        setUniform(
                shader,
                "ScreenSize",
                w,
                h
        );

        setUniform(
                shader,
                "Flash",
                flash
        );

        BufferUploader.drawWithShader(
                builder.buildOrThrow()
        );
    }

    private static BufferBuilder fullscreenQuad(
            int w,
            int h
    ) {
        BufferBuilder builder =
                Tesselator
                        .getInstance()
                        .begin(
                                VertexFormat.Mode.QUADS,
                                DefaultVertexFormat.POSITION
                        );

        builder.addVertex(
                0f,
                0f,
                0f
        );

        builder.addVertex(
                0f,
                h,
                0f
        );

        builder.addVertex(
                w,
                h,
                0f
        );

        builder.addVertex(
                w,
                0f,
                0f
        );

        return builder;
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
            uniform.set(
                    x,
                    y
            );
        }
    }
}
