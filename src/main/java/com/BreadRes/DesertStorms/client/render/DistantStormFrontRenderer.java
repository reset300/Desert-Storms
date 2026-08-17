package com.BreadRes.DesertStorms.client.render;

import com.BreadRes.DesertStorms.DesertStorms;
import com.BreadRes.DesertStorms.client.ClientStormSettings;
import com.BreadRes.DesertStorms.client.SandstormClientEffects;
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
import net.minecraft.world.level.ChunkPos;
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
public final class DistantStormFrontRenderer {

    private static final Minecraft MC =
            Minecraft.getInstance();

    private static final long HASH_X =
            0x9E3779B97F4A7C15L;

    private static final long HASH_Z =
            0xC2B2AE3D27D4EB4FL;

    private DistantStormFrontRenderer() {
    }

    @SubscribeEvent
    public static void onRenderLevel(
            RenderLevelStageEvent event
    ) {
        if (
                event.getStage()
                        != RenderLevelStageEvent.Stage.AFTER_TRIPWIRE_BLOCKS
                        || !StormVisualTransition.isVisible()
                        || MC.player == null
        ) {
            return;
        }

        ClientLevel level =
                MC.level;

        if (level == null) {
            return;
        }

        ClientStormSettings.Data settings =
                ClientStormSettings.get();

        if (!settings.stormClouds) {
            return;
        }

        float proximity =
                SandstormUtils.getDesertProximity(
                        MC.player
                );

        float visualExposure =
                StormExposureTracker.getExposure();

        if (visualExposure <= 0.02f) {
            return;
        }

        ShaderInstance shader =
                settings.cinematicCloudShader
                        ? StormShaderRegistry.getStormFrontHighShader()
                        : StormShaderRegistry.getStormFrontShader();

        if (shader == null) {
            return;
        }

        Vec3 camera =
                event.getCamera().getPosition();

        int phase =
                SandstormManager
                        .getPhase()
                        .ordinal()
                        + 1;

        float phaseT =
                (phase - 1f) / 4f;

        float partial =
                event
                        .getPartialTick()
                        .getGameTimeDeltaPartialTick(
                                false
                        );

        double motionTime =
                level.getGameTime()
                        / 20.0
                        + partial
                        / 20.0;

        Vec3 wind =
                SandstormManager.getCurrentWindVec();

        double windLength =
                Math.sqrt(
                        wind.x * wind.x
                                + wind.z * wind.z
                );

        double windX =
                1.0;

        double windZ =
                0.0;

        if (windLength > 0.000001) {
            windX =
                    wind.x / windLength;

            windZ =
                    wind.z / windLength;
        }

        int renderChunks =
                Math.min(
                        ClientStormSettings.getRenderDistanceChunks(),
                        Math.max(
                                2,
                                MC.options
                                        .renderDistance()
                                        .get()
                        )
                );

        int chunkRadius =
                renderChunks;

        float maxDistance =
                Math.max(
                        24f,
                        renderChunks * 16f
                                - 24f
                );

        double maxDistanceSq =
                maxDistance * maxDistance;

        ChunkPos centerChunk =
                new ChunkPos(
                        MC.player.blockPosition()
                );

        BufferBuilder builder =
                Tesselator
                        .getInstance()
                        .begin(
                                VertexFormat.Mode.QUADS,
                                DefaultVertexFormat.POSITION_TEX
                        );

        int rendered =
                0;

        int maxClumps =
                ClientStormSettings.getCloudMaxClumps(
                        phase
                );

        float keepChance =
                ClientStormSettings.getCloudKeepChance();

        float secondClumpChance =
                ClientStormSettings.getSecondClumpChance();

        for (
                int chunkX =
                        centerChunk.x - chunkRadius;
                chunkX <=
                        centerChunk.x + chunkRadius;
                chunkX++
        ) {
            for (
                    int chunkZ =
                            centerChunk.z - chunkRadius;
                    chunkZ <=
                            centerChunk.z + chunkRadius;
                    chunkZ++
            ) {
                double chunkCenterX =
                        chunkX * 16.0
                                + 8.0;

                double chunkCenterZ =
                        chunkZ * 16.0
                                + 8.0;

                double chunkDx =
                        chunkCenterX
                                - camera.x;

                double chunkDz =
                        chunkCenterZ
                                - camera.z;

                if (
                        chunkDx * chunkDx
                                + chunkDz * chunkDz
                                > maxDistanceSq
                ) {
                    continue;
                }

                if (
                        !level.hasChunk(
                                chunkX,
                                chunkZ
                        )
                ) {
                    continue;
                }

                var cells =
                        StormSurfaceCache.getCells(
                                level,
                                chunkX,
                                chunkZ
                        );

                if (cells.isEmpty()) {
                    continue;
                }

                for (
                        StormSurfaceCache.StormCell cell
                                : cells
                ) {
                    double cellCenterX =
                            (
                                    cell.minX()
                                            + cell.maxX()
                            ) * 0.5;

                    double cellCenterZ =
                            (
                                    cell.minZ()
                                            + cell.maxZ()
                            ) * 0.5;

                    double dx =
                            cellCenterX - camera.x;

                    double dz =
                            cellCenterZ - camera.z;

                    double distanceSq =
                            dx * dx
                                    + dz * dz;

                    if (
                            distanceSq >
                                    maxDistanceSq
                    ) {
                        continue;
                    }

                    long seed =
                            hash(
                                    cell.minX(),
                                    cell.minZ()
                            );

                    float keepRoll =
                            unit(
                                    mix(
                                            seed
                                                    ^ 0x6A09E667F3BCC909L
                                    )
                            );

                    if (
                            keepChance < 0.999f
                                    && keepRoll > keepChance
                    ) {
                        continue;
                    }

                    emitCellClumps(
                            builder,
                            camera,
                            cell,
                            seed,
                            motionTime,
                            phaseT,
                            windX,
                            windZ,
                            secondClumpChance
                    );

                    rendered +=
                            1
                                    + (
                                    unit(
                                            mix(seed)
                                    ) > 1f - secondClumpChance
                                            ? 1
                                            : 0
                            );

                    if (rendered >= maxClumps) {
                        break;
                    }
                }

                if (rendered >= maxClumps) {
                    break;
                }
            }

            if (rendered >= maxClumps) {
                break;
            }
        }

        if (rendered == 0) {
            return;
        }

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(
                () -> shader
        );

        setUniform(
                shader,
                "Phase",
                (float) phase
        );

        setUniform(
                shader,
                "Distance",
                maxDistance
        );

        setUniform(
                shader,
                "Flash",
                SandstormClientEffects
                        .getLightningFlashStrength()
                        * visualExposure
        );

        setUniform(
                shader,
                "StormStrength",
                StormVisualTransition.getStrength()
                        * visualExposure
        );

        BufferUploader.drawWithShader(
                builder.buildOrThrow()
        );

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static void emitCellClumps(
            BufferBuilder builder,
            Vec3 camera,
            StormSurfaceCache.StormCell cell,
            long seed,
            double motionTime,
            float phaseT,
            double windX,
            double windZ,
            float secondClumpChance
    ) {
        emitClump(
                builder,
                camera,
                cell,
                seed,
                motionTime,
                phaseT,
                windX,
                windZ,
                0
        );

        long secondSeed =
                mix(seed);

        if (
                unit(secondSeed)
                        > 1f - secondClumpChance
        ) {
            emitClump(
                    builder,
                    camera,
                    cell,
                    secondSeed,
                    motionTime,
                    phaseT,
                    windX,
                    windZ,
                    1
            );
        }
    }

    private static void emitClump(
            BufferBuilder builder,
            Vec3 camera,
            StormSurfaceCache.StormCell cell,
            long seed,
            double motionTime,
            float phaseT,
            double windX,
            double windZ,
            int secondary
    ) {
        long s =
                seed;

        float rx =
                unit(s);

        s =
                mix(s);

        float rz =
                unit(s);

        s =
                mix(s);

        float sizeRoll =
                unit(s);

        s =
                mix(s);

        float heightRoll =
                unit(s);

        s =
                mix(s);

        float phaseRoll =
                unit(s);

        s =
                mix(s);

        float speedRoll =
                unit(s);

        float cellWidth =
                cell.maxX()
                        - cell.minX();

        float cellDepth =
                cell.maxZ()
                        - cell.minZ();

        double baseX =
                cell.minX()
                        + 0.8
                        + rx
                        * Math.max(
                        0.2,
                        cellWidth - 1.6
                );

        double baseZ =
                cell.minZ()
                        + 0.8
                        + rz
                        * Math.max(
                        0.2,
                        cellDepth - 1.6
                );

        float sizeClass =
                sizeRoll;

        float halfWidth;
        float halfHeight;

        if (sizeClass > 0.78f) {
            halfWidth =
                    14f
                            + sizeRoll * 13f;

            halfHeight =
                    11f
                            + heightRoll * 16f;
        } else if (sizeClass > 0.34f) {
            halfWidth =
                    8f
                            + sizeRoll * 10f;

            halfHeight =
                    7f
                            + heightRoll * 11f;
        } else {
            halfWidth =
                    4.5f
                            + sizeRoll * 6f;

            halfHeight =
                    4.5f
                            + heightRoll * 7f;
        }

        if (secondary != 0) {
            halfWidth *=
                    0.68f;

            halfHeight *=
                    0.72f;
        }

        double driftAmplitude =
                18.0
                        + sizeRoll * 24.0;

        double driftSpeed =
                0.18
                        + speedRoll * 0.10;

        double motionPhase =
                motionTime * driftSpeed
                        + phaseRoll
                        * Math.PI
                        * 2.0;

        double forwardDrift =
                Math.sin(
                        motionPhase
                )
                        * driftAmplitude;

        double worldX =
                baseX
                        + windX * forwardDrift;

        double worldZ =
                baseZ
                        + windZ * forwardDrift;

        float verticalRange =
                14f
                        + phaseT * 28f;

        float centerY =
                cell.surfaceY()
                        + 2f
                        + halfHeight
                        + heightRoll
                        * verticalRange;

        float localX =
                (float) (
                        worldX - camera.x
                );

        float localY =
                centerY
                        - (float) camera.y;

        float localZ =
                (float) (
                        worldZ - camera.z
                );

        double toCameraX =
                camera.x - worldX;

        double toCameraZ =
                camera.z - worldZ;

        double cameraLength =
                Math.sqrt(
                        toCameraX * toCameraX
                                + toCameraZ * toCameraZ
                );

        float rightX =
                1f;

        float rightZ =
                0f;

        if (cameraLength > 0.0001) {
            rightX =
                    (float) (
                            -toCameraZ
                                    / cameraLength
                    );

            rightZ =
                    (float) (
                            toCameraX
                                    / cameraLength
                    );
        }

        emitBillboard(
                builder,
                localX,
                localY,
                localZ,
                rightX,
                rightZ,
                halfWidth,
                halfHeight
        );
    }

    private static void emitBillboard(
            BufferBuilder builder,
            float x,
            float y,
            float z,
            float rightX,
            float rightZ,
            float halfWidth,
            float halfHeight
    ) {
        float x0 =
                x
                        - rightX
                        * halfWidth;

        float z0 =
                z
                        - rightZ
                        * halfWidth;

        float x1 =
                x
                        + rightX
                        * halfWidth;

        float z1 =
                z
                        + rightZ
                        * halfWidth;

        float bottom =
                y - halfHeight;

        float top =
                y + halfHeight;

        builder.addVertex(
                        x0,
                        bottom,
                        z0
                )
                .setUv(
                        0f,
                        1f
                );

        builder.addVertex(
                        x1,
                        bottom,
                        z1
                )
                .setUv(
                        1f,
                        1f
                );

        builder.addVertex(
                        x1,
                        top,
                        z1
                )
                .setUv(
                        1f,
                        0f
                );

        builder.addVertex(
                        x0,
                        top,
                        z0
                )
                .setUv(
                        0f,
                        0f
                );
    }

    private static long hash(
            int x,
            int z
    ) {
        return mix(
                x * HASH_X
                        ^ z * HASH_Z
        );
    }

    private static long mix(
            long value
    ) {
        value ^=
                value >>> 33;

        value *=
                0xff51afd7ed558ccdl;

        value ^=
                value >>> 33;

        value *=
                0xc4ceb9fe1a85ec53l;

        value ^=
                value >>> 33;

        return value;
    }

    private static float unit(
            long value
    ) {
        return (
                value >>> 40
        ) / 16777215f;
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
}
