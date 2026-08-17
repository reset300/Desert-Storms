package com.BreadRes.DesertStorms.mixin.client;

import com.BreadRes.DesertStorms.client.ClientStormSettings;
import com.BreadRes.DesertStorms.client.StormVisualTransition;
import com.BreadRes.DesertStorms.client.StormExposureTracker;
import com.BreadRes.DesertStorms.logic.SandstormManager;
import com.BreadRes.DesertStorms.logic.SandstormUtils;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.FastColor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightTexture.class)
public abstract class StormLightTextureMixin {

    @Shadow
    @Final
    private NativeImage lightPixels;

    @Shadow
    @Final
    private DynamicTexture lightTexture;

    @Inject(
            method = "updateLightTexture",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/texture/DynamicTexture;upload()V"
            )
    )
    private void desertstorms$darkenWorld(
            float partialTick,
            CallbackInfo ci
    ) {
        Minecraft mc =
                Minecraft.getInstance();

        ClientStormSettings.Data settings =
                ClientStormSettings.get();

        if (
                !settings.worldDarkness
                        || mc.level == null
                        || mc.player == null
                        || !StormVisualTransition.isVisible()
        ) {
            return;
        }

        float proximity =
                SandstormUtils.getDesertProximity(
                        mc.player
                );

        float transition =
                StormVisualTransition.getStrength();

        float strength =
                proximity
                        * transition
                        * StormExposureTracker.getExposure();

        if (strength <= 0.01f) {
            return;
        }

        int phase =
                SandstormManager
                        .getPhase()
                        .ordinal()
                        + 1;

        float phaseT =
                (phase - 1f) / 4f;

        float darkness =
                strength
                        * settings.darknessIntensity
                        * (
                        0.08f
                                + phaseT * 0.30f
                );

        for (
                int sky = 0;
                sky < 16;
                sky++
        ) {
            float skyT =
                    sky / 15f;

            for (
                    int block = 0;
                    block < 16;
                    block++
            ) {
                int color =
                        lightPixels.getPixelRGBA(
                                block,
                                sky
                        );

                int alpha =
                        FastColor.ABGR32.alpha(
                                color
                        );

                int red =
                        FastColor.ABGR32.red(
                                color
                        );

                int green =
                        FastColor.ABGR32.green(
                                color
                        );

                int blue =
                        FastColor.ABGR32.blue(
                                color
                        );

                float blockT =
                        block / 15f;

                float factor =
                        1f
                                - darkness
                                * (
                                0.38f
                                        + skyT * 0.62f
                                );

                factor +=
                        darkness
                                * blockT
                                * 0.52f;

                factor =
                        Math.max(
                                0.58f,
                                Math.min(
                                        1f,
                                        factor
                                )
                        );

                red =
                        clamp(
                                Math.round(
                                        red * factor
                                )
                        );

                green =
                        clamp(
                                Math.round(
                                        green * factor
                                )
                        );

                blue =
                        clamp(
                                Math.round(
                                        blue * factor
                                )
                        );

                int packed =
                        (alpha << 24)
                                | (blue << 16)
                                | (green << 8)
                                | red;

                lightPixels.setPixelRGBA(
                        block,
                        sky,
                        packed
                );
            }
        }

    }

    private static int clamp(
            int value
    ) {
        return Math.max(
                0,
                Math.min(
                        255,
                        value
                )
        );
    }
}
