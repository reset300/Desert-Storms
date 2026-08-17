package com.BreadRes.DesertStorms.logic;

import com.BreadRes.DesertStorms.config.StormConfig;
import com.BreadRes.DesertStorms.network.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

public class SandstormManager {

    private static final Random random = new Random();

    private static int directionTimer = 0;
    private static int tickCounter = 0;
    private static boolean active = false;

    private static SandstormPhase currentPhase = SandstormPhase.PHASE_1;

    private static int remainingTime = 0;

    private static float targetAngle = 0f;
    private static float currentAngle = 0f;

    private static int soundTimer = 0;
    private static int autoTriggerTimer = 0;
    private static int glassBreakingTimer = 0;
    private static int visualGustTimer = 40;
    private static int lightningCooldown = 0;
    private static int warningTicks = 0;
    private static SandstormPhase warningPhase = SandstormPhase.PHASE_1;
    private static float warningAngle = 0f;
    private static ResourceKey<Level> warningDimension;

    public static boolean isActive() {
        return active;
    }

    public static SandstormPhase getPhase() {
        return currentPhase;
    }

    public static int getRemainingTime() {
        return remainingTime;
    }

    public static float getCurrentAngle() {
        return currentAngle;
    }

    public static Vec3 getCurrentWindVec() {
        double rad = Math.toRadians(currentAngle);
        double strength = currentPhase.getWindStrength();

        return new Vec3(
                Math.cos(rad),
                0,
                Math.sin(rad)
        ).normalize().scale(strength);
    }

    public static void start(SandstormPhase phase) {
        warningTicks = 0;
        warningDimension = null;

        currentPhase = phase;
        remainingTime = randomDuration(currentPhase);
        active = true;

        targetAngle = random.nextFloat() * 360f;
        currentAngle = targetAngle;
        visualGustTimer = 20 + random.nextInt(40);

        StormAccumulationController.resetStormBudget();

        PacketHandler.sendToAll(
                new StartSandstormPacket(
                        currentPhase,
                        currentAngle,
                        remainingTime
                )
        );
    }

    private static void startPreparedStorm() {
        currentPhase = warningPhase;
        remainingTime = randomDuration(currentPhase);
        active = true;

        targetAngle = warningAngle;
        currentAngle = warningAngle;
        visualGustTimer = 20 + random.nextInt(40);

        warningTicks = 0;
        warningDimension = null;

        StormAccumulationController.resetStormBudget();

        PacketHandler.sendToAll(
                new StartSandstormPacket(
                        currentPhase,
                        currentAngle,
                        remainingTime
                )
        );
    }

    public static void setPhase(SandstormPhase phase) {
        currentPhase = phase;
    }

    public static void setAngle(float angle) {
        targetAngle = angle;
    }

    public static void setDuration(int duration) {
        remainingTime = duration;
    }

    public static void setActive(boolean value) {
        active = value;
    }

    public static void syncStormStateWithPlayer(ServerPlayer player) {
        if (
                !isActive()
                        && warningTicks > 0
                        && warningDimension != null
                        && warningDimension.equals(
                                player.level().dimension()
                        )
        ) {
            PacketHandler.sendToClient(
                    player,
                    new StormWarningPacket(
                            warningPhase,
                            warningAngle,
                            warningTicks
                    )
            );

            return;
        }

        if (isActive()) {
            PacketHandler.sendToClient(
                    player,
                    new StartSandstormPacket(
                            currentPhase,
                            currentAngle,
                            remainingTime
                    )
            );

            PacketHandler.sendToClient(
                    player,
                    new UpdateSandstormPacket(
                            currentPhase,
                            currentAngle,
                            remainingTime
                    )
            );
        } else {
            PacketHandler.sendToClient(
                    player,
                    new StopSandstormPacket()
            );
        }
    }

    public static void stop() {
        setActive(false);

        remainingTime = 0;
        glassBreakingTimer = 0;
        visualGustTimer = 40;
        warningTicks = 0;
        warningDimension = null;

        PacketHandler.sendToAll(
                new StopSandstormPacket()
        );
    }

    public static boolean isWellCovered(Player player) {
        if (!StormConfig.ENABLE_SHELTER_SYSTEM.get()) {
            return false;
        }

        return ShelterDetector.isWellSheltered(player);
    }

    public static boolean isInStormBiome(Entity entity) {

        if (entity instanceof Player player) {
            return SandstormUtils.getDesertProximity(player)
                    > 0.1f;
        }

        BlockPos pos = entity.blockPosition();

        if (entity.level().getServer() == null) {
            return false;
        }

        for (
                ServerPlayer player :
                entity.level()
                        .getServer()
                        .getPlayerList()
                        .getPlayers()
        ) {

            if (player.level() != entity.level()) {
                continue;
            }

            double distance =
                    player.position()
                            .distanceTo(
                                    entity.position()
                            );

            if (
                    distance <= 128
                            && SandstormUtils
                            .getDesertProximity(player)
                            > 0.1f
            ) {
                return true;
            }
        }

        return false;
    }

