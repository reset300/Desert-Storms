package com.BreadRes.DesertStorms.logic;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class ShelterDetector {

    private static final double WIND_CHECK_DISTANCE = 10.0;
    private static final double ROOF_CHECK_DISTANCE = 8.0;
    private static final double STEP = 0.2;

    private ShelterDetector() {}

    public static float getShelterFactor(Player player) {
        return getShelterFactor(player, SandstormManager.getCurrentWindVec());
    }

    public static float getShelterFactor(Player player, Vec3 wind) {
        Level level = player.level();

        Vec3 horizontalWind = new Vec3(wind.x, 0, wind.z);

        if (horizontalWind.lengthSqr() < 0.0001) {
            return getRoofProtection(player);
        }

        horizontalWind = horizontalWind.normalize();

        Vec3 incoming = horizontalWind.scale(-1.0);
        Vec3 side = new Vec3(-incoming.z, 0, incoming.x);

        Vec3 base = player.position();

        Vec3[] origins = new Vec3[] {
                base.add(0, 0.25, 0),
                base.add(0, 0.95, 0),
                base.add(0, 1.55, 0),

                base.add(side.scale(0.35)).add(0, 0.45, 0),
                base.add(side.scale(-0.35)).add(0, 0.45, 0),

                base.add(side.scale(0.35)).add(0, 1.4, 0),
                base.add(side.scale(-0.35)).add(0, 1.4, 0)
        };

        int blocked = 0;

        for (Vec3 origin : origins) {
            Vec3 end = origin.add(incoming.scale(WIND_CHECK_DISTANCE));

            if (isRayBlocked(level, origin, end)) {
                blocked++;
            }
        }

        float windProtection = blocked / (float) origins.length;
        float roofProtection = getRoofProtection(player);

        float shelter =
                windProtection * 0.78f
                        + roofProtection * 0.22f;

        if (windProtection >= 0.85f && roofProtection >= 0.6f) {
            shelter = Math.max(shelter, 0.95f);
        }

        return Math.max(0f, Math.min(1f, shelter));
    }

    public static boolean isWellSheltered(Player player) {
        return getShelterFactor(player) >= 0.82f;
    }

    public static float getVisualExposure(Player player) {
        Level level = player.level();

        BlockPos eye = BlockPos.containing(
                player.getX(),
                player.getEyeY(),
                player.getZ()
        );

        int[][] offsets = new int[][] {
                {0, 0},
                {2, 0},
                {-2, 0},
                {0, 2},
                {0, -2}
        };

        float skyExposure = 0f;
        float surfaceExposure = 0f;

        for (int[] offset : offsets) {
            int x = eye.getX() + offset[0];
            int z = eye.getZ() + offset[1];

            BlockPos sample = new BlockPos(
                    x,
                    eye.getY(),
                    z
            );

            if (level.canSeeSky(sample)) {
                skyExposure += 1f;
            }

            int surfaceY = level.getHeight(
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    x,
                    z
            );

            float depth = (float) (surfaceY - player.getEyeY());

            float sampleExposure;

            if (depth <= 1.5f) {
                sampleExposure = 1f;
            } else if (depth >= 8f) {
                sampleExposure = 0f;
            } else {
                sampleExposure =
                        1f
                                - (
                                depth - 1.5f
                        ) / 6.5f;
            }

            surfaceExposure += sampleExposure;
        }

        skyExposure /= offsets.length;
        surfaceExposure /= offsets.length;

        if (
                skyExposure <= 0.001f
                        && surfaceExposure <= 0.001f
        ) {
            return 0f;
        }

        float shelter =
                getShelterFactor(player);

        float windExposure =
                1f - shelter;

        float exposure =
                Math.max(
                        skyExposure,
                        surfaceExposure
                                * windExposure
                );

        if (skyExposure < 0.2f) {
            exposure *= 0.82f;
        }

        return Math.max(
                0f,
                Math.min(
                        1f,
                        exposure
                )
        );
    }

    private static float getRoofProtection(Player player) {
        Level level = player.level();
        Vec3 base = player.position();

        Vec3[] origins = new Vec3[] {
                base.add(0, 1.75, 0),
                base.add(0.45, 1.75, 0),
                base.add(-0.45, 1.75, 0),
                base.add(0, 1.75, 0.45),
                base.add(0, 1.75, -0.45)
        };

        int blocked = 0;

        for (Vec3 origin : origins) {
            Vec3 end = origin.add(0, ROOF_CHECK_DISTANCE, 0);

            if (isRayBlocked(level, origin, end)) {
                blocked++;
            }
        }

        return blocked / (float) origins.length;
    }

    private static boolean isRayBlocked(Level level, Vec3 start, Vec3 end) {
        Vec3 delta = end.subtract(start);
        double distance = delta.length();

        if (distance <= 0.0001) {
            return false;
        }

        Vec3 direction = delta.scale(1.0 / distance);

        for (double d = STEP; d <= distance; d += STEP) {
            Vec3 point = start.add(direction.scale(d));

            BlockPos pos = BlockPos.containing(
                    point.x,
                    point.y,
                    point.z
            );

            BlockState state = level.getBlockState(pos);

            if (state.isAir()) {
                continue;
            }

            VoxelShape shape = state.getCollisionShape(level, pos);

            if (shape.isEmpty()) {
                continue;
            }

            double localX = point.x - pos.getX();
            double localY = point.y - pos.getY();
            double localZ = point.z - pos.getZ();

            for (AABB box : shape.toAabbs()) {
                if (box.contains(localX, localY, localZ)) {
                    return true;
                }
            }
        }

        return false;
    }
}