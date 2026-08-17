package com.BreadRes.DesertStorms.logic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SandstormUtils {

    private static final Map<UUID, ProximityCache> PROXIMITY_CACHE =
            new ConcurrentHashMap<>();

    private static final String[] AUTO_MATCH =
            new String[] {
                    "desert",
                    "badlands",
                    "mesa",
                    "wasteland",
                    "volcanic_plains",
                    "dryland",
                    "scrubland",
                    "shrubland",
                    "rocky_shrubland",
                    "dead_forest",
                    "arid",
                    "barren",
                    "ash"
            };

    public static boolean isSandstormBiome(
            Holder<Biome> biome
    ) {
        if (biome == null) {
            return false;
        }

        if (
                biome.is(
                        StormBiomeTags.STORM_BIOME_BLACKLIST
                )
        ) {
            return false;
        }

        if (
                biome.is(
                        StormBiomeTags.STORM_BIOMES
                )
        ) {
            return true;
        }

        return biome
                .unwrapKey()
                .map(
                        key ->
                                isAutoMatchedBiome(
                                        key.location()
                                )
                )
                .orElse(false);
    }

    public static boolean isSandstormBiome(
            ResourceLocation biomeKey
    ) {
        return isAutoMatchedBiome(
                biomeKey
        );
    }

    private static boolean isAutoMatchedBiome(
            ResourceLocation biomeKey
    ) {
        if (biomeKey == null) {
            return false;
        }

        String path =
                biomeKey
                        .getPath()
                        .toLowerCase();

        for (String token : AUTO_MATCH) {
            if (path.contains(token)) {
                return true;
            }
        }

        return false;
    }

    public static float getDesertProximity(
            Player player
    ) {
        Level level =
                player.level();

        long gameTime =
                level.getGameTime();

        int cacheTicks =
                level.isClientSide
                        ? 1
                        : 10;

        ProximityCache cached =
                PROXIMITY_CACHE.get(
                        player.getUUID()
                );

        if (
                cached != null
                        && cached.level == level
                        && gameTime
                        - cached.gameTime
                        >= 0
                        && gameTime
                        - cached.gameTime
                        < cacheTicks
        ) {
            return cached.value;
        }

        BlockPos center =
                player.blockPosition();

        int radius =
                64;

        float maxWeight =
                0f;

        for (
                int dx = -radius;
                dx <= radius;
                dx += 8
        ) {
            for (
                    int dz = -radius;
                    dz <= radius;
                    dz += 8
            ) {
                BlockPos pos =
                        center.offset(
                                dx,
                                0,
                                dz
                        );

                Holder<Biome> biome =
                        level.getBiome(
                                pos
                        );

                if (
                        !isSandstormBiome(
                                biome
                        )
                ) {
                    continue;
                }

                double dist =
                        Math.sqrt(
                                dx * dx
                                        + dz * dz
                        );

                float weight =
                        Mth.clamp(
                                1.0f
                                        - (float) dist
                                        / radius,
                                0f,
                                1f
                        );

                if (weight > maxWeight) {
                    maxWeight =
                            weight;
                }
            }
        }

        PROXIMITY_CACHE.put(
                player.getUUID(),
                new ProximityCache(
                        level,
                        gameTime,
                        maxWeight
                )
        );

        return maxWeight;
    }

    public static BlockPos findClosestDesert(
            Player player,
            int radius
    ) {
        BlockPos center =
                player.blockPosition();

        Level level =
                player.level();

        for (
                int dx = -radius;
                dx <= radius;
                dx += 16
        ) {
            for (
                    int dz = -radius;
                    dz <= radius;
                    dz += 16
            ) {
                BlockPos check =
                        center.offset(
                                dx,
                                0,
                                dz
                        );

                Holder<Biome> biome =
                        level.getBiome(
                                check
                        );

                if (
                        isSandstormBiome(
                                biome
                        )
                ) {
                    return check;
                }
            }
        }

        return null;
    }

    public static void clearProximityCache() {
        PROXIMITY_CACHE.clear();
    }

    private static final class ProximityCache {
        private final Level level;
        private final long gameTime;
        private final float value;

        private ProximityCache(
                Level level,
                long gameTime,
                float value
        ) {
            this.level =
                    level;

            this.gameTime =
                    gameTime;

            this.value =
                    value;
        }
    }
}