    public static float getWindStrength() {
        return isActive()
                ? currentPhase.getWindStrength()
                : 0f;
    }

    @SubscribeEvent
    public static void onTick(LevelTickEvent.Post event) {

        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        if (warningTicks > 0) {
            if (
                    warningDimension != null
                            && warningDimension.equals(
                                    level.dimension()
                            )
            ) {
                tickWarning(level);
            }

            return;
        }

        if (StormConfig.ENABLE_AUTO_TRIGGER.get()) {
            handleAutoTrigger(level);
        }

        if (!active) {
            return;
        }

        tickCounter++;
        directionTimer++;

        if (lightningCooldown > 0) {
            lightningCooldown--;
        }
        handleVisualGust(level);

        if (remainingTime <= 0) {

            int maxPhase =
                    StormConfig.MAX_STORM_PHASE.get();

            int currentPhaseNum =
                    currentPhase.ordinal() + 1;

            SandstormPhase oldPhase =
                    currentPhase;

            if (currentPhaseNum >= maxPhase) {

                stop();
                return;

            } else if (currentPhaseNum == 1) {

                if (random.nextInt(2) == 0) {

                    stop();
                    return;

                } else {

                    currentPhase =
                            SandstormPhase.PHASE_2;

                    remainingTime =
                            randomDuration(currentPhase);
                }

            } else {

                if (random.nextInt(10) < 3) {

                    currentPhase =
                            currentPhase.getPreviousPhase();

                } else {

                    currentPhase =
                            currentPhase.getNextPhase();

                    if (
                            currentPhase.ordinal() + 1
                                    > maxPhase
                    ) {
                        stop();
                        return;
                    }
                }

                remainingTime =
                        randomDuration(currentPhase);
            }

            if (oldPhase != currentPhase) {

                PacketHandler.sendToAll(
                        new PhaseChangePacket(
                                currentPhase
                        )
                );
            }

            PacketHandler.sendToAll(
                    new UpdateSandstormPacket(
                            currentPhase,
                            currentAngle,
                            remainingTime
                    )
            );

            return;
        }

        remainingTime--;

        if (
                remainingTime > 0
                        && tickCounter % 20 == 0
        ) {
            PacketHandler.sendToAll(
                    new UpdateSandstormPacket(
                            currentPhase,
                            currentAngle,
                            remainingTime
                    )
            );
        }

        if (directionTimer >= 6000) {

            directionTimer = 0;

            targetAngle =
                    random.nextFloat() * 360f;
        }

        float delta =
                wrapDegrees(
                        targetAngle - currentAngle
                );

        currentAngle += delta * 0.05f;

        try {
            processStormEntities(level);
        } catch (Exception e) {
            System.err.println(
                    "Error processing entities: "
                            + e.getMessage()
            );
        }

        if (
                currentPhase.ordinal()
                        >= SandstormPhase.PHASE_4.ordinal()
        ) {
            handleGlassBreaking(level);
        }

        StormAccumulationController.tick(
                level,
                currentPhase,
                tickCounter
        );
    }

