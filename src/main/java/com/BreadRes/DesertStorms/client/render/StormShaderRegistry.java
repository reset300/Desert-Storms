package com.BreadRes.DesertStorms.client.render;

import com.BreadRes.DesertStorms.DesertStorms;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.logging.LogUtils;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.slf4j.Logger;

import java.io.IOException;

@EventBusSubscriber(
        modid = DesertStorms.MODID,
        value = Dist.CLIENT,
        bus = EventBusSubscriber.Bus.MOD
)
public final class StormShaderRegistry {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static ShaderInstance stormVolumeShader;
    private static ShaderInstance stormDomeShader;
    private static ShaderInstance stormVignetteShader;
    private static ShaderInstance stormFlashShader;
    private static ShaderInstance stormFrontShader;
    private static ShaderInstance stormFrontHighShader;
    private static ShaderInstance stormDebrisShader;

    private StormShaderRegistry() {
    }

    @SubscribeEvent
    public static void registerShaders(
            RegisterShadersEvent event
    ) throws IOException {
        ShaderInstance volumeShader =
                new ShaderInstance(
                        event.getResourceProvider(),
                        ResourceLocation.fromNamespaceAndPath(
                                DesertStorms.MODID,
                                "storm_volume"
                        ),
                        DefaultVertexFormat.POSITION
                );

        event.registerShader(
                volumeShader,
                loaded -> {
                    stormVolumeShader = loaded;
                    LOGGER.info("Desert Storms: storm_volume shader loaded");
                }
        );

        ShaderInstance domeShader =
                new ShaderInstance(
                        event.getResourceProvider(),
                        ResourceLocation.fromNamespaceAndPath(
                                DesertStorms.MODID,
                                "storm_dome"
                        ),
                        DefaultVertexFormat.POSITION
                );

        event.registerShader(
                domeShader,
                loaded -> {
                    stormDomeShader = loaded;
                    LOGGER.info("Desert Storms: storm_dome shader loaded");
                }
        );

        ShaderInstance vignetteShader =
                new ShaderInstance(
                        event.getResourceProvider(),
                        ResourceLocation.fromNamespaceAndPath(
                                DesertStorms.MODID,
                                "storm_vignette"
                        ),
                        DefaultVertexFormat.POSITION
                );

        event.registerShader(
                vignetteShader,
                loaded -> {
                    stormVignetteShader = loaded;
                    LOGGER.info("Desert Storms: storm_vignette shader loaded");
                }
        );


        ShaderInstance flashShader =
                new ShaderInstance(
                        event.getResourceProvider(),
                        ResourceLocation.fromNamespaceAndPath(
                                DesertStorms.MODID,
                                "storm_flash"
                        ),
                        DefaultVertexFormat.POSITION
                );

        event.registerShader(
                flashShader,
                loaded -> {
                    stormFlashShader = loaded;
                    LOGGER.info("Desert Storms: storm_flash shader loaded");
                }
        );


        ShaderInstance frontShader =
                new ShaderInstance(
                        event.getResourceProvider(),
                        ResourceLocation.fromNamespaceAndPath(
                                DesertStorms.MODID,
                                "storm_front"
                        ),
                        DefaultVertexFormat.POSITION_TEX
                );

        event.registerShader(
                frontShader,
                loaded -> {
                    stormFrontShader = loaded;
                    LOGGER.info("Desert Storms: storm_front shader loaded");
                }
        );

        ShaderInstance frontHighShader =
                new ShaderInstance(
                        event.getResourceProvider(),
                        ResourceLocation.fromNamespaceAndPath(
                                DesertStorms.MODID,
                                "storm_front_high"
                        ),
                        DefaultVertexFormat.POSITION_TEX
                );

        event.registerShader(
                frontHighShader,
                loaded -> {
                    stormFrontHighShader = loaded;
                    LOGGER.info("Desert Storms: storm_front_high shader loaded");
                }
        );

        ShaderInstance debrisShader =
                new ShaderInstance(
                        event.getResourceProvider(),
                        ResourceLocation.fromNamespaceAndPath(
                                DesertStorms.MODID,
                                "storm_debris"
                        ),
                        DefaultVertexFormat.POSITION_COLOR
                );

        event.registerShader(
                debrisShader,
                loaded -> {
                    stormDebrisShader = loaded;
                    LOGGER.info("Desert Storms: storm_debris shader loaded");
                }
        );
    }

    public static ShaderInstance getStormVolumeShader() {
        return stormVolumeShader;
    }

    public static ShaderInstance getStormDomeShader() {
        return stormDomeShader;
    }

    public static ShaderInstance getStormVignetteShader() {
        return stormVignetteShader;
    }

    public static ShaderInstance getStormFlashShader() {
        return stormFlashShader;
    }

    public static ShaderInstance getStormFrontShader() {
        return stormFrontShader;
    }

    public static ShaderInstance getStormFrontHighShader() {
        return stormFrontHighShader;
    }

    public static ShaderInstance getStormDebrisShader() {
        return stormDebrisShader;
    }
}
