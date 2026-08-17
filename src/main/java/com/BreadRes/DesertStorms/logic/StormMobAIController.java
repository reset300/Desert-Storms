package com.BreadRes.DesertStorms.logic;

import com.BreadRes.DesertStorms.config.StormConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class StormMobAIController {

    private static final Map<Integer, ShelterMemory> SHELTERS =
            new HashMap<>();

    private StormMobAIController() {
    }

    public static void tick(
            Mob mob,
            ServerLevel level,
            SandstormPhase phase
    ) {
        int phaseNumber =
                phase.ordinal()
                        + 1;

        if (
                StormConfig
                        .ENABLE_AI_VISIBILITY_REDUCTION
                        .get()
        ) {
            reduceVisibility(
                    mob,
                    phaseNumber
            );
        }

        if (
                !StormConfig
                        .ENABLE_MOB_SHELTER_AI
                        .get()
                || phaseNumber < 3
                || !(mob instanceof PathfinderMob pathfinder)
                || !shouldSeekShelter(mob)
        ) {
            SHELTERS.remove(
                    mob.getId()
            );
            return;
        }

        if (
                !level.canSeeSky(
                        mob.blockPosition()
                )
        ) {
            SHELTERS.remove(
                    mob.getId()
            );
            return;
        }

        ShelterMemory memory =
                SHELTERS.get(
                        mob.getId()
                );

        if (
                memory != null
                        && memory.level == level
        ) {
            if (
                    !isValidShelter(
                            level,
                            memory.target
                    )
            ) {
                SHELTERS.remove(
                        mob.getId()
                );

                memory = null;
            } else if (
                    mob.blockPosition()
                            .distSqr(
                                    memory.target
                            )
                            <= 4.0
            ) {
                pathfinder
                        .getNavigation()
                        .stop();

                return;
            } else {
                if (
                        (
                                mob.tickCount
                                        + mob.getId()
                        ) % 20
                                == 0
                ) {
                    boolean moving =
                            pathfinder
                                    .getNavigation()
                                    .moveTo(
                                            memory.target.getX()
                                                    + 0.5,
                                            memory.target.getY(),
                                            memory.target.getZ()
                                                    + 0.5,
                                            shelterSpeed(
                                                    phaseNumber
                                            )
                                    );

                    if (!moving) {
                        SHELTERS.remove(
                                mob.getId()
                        );

                        memory = null;
                    }
                }

                if (memory != null) {
                    return;
                }
            }
        }

        int searchInterval =
                phaseNumber >= 5
                        ? 32
                        : phaseNumber >= 4
                        ? 44
                        : 64;

        if (
                (
                        mob.tickCount
                                + mob.getId()
                ) % searchInterval
                        != 0
        ) {
            return;
        }

        List<Candidate> candidates =
                findShelterCandidates(
                        pathfinder,
                        level,
                        phaseNumber
                );

        for (Candidate candidate : candidates) {
            boolean moving =
                    pathfinder
                            .getNavigation()
                            .moveTo(
                                    candidate.pos.getX()
                                            + 0.5,
                                    candidate.pos.getY(),
                                    candidate.pos.getZ()
                                            + 0.5,
                                    shelterSpeed(
                                            phaseNumber
                                    )
                            );

            if (!moving) {
                continue;
            }

            SHELTERS.put(
                    mob.getId(),
                    new ShelterMemory(
                            level,
                            candidate.pos
                    )
            );

            return;
        }
    }

    private static void reduceVisibility(
            Mob mob,
            int phase
    ) {
        if (phase < 2) {
            return;
        }

        LivingEntity target =
                mob.getTarget();

        if (
                target == null
                        || !target.isAlive()
        ) {
            return;
        }

        double maxDistance =
                switch (phase) {
                    case 2 -> 30.0;
                    case 3 -> 22.0;
                    case 4 -> 14.0;
                    default -> 8.5;
                };

        if (
                mob.distanceToSqr(target)
                        > maxDistance
                        * maxDistance
        ) {
            mob.setTarget(null);
        }
    }

    private static boolean shouldSeekShelter(
            Mob mob
    ) {
        return mob instanceof Animal
                || mob instanceof AbstractVillager
                || mob instanceof Allay;
    }

    private static double shelterSpeed(
            int phase
    ) {
        return phase >= 5
                ? 1.38
                : phase >= 4
                ? 1.25
                : 1.12;
    }

    private static List<Candidate> findShelterCandidates(
            PathfinderMob mob,
            ServerLevel level,
            int phase
    ) {
        BlockPos origin =
                mob.blockPosition();

        int radius =
                phase >= 5
                        ? 24
                        : phase >= 4
                        ? 20
                        : 16;

        List<Candidate> candidates =
                new ArrayList<>();

        int[] rings =
                new int[] {
                        4,
                        7,
                        10,
                        13,
                        16,
                        20,
                        24
                };

        for (int ring : rings) {
            if (ring > radius) {
                break;
            }

            int points =
                    ring <= 7
                            ? 12
                            : 16;

            for (
                    int i = 0;
                    i < points;
                    i++
            ) {
                double angle =
                        (
                                Math.PI
                                        * 2.0
                        )
                                * i
                                / points;

                int x =
                        origin.getX()
                                + (int) Math.round(
                                Math.cos(angle)
                                        * ring
                        );

                int z =
                        origin.getZ()
                                + (int) Math.round(
                                Math.sin(angle)
                                        * ring
                        );

                BlockPos candidate =
                        findStandingPosition(
                                level,
                                x,
                                z,
                                origin.getY()
                        );

                if (candidate == null) {
                    continue;
                }

                double enclosure =
                        enclosureScore(
                                level,
                                candidate
                        );

                if (enclosure < 1.45) {
                    continue;
                }

                double distance =
                        Math.sqrt(
                                origin.distSqr(
                                        candidate
                                )
                        );

                double score =
                        distance
                                - enclosure * 3.6;

                candidates.add(
                        new Candidate(
                                candidate,
                                score
                        )
                );
            }
        }

        candidates.sort(
                Comparator.comparingDouble(
                        candidate ->
                                candidate.score
                )
        );

        if (candidates.size() > 8) {
            return new ArrayList<>(
                    candidates.subList(
                            0,
                            8
                    )
            );
        }

        return candidates;
    }

    private static BlockPos findStandingPosition(
            ServerLevel level,
            int x,
            int z,
            int originY
    ) {
        for (
                int y = originY + 4;
                y >= originY - 4;
                y--
        ) {
            BlockPos candidate =
                    new BlockPos(
                            x,
                            y,
                            z
                    );

            if (
                    !level.hasChunkAt(candidate)
                            || !isValidShelter(
                                    level,
                                    candidate
                            )
            ) {
                continue;
            }

            return candidate;
        }

        return null;
    }

    private static boolean isValidShelter(
            ServerLevel level,
            BlockPos candidate
    ) {
        if (
                level.canSeeSky(candidate)
                        || !level
                        .getBlockState(candidate)
                        .isAir()
                        || !level
                        .getBlockState(
                                candidate.above()
                        )
                        .isAir()
        ) {
            return false;
        }

        BlockPos floor =
                candidate.below();

        if (
                !level
                        .getBlockState(floor)
                        .isFaceSturdy(
                                level,
                                floor,
                                Direction.UP
                        )
        ) {
            return false;
        }

        for (
                int dy = 2;
                dy <= 7;
                dy++
        ) {
            BlockState roof =
                    level.getBlockState(
                            candidate.above(
                                    dy
                            )
                    );

            if (roof.isAir()) {
                continue;
            }

            return !roof.is(
                    BlockTags.LEAVES
            );
        }

        return false;
    }

    private static double enclosureScore(
            ServerLevel level,
            BlockPos candidate
    ) {
        double score =
                1.0;

        Direction[] directions =
                new Direction[] {
                        Direction.NORTH,
                        Direction.SOUTH,
                        Direction.WEST,
                        Direction.EAST
                };

        for (Direction direction : directions) {
            boolean blocked =
                    false;

            for (
                    int distance = 1;
                    distance <= 3;
                    distance++
            ) {
                BlockPos sample =
                        candidate.relative(
                                direction,
                                distance
                        );

                BlockState state =
                        level.getBlockState(
                                sample
                        );

                if (
                        !state.isAir()
                                && !state
                                .getCollisionShape(
                                        level,
                                        sample
                                )
                                .isEmpty()
                ) {
                    blocked = true;
                    break;
                }
            }

            if (blocked) {
                score +=
                        0.42;
            }
        }

        return score;
    }

    private record Candidate(
            BlockPos pos,
            double score
    ) {
    }

    private static final class ShelterMemory {

        private final ServerLevel level;
        private final BlockPos target;

        private ShelterMemory(
                ServerLevel level,
                BlockPos target
        ) {
            this.level =
                    level;

            this.target =
                    target;
        }
    }
}