    private static void processStormEntities(
            ServerLevel level
    ) {
        List<ServerPlayer> stormPlayers =
                level.players()
                        .stream()
                        .filter(
                                player ->
                                        player.isAlive()
                                                && !player.isSpectator()
                        )
                        .filter(
                                player ->
                                        SandstormUtils
                                                .getDesertProximity(
                                                        player
                                                )
                                                > 0.1f
                        )
                        .toList();

        if (stormPlayers.isEmpty()) {
            return;
        }

        for (ServerPlayer player : stormPlayers) {
            if (
                    !player.isAlive()
                            || player.isSpectator()
            ) {
                continue;
            }

            float shelter =
                    StormConfig.ENABLE_SHELTER_SYSTEM.get()
                            ? ShelterDetector.getShelterFactor(player)
                            : 0f;

            boolean isProtected =
                    checkCreateArmorProtection(player);

            if (shelter < 0.82f) {
                if (!isProtected) {
                    applyStormEffects(
                            player,
                            level
                    );
                }

                applyDamage(
                        player,
                        level
                );
            }

            if (
                    StormConfig.ENABLE_WIND_EFFECTS.get()
                            && shelter < 0.98f
            ) {
                applyWindToPlayer(
                        player,
                        shelter
                );
            }

            if (
                    StormConfig.ENABLE_LIGHTNING.get()
                            && currentPhase.ordinal()
                            >= SandstormPhase.PHASE_4.ordinal()
            ) {
                handleLightning(
                        player,
                        level
                );
            }
        }

        if ((tickCounter & 1) != 0) {
            return;
        }

        Set<Integer> processed =
                new HashSet<>();

        for (ServerPlayer source : stormPlayers) {
            AABB area =
                    source
                            .getBoundingBox()
                            .inflate(
                                    128.0
                            );

            List<Entity> nearby =
                    level.getEntities(
                            source,
                            area,
                            entity ->
                                    entity != null
                                            && !entity.isRemoved()
                                            && entity.isAlive()
                    );

            for (Entity entity : nearby) {
                if (
                        entity instanceof ServerPlayer
                                || !processed.add(
                                entity.getId()
                        )
                ) {
                    continue;
                }

                if (entity instanceof LivingEntity livingEntity) {
                    if (livingEntity.isSpectator()) {
                        continue;
                    }

                    if (
                            livingEntity instanceof Mob mob
                                    && SandstormUtils
                                    .isSandstormBiome(
                                            level.getBiome(
                                                    livingEntity.blockPosition()
                                            )
                                    )
                    ) {
                        StormMobAIController.tick(
                                mob,
                                level,
                                currentPhase
                        );
                    }

                    applyDamage(
                            livingEntity,
                            level
                    );

                    if (
                            StormConfig.ENABLE_LIGHTNING.get()
                                    && currentPhase.ordinal()
                                    >= SandstormPhase.PHASE_4.ordinal()
                    ) {
                        handleLightning(
                                livingEntity,
                                level
                        );
                    }
                }

                if (
                        StormConfig.ENABLE_WIND_EFFECTS.get()
                                && shouldApplyWindToEntity(
                                entity
                        )
                                && SandstormUtils.isSandstormBiome(
                                level.getBiome(
                                        entity.blockPosition()
                                )
                        )
                ) {
                    applyWindToEntity(
                            entity,
                            level
                    );
                }
            }
        }
    }

    private static void applyWindToPlayer(
            Player player,
            float shelter
    ) {
        boolean hasNetheriteBoots =
                isNetheriteBoots(
                        player.getItemBySlot(
                                EquipmentSlot.FEET
                        )
                );

        boolean hasFullNetherite =
                hasFullArmor(player)
                        && isFullNetherite(player);

        if (
                hasNetheriteBoots
                        && hasFullNetherite
        ) {
            return;
        }

        Vec3 windVec =
                getCurrentWindVec();

        float windStrength =
                getWindStrength();

        double windMultiplier =
                player.isShiftKeyDown()
                        ? 0.015
                        : 0.05;

        windMultiplier *=
                1.0
                        - shelter;

        Vec3 windForce =
                windVec
                        .normalize()
                        .scale(
                                windMultiplier
                                        * Math.pow(
                                        windStrength,
                                        1.2
                                )
                        );

        player.push(
                windForce.x,
                0,
                windForce.z
        );

        player.hasImpulse =
                true;
    }

    private static void handleGlassBreaking(
            ServerLevel level
    ) {

        if (!StormConfig.ENABLE_GLASS_BREAKING.get()) {
            return;
        }

        glassBreakingTimer++;

        int breakingInterval =
                currentPhase == SandstormPhase.PHASE_5
                        ? 60
                        : 100;

        if (glassBreakingTimer < breakingInterval) {
            return;
        }

        glassBreakingTimer = 0;

        for (ServerPlayer player : level.players()) {

            if (!isInStormBiome(player)) {
                continue;
            }

            BlockPos playerPos =
                    player.blockPosition();

            int radius = 8;

            for (
                    int x = -radius;
                    x <= radius;
                    x++
            ) {

                for (int y = -3; y <= 3; y++) {

                    for (
                            int z = -radius;
                            z <= radius;
                            z++
                    ) {

                        if (
                                level.random.nextFloat()
                                        > 0.02f
                        ) {
                            continue;
                        }

                        BlockPos pos =
                                playerPos.offset(
                                        x,
                                        y,
                                        z
                                );

                        BlockState state =
                                level.getBlockState(pos);

                        if (!isGlassBlock(state)) {
                            continue;
                        }

                        if (
                                level.canSeeSky(pos)
                                        || level.getBrightness(
                                        net.minecraft.world.level.LightLayer.SKY,
                                        pos
                                ) > 10
                        ) {

                            level.destroyBlock(
                                    pos,
                                    true
                            );

                            level.playSound(
                                    null,
                                    pos,
                                    net.minecraft.sounds.SoundEvents.GLASS_BREAK,
                                    net.minecraft.sounds.SoundSource.BLOCKS,
                                    1.0f,
                                    1.0f
                            );
                        }
                    }
                }
            }
        }
    }

