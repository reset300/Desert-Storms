package com.BreadRes.DesertStorms.logic;

import com.BreadRes.DesertStorms.config.StormConfig;
import com.BreadRes.DesertStorms.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.HashMap;
import java.util.Map;

public final class StormAccumulationController {

    private static final Map<Long, Integer> PLACED_PER_CHUNK =
            new HashMap<>();

    private StormAccumulationController() {
    }

    public static void resetStormBudget() {
        PLACED_PER_CHUNK.clear();
    }

    public static void tick(
            ServerLevel level,
            SandstormPhase phase,
            int tickCounter
    ) {
        if (
                !StormConfig
                        .ENABLE_SAND_ACCUMULATION
                        .get()
                || phase.ordinal()
                        < SandstormPhase.PHASE_4.ordinal()
        ) {
            return;
        }

        int interval =
                StormConfig
                        .SAND_ACCUMULATION_INTERVAL
                        .get();

        if (
                interval <= 0
                        || tickCounter % interval != 0
        ) {
            return;
        }

        int phaseNumber =
                phase.ordinal()
                        + 1;

        for (
                ServerPlayer player :
                level.players()
        ) {
            if (
                    !player.isAlive()
                            || player.isSpectator()
                            || SandstormUtils
                            .getDesertProximity(player)
                            <= 0.2f
            ) {
                continue;
            }

            int attempts =
                    phaseNumber == 5
                            ? 4
                            : 2;

            for (int i = 0; i < attempts; i++) {
                tryPlace(
                        level,
                        player
                );
            }
        }
    }

    private static void tryPlace(
            ServerLevel level,
            ServerPlayer player
    ) {
        int x =
                player.blockPosition()
                        .getX()
                        + level.random.nextInt(49)
                        - 24;

        int z =
                player.blockPosition()
                        .getZ()
                        + level.random.nextInt(49)
                        - 24;

        int y =
                level.getHeight(
                        Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        x,
                        z
                );

        BlockPos target =
                new BlockPos(
                        x,
                        y,
                        z
                );

        if (
                !level.hasChunkAt(target)
                        || !level.canSeeSky(target)
                        || !level
                        .getBlockState(target)
                        .isAir()
                        || !SandstormUtils
                        .isSandstormBiome(
                                level.getBiome(target)
                        )
        ) {
            return;
        }

        BlockPos below =
                target.below();

        BlockState base =
                level.getBlockState(
                        below
                );

        if (!isNaturalSurface(base)) {
            return;
        }

        int chunkX =
                x >> 4;

        int chunkZ =
                z >> 4;

        long key =
                (
                        (long) chunkX
                                << 32
                )
                        ^ (
                        chunkZ
                                & 0xffffffffL
                );

        int current =
                PLACED_PER_CHUNK
                        .getOrDefault(
                                key,
                                0
                        );

        int max =
                StormConfig
                        .SAND_ACCUMULATION_PER_CHUNK
                        .get();

        if (
                max <= 0
                        || current >= max
        ) {
            return;
        }

        level.setBlock(
                target,
                ModBlocks
                        .SAND_DRIFT
                        .get()
                        .defaultBlockState(),
                3
        );

        PLACED_PER_CHUNK.put(
                key,
                current + 1
        );
    }

    private static boolean isNaturalSurface(
            BlockState state
    ) {
        return state.is(Blocks.SAND)
                || state.is(Blocks.RED_SAND)
                || state.is(Blocks.SANDSTONE)
                || state.is(Blocks.RED_SANDSTONE)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.STONE)
                || state.is(Blocks.TERRACOTTA)
                || state.is(Blocks.ORANGE_TERRACOTTA)
                || state.is(Blocks.WHITE_TERRACOTTA)
                || state.is(Blocks.YELLOW_TERRACOTTA)
                || state.is(Blocks.BROWN_TERRACOTTA)
                || state.is(Blocks.RED_TERRACOTTA)
                || state.is(Blocks.LIGHT_GRAY_TERRACOTTA);
    }
}
