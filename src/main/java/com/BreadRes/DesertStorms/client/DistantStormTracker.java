package com.BreadRes.DesertStorms.client;

import com.BreadRes.DesertStorms.DesertStorms;
import com.BreadRes.DesertStorms.logic.SandstormManager;
import com.BreadRes.DesertStorms.logic.SandstormUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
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
public final class DistantStormTracker {

    private static final Minecraft MC =
            Minecraft.getInstance();

    private static BlockPos closestDesert;
    private static float closestDistance = Float.MAX_VALUE;
    private static int scanTimer;

    private DistantStormTracker() {
    }

    public static BlockPos getClosestDesert() {
        return closestDesert;
    }

    public static float getClosestDistance() {
        return closestDistance;
    }

    public static boolean hasDistantFront() {
        return closestDesert != null
                && closestDistance >= 42f
                && closestDistance <= 360f;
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
                        || !SandstormManager.isActive()
        ) {
            clear();
            return;
        }

        scanTimer--;

        if (scanTimer > 0) {
            if (closestDesert != null) {
                closestDistance =
                        (float) Math.sqrt(
                                player
                                        .blockPosition()
                                        .distSqr(
                                                closestDesert
                                        )
                        );
            }

            return;
        }

        scanTimer = 30;

        scan(
                player,
                level
        );
    }

    private static void scan(
            LocalPlayer player,
            ClientLevel level
    ) {
        BlockPos center =
                player.blockPosition();

        int renderBlocks =
                Math.max(
                        96,
                        MC.options
                                .renderDistance()
                                .get()
                                * 16
                                - 16
                );

        int radius =
                Math.min(
                        352,
                        renderBlocks
                );

        int step = 16;

        BlockPos best = null;
        double bestDistanceSq =
                Double.MAX_VALUE;

        for (
                int dx = -radius;
                dx <= radius;
                dx += step
        ) {
            for (
                    int dz = -radius;
                    dz <= radius;
                    dz += step
            ) {
                if (
                        dx == 0
                                && dz == 0
                ) {
                    continue;
                }

                double distSq =
                        (double) dx * dx
                                + (double) dz * dz;

                if (
                        distSq >= bestDistanceSq
                                || distSq
                                > (double) radius * radius
                ) {
                    continue;
                }

                BlockPos pos =
                        center.offset(
                                dx,
                                0,
                                dz
                        );

                if (!level.hasChunkAt(pos)) {
                    continue;
                }

                var biome =
                        level.getBiome(
                                pos
                        );

                if (
                        SandstormUtils
                                .isSandstormBiome(
                                        biome
                                )
                ) {
                    best = pos;
                    bestDistanceSq = distSq;
                }
            }
        }

        closestDesert = best;

        if (best == null) {
            closestDistance =
                    Float.MAX_VALUE;
        } else {
            closestDistance =
                    (float) Math.sqrt(
                            bestDistanceSq
                    );
        }
    }

    @SubscribeEvent
    public static void onLogout(
            ClientPlayerNetworkEvent.LoggingOut event
    ) {
        clear();
    }

    private static void clear() {
        closestDesert = null;
        closestDistance =
                Float.MAX_VALUE;
        scanTimer = 0;
    }
}