    private static boolean isGlassBlock(
            BlockState state
    ) {

        net.minecraft.world.level.block.Block block =
                state.getBlock();

        return block == net.minecraft.world.level.block.Blocks.GLASS
                || block == net.minecraft.world.level.block.Blocks.WHITE_STAINED_GLASS
                || block == net.minecraft.world.level.block.Blocks.ORANGE_STAINED_GLASS
                || block == net.minecraft.world.level.block.Blocks.MAGENTA_STAINED_GLASS
                || block == net.minecraft.world.level.block.Blocks.LIGHT_BLUE_STAINED_GLASS
                || block == net.minecraft.world.level.block.Blocks.YELLOW_STAINED_GLASS
                || block == net.minecraft.world.level.block.Blocks.LIME_STAINED_GLASS
                || block == net.minecraft.world.level.block.Blocks.PINK_STAINED_GLASS
                || block == net.minecraft.world.level.block.Blocks.GRAY_STAINED_GLASS
                || block == net.minecraft.world.level.block.Blocks.LIGHT_GRAY_STAINED_GLASS
                || block == net.minecraft.world.level.block.Blocks.CYAN_STAINED_GLASS
                || block == net.minecraft.world.level.block.Blocks.PURPLE_STAINED_GLASS
                || block == net.minecraft.world.level.block.Blocks.BLUE_STAINED_GLASS
                || block == net.minecraft.world.level.block.Blocks.BROWN_STAINED_GLASS
                || block == net.minecraft.world.level.block.Blocks.GREEN_STAINED_GLASS
                || block == net.minecraft.world.level.block.Blocks.RED_STAINED_GLASS
                || block == net.minecraft.world.level.block.Blocks.BLACK_STAINED_GLASS
                || block == net.minecraft.world.level.block.Blocks.GLASS_PANE
                || block.toString()
                .toLowerCase()
                .contains("glass");
    }

    private static boolean shouldApplyWindToEntity(
            Entity entity
    ) {
        if (entity instanceof ItemEntity) {
            return StormConfig.ENABLE_ITEM_WIND.get();
        }

        if (entity instanceof Projectile) {
            return StormConfig.ENABLE_PROJECTILE_WIND.get();
        }

        if (entity instanceof LivingEntity) {
            return StormConfig.ENABLE_MOB_WIND.get();
        }

        return false;
    }

    private static void applyWindToEntity(
            Entity entity,
            ServerLevel level
    ) {
        float exposure =
                getEntityWindExposure(
                        entity,
                        level
                );

        if (exposure <= 0.01f) {
            return;
        }

        Vec3 wind =
                getCurrentWindVec();

        if (wind.lengthSqr() < 0.000001) {
            return;
        }

        Vec3 direction =
                wind.normalize();

        double phaseStrength =
                Math.pow(
                        Math.max(
                                0.0,
                                getWindStrength()
                        ),
                        1.08
                );

        if (entity instanceof ItemEntity item) {
            applyItemWind(
                    item,
                    direction,
                    phaseStrength,
                    exposure
            );

            return;
        }

        if (entity instanceof Projectile projectile) {
            applyProjectileWind(
                    projectile,
                    direction,
                    phaseStrength,
                    exposure
            );

            return;
        }

        if (entity instanceof LivingEntity livingEntity) {
            applyMobWind(
                    livingEntity,
                    direction,
                    phaseStrength,
                    exposure
            );
        }
    }

    private static void applyItemWind(
            ItemEntity item,
            Vec3 direction,
            double phaseStrength,
            float exposure
    ) {
        double multiplier =
                0.185
                        * StormConfig
                        .ITEM_WIND_MULTIPLIER
                        .get()
                        * exposure;

        Vec3 force =
                direction.scale(
                        multiplier
                                * phaseStrength
                );

        Vec3 movement =
                item.getDeltaMovement();

        double lift =
                0.0;

        int phase =
                currentPhase.ordinal()
                        + 1;

        if (
                item.onGround()
                        && phase >= 3
        ) {
            lift =
                    0.011
                            * (
                            phase - 2
                    )
                            * exposure
                            * StormConfig
                            .ITEM_WIND_MULTIPLIER
                            .get();
        }

        double horizontalSpeed =
                Math.sqrt(
                        movement.x * movement.x
                                + movement.z * movement.z
                );

        double damping =
                horizontalSpeed > 1.25
                        ? 0.78
                        : 1.0;

        item.setDeltaMovement(
                movement.x * damping
                        + force.x,
                movement.y
                        + lift,
                movement.z * damping
                        + force.z
        );

        item.hasImpulse =
                true;
    }

    private static void applyProjectileWind(
            Projectile projectile,
            Vec3 direction,
            double phaseStrength,
            float exposure
    ) {
        Vec3 movement =
                projectile.getDeltaMovement();

        double projectileSpeed =
                movement.length();

        double typeMultiplier =
                projectile instanceof AbstractArrow
                        ? 0.028
                        : 0.044;

        double speedResistance =
                1.0
                        / Math.max(
                        1.0,
                        projectileSpeed * 1.75
                );

        double multiplier =
                typeMultiplier
                        * speedResistance
                        * StormConfig
                        .PROJECTILE_WIND_MULTIPLIER
                        .get()
                        * exposure;

        Vec3 force =
                direction.scale(
                        multiplier
                                * phaseStrength
                );

        projectile.setDeltaMovement(
                movement.add(
                        force.x,
                        0.0,
                        force.z
                )
        );

        projectile.hasImpulse =
                true;
    }

