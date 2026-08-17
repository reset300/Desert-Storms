package com.BreadRes.DesertStorms.client.render;

import com.BreadRes.DesertStorms.logic.SandstormUtils;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class StormSurfaceCache {

    private static final int CELL_SIZE = 8;
    private static final long MAX_AGE = 600L;
    private static final Map<Long, CachedChunk> CACHE = new HashMap<>();
    private static ClientLevel cachedLevel;

    private StormSurfaceCache() {
    }

    public static List<StormCell> getCells(
            ClientLevel level,
            int chunkX,
            int chunkZ
    ) {
        if (cachedLevel != level) {
            cachedLevel = level;
            CACHE.clear();
        }

        long key =
                net.minecraft.world.level.ChunkPos.asLong(
                        chunkX,
                        chunkZ
                );

        long now =
                level.getGameTime();

        CachedChunk cached =
                CACHE.get(key);

        if (
                cached != null
                        && now - cached.time()
                        <= MAX_AGE
        ) {
            return cached.cells();
        }

        List<StormCell> cells =
                scan(
                        level,
                        chunkX,
                        chunkZ
                );

        CACHE.put(
                key,
                new CachedChunk(
                        now,
                        cells
                )
        );

        return cells;
    }

    public static void clear() {
        CACHE.clear();
        cachedLevel = null;
    }

    private static List<StormCell> scan(
            ClientLevel level,
            int chunkX,
            int chunkZ
    ) {
        List<StormCell> result =
                new ArrayList<>(4);

        int chunkMinX =
                chunkX << 4;

        int chunkMinZ =
                chunkZ << 4;

        for (
                int localX = 0;
                localX < 16;
                localX += CELL_SIZE
        ) {
            for (
                    int localZ = 0;
                    localZ < 16;
                    localZ += CELL_SIZE
            ) {
                int minX =
                        chunkMinX + localX;

                int minZ =
                        chunkMinZ + localZ;

                int maxX =
                        minX + CELL_SIZE;

                int maxZ =
                        minZ + CELL_SIZE;

                int centerX =
                        minX
                                + CELL_SIZE / 2;

                int centerZ =
                        minZ
                                + CELL_SIZE / 2;

                int centerSurface =
                        getRealSurfaceY(
                                level,
                                centerX,
                                centerZ
                        );

                BlockPos biomePos =
                        new BlockPos(
                                centerX,
                                centerSurface,
                                centerZ
                        );

                var biome =
                        level.getBiome(
                                biomePos
                        );

                if (
                        !SandstormUtils
                                .isSandstormBiome(
                                        biome
                                )
                ) {
                    continue;
                }

                int h00 =
                        getRealSurfaceY(
                                level,
                                minX + 1,
                                minZ + 1
                        );

                int h10 =
                        getRealSurfaceY(
                                level,
                                maxX - 1,
                                minZ + 1
                        );

                int h01 =
                        getRealSurfaceY(
                                level,
                                minX + 1,
                                maxZ - 1
                        );

                int h11 =
                        getRealSurfaceY(
                                level,
                                maxX - 1,
                                maxZ - 1
                        );

                int baseY =
                        Math.max(
                                centerSurface,
                                Math.max(
                                        Math.max(
                                                h00,
                                                h10
                                        ),
                                        Math.max(
                                                h01,
                                                h11
                                        )
                                )
                        );

                result.add(
                        new StormCell(
                                minX,
                                minZ,
                                maxX,
                                maxZ,
                                baseY
                        )
                );
            }
        }

        return List.copyOf(
                result
        );
    }

    private static int getRealSurfaceY(
            ClientLevel level,
            int x,
            int z
    ) {
        int minY =
                level.getMinBuildHeight();

        int motionHeight =
                level.getHeight(
                        Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        x,
                        z
                );

        if (
                motionHeight
                        > minY + 4
        ) {
            return motionHeight;
        }

        int worldSurface =
                level.getHeight(
                        Heightmap.Types.WORLD_SURFACE,
                        x,
                        z
                );

        if (
                worldSurface
                        > minY + 4
        ) {
            return worldSurface;
        }

        BlockPos.MutableBlockPos pos =
                new BlockPos.MutableBlockPos(
                        x,
                        level.getMaxBuildHeight() - 1,
                        z
                );

        for (
                int y =
                        level.getMaxBuildHeight() - 1;
                y >= minY;
                y--
        ) {
            pos.setY(y);

            var state =
                    level.getBlockState(
                            pos
                    );

            if (
                    !state.isAir()
                            && state
                            .getFluidState()
                            .isEmpty()
            ) {
                return y + 1;
            }
        }

        return minY + 1;
    }

    private record CachedChunk(
            long time,
            List<StormCell> cells
    ) {
    }

    public record StormCell(
            int minX,
            int minZ,
            int maxX,
            int maxZ,
            int surfaceY
    ) {
    }
}