    private static void applyMobWind(
            LivingEntity entity,
            Vec3 direction,
            double phaseStrength,
            float exposure
    ) {
        if (
                entity.isPassenger()
                        || entity.isSpectator()
        ) {
            return;
        }

        double width =
                Math.max(
                        0.25,
                        entity.getBbWidth()
                );

        double height =
                Math.max(
                        0.35,
                        entity.getBbHeight()
                );

        double massEstimate =
                Math.max(
                        0.45,
                        width
                                * height
                );

        double sizeResistance =
                1.0
                        / Math.sqrt(
                        massEstimate
                );

        sizeResistance =
                Math.max(
                        0.22,
                        Math.min(
                                1.65,
                                sizeResistance
                        )
                );

        double movementMultiplier =
                entity.onGround()
                        ? 1.35
                        : 1.55;

        double multiplier =
                0.125
                        * sizeResistance
                        * movementMultiplier
                        * StormConfig
                        .MOB_WIND_MULTIPLIER
                        .get()
                        * exposure;

        Vec3 force =
                direction.scale(
                        multiplier
                                * phaseStrength
                );

        Vec3 movement =
                entity.getDeltaMovement();

        double lift =
                0.0;

        if (
                currentPhase.ordinal()
                        >= SandstormPhase.PHASE_4.ordinal()
                        && entity.getBbWidth() < 1.25f
        ) {
            if (entity.onGround()) {
                lift =
                        0.0035
                                * (
                                currentPhase.ordinal()
                                        - SandstormPhase.PHASE_3.ordinal()
                        )
                                * exposure;
            } else {
                lift =
                        0.0065
                                * exposure;
            }
        }

        entity.setDeltaMovement(
                movement.x
                        + force.x,
                movement.y
                        + lift,
                movement.z
                        + force.z
        );

        entity.hasImpulse =
                true;
    }

    private static float getEntityWindExposure(
            Entity entity,
            ServerLevel level
    ) {
        double sampleY =
                entity.getY()
                        + entity.getBbHeight()
                        * 0.55;

        BlockPos center =
                BlockPos.containing(
                        entity.getX(),
                        sampleY,
                        entity.getZ()
                );

        if (level.canSeeSky(center)) {
            return 1f;
        }

        Vec3 wind =
                getCurrentWindVec();

        if (wind.lengthSqr() < 0.000001) {
            return 0f;
        }

        Vec3 direction =
                wind.normalize();

        int exposedSamples =
                0;

        int totalSamples =
                4;

        for (
                int i = 1;
                i <= totalSamples;
                i++
        ) {
            double distance =
                    i * 1.5;

            BlockPos sample =
                    BlockPos.containing(
                            entity.getX()
                                    - direction.x
                                    * distance,
                            sampleY,
                            entity.getZ()
                                    - direction.z
                                    * distance
                    );

            if (level.canSeeSky(sample)) {
                exposedSamples++;
            }
        }

        if (exposedSamples == 0) {
            return 0f;
        }

        return Math.max(
                0.18f,
                exposedSamples
                        / (float) totalSamples
        );
    }

    private static boolean checkCreateArmorProtection(
            Player player
    ) {

        if (
                !StormConfig
                        .ENABLE_CREATE_INTEGRATION
                        .get()
        ) {
            return false;
        }

        ItemStack helmet =
                player.getItemBySlot(
                        EquipmentSlot.HEAD
                );

        ItemStack chestplate =
                player.getItemBySlot(
                        EquipmentSlot.CHEST
                );

        boolean hasCreateHelmet =
                isCreateArmorPiece(helmet);

        boolean hasCreateChestplate =
                isCreateArmorPiece(chestplate)
                        && hasAirTank(chestplate);

        if (
                hasCreateHelmet
                        && hasCreateChestplate
                        && isFullyCharged(chestplate)
        ) {

            int airConsumption =
                    currentPhase.getAirConsumption();

            if (
                    airConsumption > 0
                            && player.tickCount % 20 == 0
            ) {
                consumeAir(
                        chestplate,
                        airConsumption
                );
            }

            return true;
        }

        return false;
    }

    private static void applyStormEffects(
            Player player,
            ServerLevel level
    ) {

        if (player.tickCount % 20 != 0) {
            return;
        }

        if (
                StormConfig
                        .IGNORE_ARMOR_FOR_EFFECTS
                        .get()
                        || !hasFullArmor(player)
        ) {

            if (currentPhase.hasFatigue()) {

                player.addEffect(
                        new MobEffectInstance(
                                MobEffects.DIG_SLOWDOWN,
                                60,
                                0,
                                false,
                                false
                        )
                );
            }

            if (currentPhase.hasHunger()) {

                player.addEffect(
                        new MobEffectInstance(
                                MobEffects.HUNGER,
                                60,
                                0,
                                false,
                                false
                        )
                );
            }

            if (currentPhase.hasSlowness()) {

                player.addEffect(
                        new MobEffectInstance(
                                MobEffects.MOVEMENT_SLOWDOWN,
                                60,
                                0,
                                false,
                                false
                        )
                );
            }

            if (currentPhase.hasWeakness()) {

                player.addEffect(
                        new MobEffectInstance(
                                MobEffects.WEAKNESS,
                                60,
                                0,
                                false,
                                false
                        )
                );
            }
        }
    }

    private static void applyDamage(
            LivingEntity entity,
            ServerLevel level
    ) {

        if (
                !StormConfig
                        .ENABLE_STORM_DAMAGE
                        .get()
        ) {
            return;
        }

        boolean isPlayer =
                entity instanceof Player;

        Player player =
                isPlayer
                        ? (Player) entity
                        : null;

        boolean hasFullArmor =
                isPlayer
                        && hasFullArmor(player);

        boolean hasPartialArmor =
                isPlayer
                        && hasPartialArmor(player);

        boolean hasAnyArmor =
                hasFullArmor
                        || hasPartialArmor;

        int playerDamageInterval =
                StormConfig.getPlayerDamageInterval(
                        currentPhase.ordinal() + 1
                );

        int armorDamageInterval =
                StormConfig.getArmorDamageInterval(
                        currentPhase.ordinal() + 1
                );

        int playerDamage =
                StormConfig.getPlayerDamage(
                        currentPhase.ordinal() + 1
                );

        int armorDamage =
                StormConfig.getArmorDamage(
                        currentPhase.ordinal() + 1
                );

        if (
                hasAnyArmor
                        && armorDamage > 0
                        && entity.tickCount
                        % armorDamageInterval
                        == 0
        ) {

            damageArmor(
                    entity,
                    armorDamage
            );
        }

        if (
                playerDamage > 0
                        && entity.tickCount
                        % playerDamageInterval
                        == 0
        ) {

            if (hasFullArmor) {
                return;
            }

            entity.hurt(
                    level.damageSources().generic(),
                    playerDamage
            );
        }
    }

    private static void applyWindEffects(
            LivingEntity entity
    ) {

        if (entity instanceof Player player) {

            boolean hasNetheriteBoots =
                    isNetheriteBoots(
                            player.getItemBySlot(
                                    EquipmentSlot.FEET
                            )
                    );

            boolean hasFullNetherite =
                    hasFullArmor(player)
                            && isFullNetherite(player);

            if (
                    hasNetheriteBoots
                            && hasFullNetherite
            ) {
                return;
            }
        }

        Vec3 wind =
                getCurrentWindVec();

        double speed =
                0.5
                        * Math.pow(
                        currentPhase.getWindStrength(),
                        1.3
                );

        if (
                entity instanceof Player player
                        && player.isShiftKeyDown()
        ) {
            speed *= 0.3;
        }

        entity.setDeltaMovement(
                entity.getDeltaMovement().add(
                        wind.normalize().scale(speed)
                )
        );
    }

    private static void handleVisualGust(
            ServerLevel level
    ) {
        visualGustTimer--;

        if (visualGustTimer > 0) {
            return;
        }

        int phase =
                currentPhase.ordinal() + 1;

        float phaseT =
                (phase - 1f) / 4f;

        float strength =
                Math.min(
                        1f,
                        0.34f
                                + random.nextFloat() * 0.46f
                                + phaseT * 0.20f
                );

        int duration =
                10
                        + random.nextInt(
                        10 + phase * 5
                );

        long seed =
                level.random.nextLong();

        PacketHandler.sendToAll(
                new StormVisualPulsePacket(
                        strength,
                        duration,
                        seed
                )
        );

        int minDelay =
                Math.max(
                        24,
                        78 - phase * 8
                );

        int randomDelay =
                Math.max(
                        20,
                        90 - phase * 10
                );

        visualGustTimer =
                minDelay
                        + random.nextInt(
                        randomDelay
                );
    }

    private static void handleLightning(
            LivingEntity entity,
            ServerLevel level
    ) {

        if (lightningCooldown > 0) {
            return;
        }


        int lightningChance =
                switch (currentPhase) {

                    case PHASE_4 -> 60;

                    case PHASE_5 -> 30;

                    default -> 200;
                };

        if (
                level.random.nextInt(
                        lightningChance
                ) != 0
        ) {
            return;
        }

        BlockPos entityPos =
                entity.blockPosition();

        BlockPos strikePos =
                findSafeLightningPos(
                        level,
                        entityPos
                );

        if (strikePos == null) {
            return;
        }

        LightningBolt bolt =
                EntityType.LIGHTNING_BOLT.create(level);

        if (bolt == null) {
            return;
        }

        bolt.moveTo(
                strikePos.getX(),
                strikePos.getY(),
                strikePos.getZ()
        );

        level.addFreshEntity(bolt);

        lightningCooldown =
                currentPhase == SandstormPhase.PHASE_5
                        ? 160 + level.random.nextInt(101)
                        : 240 + level.random.nextInt(161);

        Vec3 strikeVec =
                Vec3.atCenterOf(strikePos);

        for (
                ServerPlayer serverPlayer :
                level.players()
        ) {

            double distance =
                    serverPlayer.position()
                            .distanceTo(
                                    strikeVec
                            );

            if (distance > 50) {
                continue;
            }

            float baseIntensity =
                    currentPhase
                            == SandstormPhase.PHASE_5
                            ? 4.0f
                            : 2.5f;

            float shakeIntensity =
                    (float) Math.max(
                            0.2f,
                            baseIntensity
                                    - distance / 12.0f
                    );

            int shakeDuration =
                    (int) Math.max(
                            8,
                            25 - distance / 2.0f
                    );

            PacketHandler.sendToClient(
                    serverPlayer,
                    new LightningShakePacket(
                            shakeIntensity,
                            shakeDuration
                    )
            );

            PacketHandler.sendToClient(
                    serverPlayer,
                    new LightningFlashPacket(80)
            );
        }
    }

    private static BlockPos findSafeLightningPos(
            ServerLevel level,
            BlockPos entityPos
    ) {

        for (int attempts = 0; attempts < 10; attempts++) {

            BlockPos testPos =
                    entityPos.offset(
                            level.random.nextInt(30) - 15,
                            0,
                            level.random.nextInt(30) - 15
                    );

            if (level.canSeeSky(testPos)) {
                return testPos;
            }
        }

        return null;
    }

    private static boolean hasFullArmor(
            Player player
    ) {

        return !player
                .getItemBySlot(
                        EquipmentSlot.HEAD
                )
                .isEmpty()

                && !player
                .getItemBySlot(
                        EquipmentSlot.CHEST
                )
                .isEmpty()

                && !player
                .getItemBySlot(
                        EquipmentSlot.LEGS
                )
                .isEmpty()

                && !player
                .getItemBySlot(
                        EquipmentSlot.FEET
                )
                .isEmpty();
    }

    private static boolean hasPartialArmor(
            Player player
    ) {

        return !player
                .getItemBySlot(
                        EquipmentSlot.HEAD
                )
                .isEmpty()

                || !player
                .getItemBySlot(
                        EquipmentSlot.CHEST
                )
                .isEmpty()

                || !player
                .getItemBySlot(
                        EquipmentSlot.LEGS
                )
                .isEmpty()

                || !player
                .getItemBySlot(
                        EquipmentSlot.FEET
                )
                .isEmpty();
    }

    private static boolean isFullNetherite(
            Player player
    ) {

        return player
                .getItemBySlot(
                        EquipmentSlot.HEAD
                )
                .getItem()
                .toString()
                .contains("netherite")

                && player
                .getItemBySlot(
                        EquipmentSlot.CHEST
                )
                .getItem()
                .toString()
                .contains("netherite")

                && player
                .getItemBySlot(
                        EquipmentSlot.LEGS
                )
                .getItem()
                .toString()
                .contains("netherite")

                && player
                .getItemBySlot(
                        EquipmentSlot.FEET
                )
                .getItem()
                .toString()
                .contains("netherite");
    }

    private static boolean isCreateArmorPiece(
            ItemStack stack
    ) {

        if (stack.isEmpty()) {
            return false;
        }

        String registryName;

        try {

            registryName =
                    net.minecraft.core.registries
                            .BuiltInRegistries
                            .ITEM
                            .getKey(stack.getItem())
                            .toString()
                            .toLowerCase();

        } catch (Exception e) {

            registryName =
                    stack.getItem()
                            .toString()
                            .toLowerCase();
        }

        return (
                registryName.contains("create")
                        && registryName.contains("diving")
        )
                || registryName.contains(
                "copper_diving"
        )
                || registryName.contains(
                "netherite_diving"
        )
                || registryName.contains(
                "copperbacktank"
        )
                || registryName.contains(
                "netheritebacktank"
        );
    }

    private static boolean hasAirTank(
            ItemStack chestplate
    ) {
        return false;
    }

    private static boolean isFullyCharged(
            ItemStack chestplate
    ) {

        return false;
    }

    private static void consumeAir(
            ItemStack chestplate,
            int amount
    ) {
    }

    private static boolean isNetheriteBoots(
            ItemStack boots
    ) {

        if (boots.isEmpty()) {
            return false;
        }

        String registryName;

        try {

            registryName =
                    net.minecraft.core.registries
                            .BuiltInRegistries
                            .ITEM
                            .getKey(boots.getItem())
                            .toString()
                            .toLowerCase();

        } catch (Exception e) {

            registryName =
                    boots.getItem()
                            .toString()
                            .toLowerCase();
        }

        return registryName.equals(
                "minecraft:netherite_boots"
        )
                || (
                registryName.contains("create")
                        && registryName.contains("netherite")
                        && registryName.contains("diving")
        );
    }

    private static void handleAutoTrigger(
            ServerLevel level
    ) {

        autoTriggerTimer++;

        int intervalTicks =
                StormConfig.AUTO_TRIGGER_INTERVAL.get()
                        * 1200;

        if (autoTriggerTimer < intervalTicks) {
            return;
        }

        autoTriggerTimer = 0;

        if (isActive()) {
            return;
        }

        boolean hasPlayersInDesert =
                level.players()
                        .stream()
                        .anyMatch(
                                player ->
                                        SandstormUtils
                                                .getDesertProximity(
                                                        player
                                                )
                                                > 0.1f
                        );

        if (!hasPlayersInDesert) {
            return;
        }

        boolean raining =
                level.isRaining()
                        || level.isThundering();

        if (raining) {

            int phaseIndex =
                    Math.min(
                            StormConfig
                                    .RAIN_TRIGGER_PHASE
                                    .get(),

                            StormConfig
                                    .MAX_STORM_PHASE
                                    .get()
                    );

            phaseIndex =
                    Math.max(
                            1,
                            phaseIndex
                    );

            beginAutoStorm(
                    level,
                    SandstormPhase.values()[
                            phaseIndex - 1
                            ]
            );

        } else if (random.nextBoolean()) {

            int phaseIndex =
                    Math.max(
                            1,
                            StormConfig
                                    .RAIN_TRIGGER_PHASE
                                    .get()
                                    - 1
                    );

            phaseIndex =
                    Math.min(
                            phaseIndex,
                            StormConfig
                                    .MAX_STORM_PHASE
                                    .get()
                    );

            beginAutoStorm(
                    level,
                    SandstormPhase.values()[
                            phaseIndex - 1
                            ]
            );
        }
    }

    private static void beginAutoStorm(
            ServerLevel level,
            SandstormPhase phase
    ) {
        if (
                !StormConfig
                        .ENABLE_PRE_STORM_WARNING
                        .get()
        ) {
            start(phase);
            return;
        }

        warningPhase =
                phase;

        warningAngle =
                random.nextFloat()
                        * 360f;

        warningTicks =
                StormConfig
                        .PRE_STORM_WARNING_SECONDS
                        .get()
                        * 20;

        warningDimension =
                level.dimension();

        PacketHandler.sendToAll(
                new StormWarningPacket(
                        warningPhase,
                        warningAngle,
                        warningTicks
                )
        );
    }

    private static void tickWarning(
            ServerLevel level
    ) {
        if (
                warningDimension == null
                        || !warningDimension.equals(
                                level.dimension()
                        )
        ) {
            return;
        }

        warningTicks--;

        if (warningTicks <= 0) {
            startPreparedStorm();
        }
    }

    private static void damageArmor(
            LivingEntity entity,
            int amount
    ) {

        List<EquipmentSlot> armorSlots =
                Arrays.asList(
                        EquipmentSlot.HEAD,
                        EquipmentSlot.CHEST,
                        EquipmentSlot.LEGS,
                        EquipmentSlot.FEET
                );

        List<EquipmentSlot> filledSlots =
                armorSlots
                        .stream()
                        .filter(
                                slot ->
                                        !entity
                                                .getItemBySlot(slot)
                                                .isEmpty()
                        )
                        .collect(
                                Collectors.toList()
                        );

        if (filledSlots.isEmpty()) {
            return;
        }

        EquipmentSlot slot =
                filledSlots.get(
                        random.nextInt(
                                filledSlots.size()
                        )
                );

        ItemStack stack =
                entity.getItemBySlot(slot);

        if (!stack.isEmpty()) {

            stack.hurtAndBreak(
                    amount,
                    entity,
                    slot
            );
        }
    }

    private static float wrapDegrees(
            float angle
    ) {

        angle %= 360f;

        if (angle >= 180f) {
            angle -= 360f;
        }

        if (angle < -180f) {
            angle += 360f;
        }

        return angle;
    }

    private static int randomDuration(
            SandstormPhase phase
    ) {

        return random.nextInt(
                phase.getMaxDuration()
                        - phase.getMinDuration()
                        + 1
        ) + phase.getMinDuration();
    }

    public static int getTickCounter() {
        return tickCounter;
    }

    public static void setTickCounter(
            int tickCounter
    ) {
        SandstormManager.tickCounter =
                tickCounter;
    }
}