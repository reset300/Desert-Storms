package com.BreadRes.DesertStorms.client.render;

import com.BreadRes.DesertStorms.DesertStorms;
import com.BreadRes.DesertStorms.client.ClientStormSettings;
import com.BreadRes.DesertStorms.client.StormAtmosphereController;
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
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(
        modid = DesertStorms.MODID,
        value = Dist.CLIENT,
        bus = EventBusSubscriber.Bus.GAME
)
public final class StormDebrisRenderer {

    private static final Minecraft MC =
            Minecraft.getInstance();

    private static final int POOL_SIZE =
            96;

    private static final Debris[] POOL =
            new Debris[POOL_SIZE];

    static {
        for (int i = 0; i < POOL.length; i++) {
            POOL[i] =
                    new Debris();
        }
    }

    private StormDebrisRenderer() {
    }

    @SubscribeEvent
    public static void onClientTick(
            ClientTickEvent.Post event
    ) {
        LocalPlayer player =
                MC.player;

        ClientLevel level =
                MC.level;

        if (
                player == null
                        || level == null
                        || MC.isPaused()
        ) {
            return;
        }

        float visualStrength =
                StormVisualTransition.getStrength();

        float exposure =
                StormExposureTracker.getExposure();

        float proximity =
                SandstormUtils.getDesertProximity(
                        player
                );

        ClientStormSettings.Data settings =
                ClientStormSettings.get();

        if (
                !settings.debris
                        || ClientStormSettings.getDebrisMaxObjects() <= 0
                        || visualStrength <= 0.025f
                        || exposure <= 0.06f
                        || proximity <= 0.06f
        ) {
            clear();
            return;
        }

        int phase =
                SandstormManager
                        .getPhase()
                        .ordinal()
                        + 1;

        float phaseT =
                (phase - 1f)
                        / 4f;

        Vec3 wind =
                normalizedWind();

        tickActive(
                level,
                player,
                wind,
                phaseT
        );

        int maxObjects =
                ClientStormSettings.getDebrisMaxObjects();

        float gust =
                StormAtmosphereController.getGust();

        float intensity =
                Mth.clamp(
                        proximity
                                * exposure
                                * visualStrength
                                * (
                                0.42f
                                        + phaseT * 0.88f
                                        + gust * 0.38f
                        ),
                        0f,
                        1f
                );

        int desired =
                Math.min(
                        maxObjects,
                        Math.round(
                                maxObjects
                                        * intensity
                        )
                );

        int active =
                countActive();

        if (active >= desired) {
            return;
        }

        int spawnBudget =
                Math.min(
                        desired - active,
                        phase >= 5
                                ? 3
                                : phase >= 4
                                ? 2
                                : 1
                );

        for (int i = 0; i < spawnBudget; i++) {
            spawn(
                    level,
                    player,
                    wind,
                    phase,
                    phaseT,
                    gust
            );
        }
    }

    @SubscribeEvent
    public static void onRenderLevel(
            RenderLevelStageEvent event
    ) {
        if (
                event.getStage()
                        != RenderLevelStageEvent.Stage.AFTER_TRIPWIRE_BLOCKS
        ) {
            return;
        }

        ShaderInstance shader =
                StormShaderRegistry.getStormDebrisShader();

        if (
                shader == null
                        || MC.player == null
                        || MC.level == null
                        || countActive() == 0
        ) {
            return;
        }

        Vec3 camera =
                event.getCamera().getPosition();

        float partial =
                event
                        .getPartialTick()
                        .getGameTimeDeltaPartialTick(
                                false
                        );

        BufferBuilder builder =
                Tesselator
                        .getInstance()
                        .begin(
                                VertexFormat.Mode.QUADS,
                                DefaultVertexFormat.POSITION_COLOR
                        );

        int rendered =
                0;

        for (Debris debris : POOL) {
            if (!debris.active) {
                continue;
            }

            double x =
                    Mth.lerp(
                            partial,
                            debris.prevX,
                            debris.x
                    )
                            - camera.x;

            double y =
                    Mth.lerp(
                            partial,
                            debris.prevY,
                            debris.y
                    )
                            - camera.y;

            double z =
                    Mth.lerp(
                            partial,
                            debris.prevZ,
                            debris.z
                    )
                            - camera.z;

            float pitch =
                    Mth.lerp(
                            partial,
                            debris.prevPitch,
                            debris.pitch
                    );

            float yaw =
                    Mth.lerp(
                            partial,
                            debris.prevYaw,
                            debris.yaw
                    );

            float roll =
                    Mth.lerp(
                            partial,
                            debris.prevRoll,
                            debris.roll
                    );

            emitModel(
                    builder,
                    debris,
                    x,
                    y,
                    z,
                    pitch,
                    yaw,
                    roll
            );

            rendered++;
        }

        if (rendered == 0) {
            return;
        }

        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        RenderSystem.disableCull();
        RenderSystem.setShader(
                () -> shader
        );

        BufferUploader.drawWithShader(
                builder.buildOrThrow()
        );

        RenderSystem.enableCull();
    }

    @SubscribeEvent
    public static void onLogout(
            ClientPlayerNetworkEvent.LoggingOut event
    ) {
        clear();
    }

    private static void tickActive(
            ClientLevel level,
            LocalPlayer player,
            Vec3 wind,
            float phaseT
    ) {
        for (Debris debris : POOL) {
            if (!debris.active) {
                continue;
            }

            debris.prevX =
                    debris.x;

            debris.prevY =
                    debris.y;

            debris.prevZ =
                    debris.z;

            debris.prevPitch =
                    debris.pitch;

            debris.prevYaw =
                    debris.yaw;

            debris.prevRoll =
                    debris.roll;

            debris.age++;

            if (
                    debris.age >= debris.life
                            || player.distanceToSqr(
                                    debris.x,
                                    debris.y,
                                    debris.z
                            ) > 2304.0
            ) {
                debris.active = false;
                continue;
            }

            double acceleration =
                    0.0055
                            + phaseT * 0.0085;

            debris.vx =
                    debris.vx
                            * debris.drag
                            + wind.x
                            * acceleration;

            debris.vz =
                    debris.vz
                            * debris.drag
                            + wind.z
                            * acceleration;

            debris.vy =
                    debris.vy
                            * 0.986
                            - debris.gravity;

            debris.x +=
                    debris.vx;

            debris.y +=
                    debris.vy;

            debris.z +=
                    debris.vz;

            debris.pitch +=
                    debris.spinPitch;

            debris.yaw +=
                    debris.spinYaw;

            debris.roll +=
                    debris.spinRoll;

            int groundY =
                    level.getHeight(
                            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                            Mth.floor(
                                    debris.x
                            ),
                            Mth.floor(
                                    debris.z
                            )
                    );

            double floor =
                    groundY
                            + 0.08;

            if (
                    debris.kind == Kind.TUMBLEWEED
                            && debris.y <= floor + 0.42
            ) {
                debris.y =
                        floor + 0.42;

                debris.vy =
                        0.018
                                + level.random.nextDouble()
                                * 0.032;

                debris.vx +=
                        wind.x * 0.035;

                debris.vz +=
                        wind.z * 0.035;

                continue;
            }

            if (debris.y <= floor) {
                debris.active =
                        false;
            }
        }
    }

    private static void spawn(
            ClientLevel level,
            LocalPlayer player,
            Vec3 wind,
            int phase,
            float phaseT,
            float gust
    ) {
        Debris debris =
                findFree();

        if (debris == null) {
            return;
        }

        Vec3 tangent =
                new Vec3(
                        -wind.z,
                        0,
                        wind.x
                );

        double forward =
                14.0
                        + level.random.nextDouble()
                        * 18.0;

        double side =
                (
                        level.random.nextDouble()
                                - 0.5
                ) * 28.0;

        double x =
                player.getX()
                        - wind.x * forward
                        + tangent.x * side;

        double z =
                player.getZ()
                        - wind.z * forward
                        + tangent.z * side;

        int surfaceY =
                level.getHeight(
                        Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        Mth.floor(x),
                        Mth.floor(z)
                );

        Kind kind =
                pickKind(
                        level,
                        phase
                );

        double y;

        if (kind == Kind.TUMBLEWEED) {
            y =
                    surfaceY
                            + 0.48;
        } else {
            double minY =
                    Math.max(
                            surfaceY + 0.35,
                            player.getY()
                                    - 1.6
                    );

            double maxY =
                    Math.max(
                            minY + 0.5,
                            player.getEyeY()
                                    + 4.8
                    );

            y =
                    minY
                            + level.random.nextDouble()
                            * (
                            maxY - minY
                    );
        }

        double speed =
                0.18
                        + phaseT * 0.26
                        + gust * 0.18
                        + level.random.nextDouble()
                        * 0.13;

        double cross =
                (
                        level.random.nextDouble()
                                - 0.5
                ) * 0.08;

        debris.active =
                true;

        debris.kind =
                kind;

        debris.x =
                x;

        debris.y =
                y;

        debris.z =
                z;

        debris.prevX =
                x;

        debris.prevY =
                y;

        debris.prevZ =
                z;

        debris.vx =
                wind.x * speed
                        + tangent.x * cross;

        debris.vz =
                wind.z * speed
                        + tangent.z * cross;

        debris.vy =
                kind == Kind.TUMBLEWEED
                        ? 0.02
                        + level.random.nextDouble()
                        * 0.025
                        : -0.008
                        + level.random.nextDouble()
                        * 0.075;

        debris.pitch =
                level.random.nextFloat()
                        * 6.2831855f;

        debris.yaw =
                level.random.nextFloat()
                        * 6.2831855f;

        debris.roll =
                level.random.nextFloat()
                        * 6.2831855f;

        debris.prevPitch =
                debris.pitch;

        debris.prevYaw =
                debris.yaw;

        debris.prevRoll =
                debris.roll;

        float spinBase =
                kind == Kind.TUMBLEWEED
                        ? 0.12f
                        : 0.045f
                        + level.random.nextFloat()
                        * 0.10f;

        debris.spinPitch =
                signed(
                        level,
                        spinBase
                                * (
                                0.55f
                                        + level.random.nextFloat()
                        )
                );

        debris.spinYaw =
                signed(
                        level,
                        spinBase
                                * (
                                0.45f
                                        + level.random.nextFloat()
                        )
                );

        debris.spinRoll =
                signed(
                        level,
                        spinBase
                                * (
                                0.70f
                                        + level.random.nextFloat()
                        )
                );

        debris.scale =
                baseScale(
                        kind
                )
                        * (
                        0.72f
                                + level.random.nextFloat()
                                * 0.58f
                );

        debris.life =
                90
                        + level.random.nextInt(
                        110
                );

        debris.age =
                0;

        debris.drag =
                switch (kind) {
                    case GRAVEL, SANDSTONE_CHUNK -> 0.970;
                    case TUMBLEWEED -> 0.988;
                    default -> 0.982;
                };

        debris.gravity =
                switch (kind) {
                    case GRAVEL -> 0.0115;
                    case SANDSTONE_CHUNK -> 0.0090;
                    case LEAF_CLUMP -> 0.0014;
                    case TUMBLEWEED -> 0.0010;
                    default -> 0.0022;
                };
    }

    private static Kind pickKind(
            ClientLevel level,
            int phase
    ) {
        float roll =
                level.random.nextFloat();

        if (
                phase >= 3
                        && roll < 0.055f
        ) {
            return Kind.TUMBLEWEED;
        }

        if (roll < 0.28f) {
            return Kind.STICK;
        }

        if (roll < 0.48f) {
            return Kind.DRY_BRANCH;
        }

        if (roll < 0.67f) {
            return Kind.LEAF_CLUMP;
        }

        if (roll < 0.84f) {
            return Kind.GRAVEL;
        }

        return Kind.SANDSTONE_CHUNK;
    }

    private static void emitModel(
            BufferBuilder builder,
            Debris debris,
            double x,
            double y,
            double z,
            float pitch,
            float yaw,
            float roll
    ) {
        switch (debris.kind) {
            case STICK ->
                    emitCuboid(
                            builder,
                            x,
                            y,
                            z,
                            0f,
                            0f,
                            0f,
                            0.78f,
                            0.065f,
                            0.065f,
                            0f,
                            0f,
                            0f,
                            debris.scale,
                            pitch,
                            yaw,
                            roll,
                            116,
                            72,
                            34
                    );

            case DRY_BRANCH -> {
                emitCuboid(
                        builder,
                        x,
                        y,
                        z,
                        0f,
                        0f,
                        0f,
                        0.92f,
                        0.075f,
                        0.075f,
                        0f,
                        0f,
                        0f,
                        debris.scale,
                        pitch,
                        yaw,
                        roll,
                        104,
                        64,
                        30
                );

                emitCuboid(
                        builder,
                        x,
                        y,
                        z,
                        0.17f,
                        0.13f,
                        0f,
                        0.42f,
                        0.05f,
                        0.05f,
                        0f,
                        0f,
                        0.72f,
                        debris.scale,
                        pitch,
                        yaw,
                        roll,
                        122,
                        77,
                        35
                );
            }

            case LEAF_CLUMP -> {
                emitCuboid(
                        builder,
                        x,
                        y,
                        z,
                        0f,
                        0f,
                        0f,
                        0.46f,
                        0.055f,
                        0.27f,
                        0.25f,
                        0.15f,
                        0.45f,
                        debris.scale,
                        pitch,
                        yaw,
                        roll,
                        91,
                        77,
                        48
                );

                emitCuboid(
                        builder,
                        x,
                        y,
                        z,
                        0.04f,
                        0.02f,
                        0.03f,
                        0.34f,
                        0.045f,
                        0.23f,
                        -0.52f,
                        0.32f,
                        -0.36f,
                        debris.scale,
                        pitch,
                        yaw,
                        roll,
                        111,
                        92,
                        55
                );
            }

            case GRAVEL ->
                    emitCuboid(
                            builder,
                            x,
                            y,
                            z,
                            0f,
                            0f,
                            0f,
                            0.28f,
                            0.22f,
                            0.25f,
                            0.28f,
                            0.48f,
                            0.18f,
                            debris.scale,
                            pitch,
                            yaw,
                            roll,
                            101,
                            92,
                            78
                    );

            case SANDSTONE_CHUNK ->
                    emitCuboid(
                            builder,
                            x,
                            y,
                            z,
                            0f,
                            0f,
                            0f,
                            0.38f,
                            0.28f,
                            0.33f,
                            0.18f,
                            -0.34f,
                            0.27f,
                            debris.scale,
                            pitch,
                            yaw,
                            roll,
                            183,
                            146,
                            83
                    );

            case TUMBLEWEED -> {
                emitCuboid(
                        builder,
                        x,
                        y,
                        z,
                        0f,
                        0f,
                        0f,
                        1.05f,
                        0.045f,
                        0.045f,
                        0f,
                        0f,
                        0f,
                        debris.scale,
                        pitch,
                        yaw,
                        roll,
                        112,
                        72,
                        34
                );

                emitCuboid(
                        builder,
                        x,
                        y,
                        z,
                        0f,
                        0f,
                        0f,
                        1.00f,
                        0.045f,
                        0.045f,
                        0f,
                        0.85f,
                        1.57f,
                        debris.scale,
                        pitch,
                        yaw,
                        roll,
                        126,
                        83,
                        38
                );

                emitCuboid(
                        builder,
                        x,
                        y,
                        z,
                        0f,
                        0f,
                        0f,
                        0.94f,
                        0.045f,
                        0.045f,
                        1.57f,
                        0.40f,
                        0.65f,
                        debris.scale,
                        pitch,
                        yaw,
                        roll,
                        98,
                        61,
                        29
                );

                emitCuboid(
                        builder,
                        x,
                        y,
                        z,
                        0f,
                        0f,
                        0f,
                        0.72f,
                        0.04f,
                        0.04f,
                        0.72f,
                        -0.55f,
                        -0.75f,
                        debris.scale,
                        pitch,
                        yaw,
                        roll,
                        136,
                        91,
                        42
                );
            }
        }
    }

    private static void emitCuboid(
            BufferBuilder builder,
            double worldX,
            double worldY,
            double worldZ,
            float offsetX,
            float offsetY,
            float offsetZ,
            float sizeX,
            float sizeY,
            float sizeZ,
            float localPitch,
            float localYaw,
            float localRoll,
            float scale,
            float pitch,
            float yaw,
            float roll,
            int red,
            int green,
            int blue
    ) {
        float hx =
                sizeX * 0.5f;

        float hy =
                sizeY * 0.5f;

        float hz =
                sizeZ * 0.5f;

        emitFace(
                builder,
                worldX,
                worldY,
                worldZ,
                offsetX,
                offsetY,
                offsetZ,
                -hx,
                -hy,
                -hz,
                hx,
                -hy,
                -hz,
                hx,
                hy,
                -hz,
                -hx,
                hy,
                -hz,
                localPitch,
                localYaw,
                localRoll,
                scale,
                pitch,
                yaw,
                roll,
                red,
                green,
                blue,
                0.72f
        );

        emitFace(
                builder,
                worldX,
                worldY,
                worldZ,
                offsetX,
                offsetY,
                offsetZ,
                hx,
                -hy,
                hz,
                -hx,
                -hy,
                hz,
                -hx,
                hy,
                hz,
                hx,
                hy,
                hz,
                localPitch,
                localYaw,
                localRoll,
                scale,
                pitch,
                yaw,
                roll,
                red,
                green,
                blue,
                1.00f
        );

        emitFace(
                builder,
                worldX,
                worldY,
                worldZ,
                offsetX,
                offsetY,
                offsetZ,
                -hx,
                -hy,
                hz,
                -hx,
                -hy,
                -hz,
                -hx,
                hy,
                -hz,
                -hx,
                hy,
                hz,
                localPitch,
                localYaw,
                localRoll,
                scale,
                pitch,
                yaw,
                roll,
                red,
                green,
                blue,
                0.84f
        );

        emitFace(
                builder,
                worldX,
                worldY,
                worldZ,
                offsetX,
                offsetY,
                offsetZ,
                hx,
                -hy,
                -hz,
                hx,
                -hy,
                hz,
                hx,
                hy,
                hz,
                hx,
                hy,
                -hz,
                localPitch,
                localYaw,
                localRoll,
                scale,
                pitch,
                yaw,
                roll,
                red,
                green,
                blue,
                0.94f
        );

        emitFace(
                builder,
                worldX,
                worldY,
                worldZ,
                offsetX,
                offsetY,
                offsetZ,
                -hx,
                hy,
                -hz,
                hx,
                hy,
                -hz,
                hx,
                hy,
                hz,
                -hx,
                hy,
                hz,
                localPitch,
                localYaw,
                localRoll,
                scale,
                pitch,
                yaw,
                roll,
                red,
                green,
                blue,
                1.08f
        );

        emitFace(
                builder,
                worldX,
                worldY,
                worldZ,
                offsetX,
                offsetY,
                offsetZ,
                -hx,
                -hy,
                hz,
                hx,
                -hy,
                hz,
                hx,
                -hy,
                -hz,
                -hx,
                -hy,
                -hz,
                localPitch,
                localYaw,
                localRoll,
                scale,
                pitch,
                yaw,
                roll,
                red,
                green,
                blue,
                0.62f
        );
    }

    private static void emitFace(
            BufferBuilder builder,
            double worldX,
            double worldY,
            double worldZ,
            float offsetX,
            float offsetY,
            float offsetZ,
            float ax,
            float ay,
            float az,
            float bx,
            float by,
            float bz,
            float cx,
            float cy,
            float cz,
            float dx,
            float dy,
            float dz,
            float localPitch,
            float localYaw,
            float localRoll,
            float scale,
            float pitch,
            float yaw,
            float roll,
            int red,
            int green,
            int blue,
            float shade
    ) {
        int r =
                Mth.clamp(
                        Math.round(
                                red * shade
                        ),
                        0,
                        255
                );

        int g =
                Mth.clamp(
                        Math.round(
                                green * shade
                        ),
                        0,
                        255
                );

        int b =
                Mth.clamp(
                        Math.round(
                                blue * shade
                        ),
                        0,
                        255
                );

        addTransformedVertex(
                builder,
                worldX,
                worldY,
                worldZ,
                offsetX,
                offsetY,
                offsetZ,
                ax,
                ay,
                az,
                localPitch,
                localYaw,
                localRoll,
                scale,
                pitch,
                yaw,
                roll,
                r,
                g,
                b
        );

        addTransformedVertex(
                builder,
                worldX,
                worldY,
                worldZ,
                offsetX,
                offsetY,
                offsetZ,
                bx,
                by,
                bz,
                localPitch,
                localYaw,
                localRoll,
                scale,
                pitch,
                yaw,
                roll,
                r,
                g,
                b
        );

        addTransformedVertex(
                builder,
                worldX,
                worldY,
                worldZ,
                offsetX,
                offsetY,
                offsetZ,
                cx,
                cy,
                cz,
                localPitch,
                localYaw,
                localRoll,
                scale,
                pitch,
                yaw,
                roll,
                r,
                g,
                b
        );

        addTransformedVertex(
                builder,
                worldX,
                worldY,
                worldZ,
                offsetX,
                offsetY,
                offsetZ,
                dx,
                dy,
                dz,
                localPitch,
                localYaw,
                localRoll,
                scale,
                pitch,
                yaw,
                roll,
                r,
                g,
                b
        );
    }

    private static void addTransformedVertex(
            BufferBuilder builder,
            double worldX,
            double worldY,
            double worldZ,
            float offsetX,
            float offsetY,
            float offsetZ,
            float x,
            float y,
            float z,
            float localPitch,
            float localYaw,
            float localRoll,
            float scale,
            float pitch,
            float yaw,
            float roll,
            int red,
            int green,
            int blue
    ) {
        float localCp =
                Mth.cos(
                        localPitch
                );

        float localSp =
                Mth.sin(
                        localPitch
                );

        float localCy =
                Mth.cos(
                        localYaw
                );

        float localSy =
                Mth.sin(
                        localYaw
                );

        float localCr =
                Mth.cos(
                        localRoll
                );

        float localSr =
                Mth.sin(
                        localRoll
                );

        float y1 =
                y * localCp
                        - z * localSp;

        float z1 =
                y * localSp
                        + z * localCp;

        float x2 =
                x * localCy
                        + z1 * localSy;

        float z2 =
                -x * localSy
                        + z1 * localCy;

        float x3 =
                x2 * localCr
                        - y1 * localSr;

        float y3 =
                x2 * localSr
                        + y1 * localCr;

        x3 =
                (
                        x3 + offsetX
                ) * scale;

        y3 =
                (
                        y3 + offsetY
                ) * scale;

        z2 =
                (
                        z2 + offsetZ
                ) * scale;

        float cp =
                Mth.cos(
                        pitch
                );

        float sp =
                Mth.sin(
                        pitch
                );

        float cy =
                Mth.cos(
                        yaw
                );

        float sy =
                Mth.sin(
                        yaw
                );

        float cr =
                Mth.cos(
                        roll
                );

        float sr =
                Mth.sin(
                        roll
                );

        float fy1 =
                y3 * cp
                        - z2 * sp;

        float fz1 =
                y3 * sp
                        + z2 * cp;

        float fx2 =
                x3 * cy
                        + fz1 * sy;

        float fz2 =
                -x3 * sy
                        + fz1 * cy;

        float fx3 =
                fx2 * cr
                        - fy1 * sr;

        float fy3 =
                fx2 * sr
                        + fy1 * cr;

        builder.addVertex(
                        (float) worldX
                                + fx3,
                        (float) worldY
                                + fy3,
                        (float) worldZ
                                + fz2
                )
                .setColor(
                        red,
                        green,
                        blue,
                        255
                );
    }

    private static float baseScale(
            Kind kind
    ) {
        return switch (kind) {
            case STICK -> 1.00f;
            case DRY_BRANCH -> 1.10f;
            case LEAF_CLUMP -> 1.10f;
            case GRAVEL -> 0.95f;
            case SANDSTONE_CHUNK -> 1.00f;
            case TUMBLEWEED -> 1.35f;
        };
    }

    private static float signed(
            ClientLevel level,
            float value
    ) {
        return level.random.nextBoolean()
                ? value
                : -value;
    }

    private static Vec3 normalizedWind() {
        Vec3 wind =
                SandstormManager
                        .getCurrentWindVec();

        double length =
                Math.sqrt(
                        wind.x * wind.x
                                + wind.z * wind.z
                );

        if (length < 0.000001) {
            return new Vec3(
                    1,
                    0,
                    0
            );
        }

        return new Vec3(
                wind.x / length,
                0,
                wind.z / length
        );
    }

    private static Debris findFree() {
        for (Debris debris : POOL) {
            if (!debris.active) {
                return debris;
            }
        }

        return null;
    }

    private static int countActive() {
        int count =
                0;

        for (Debris debris : POOL) {
            if (debris.active) {
                count++;
            }
        }

        return count;
    }

    private static void clear() {
        for (Debris debris : POOL) {
            debris.active =
                    false;
        }
    }

    private enum Kind {
        STICK,
        DRY_BRANCH,
        LEAF_CLUMP,
        GRAVEL,
        SANDSTONE_CHUNK,
        TUMBLEWEED
    }

    private static final class Debris {

        private boolean active;

        private Kind kind =
                Kind.STICK;

        private double x;
        private double y;
        private double z;

        private double prevX;
        private double prevY;
        private double prevZ;

        private double vx;
        private double vy;
        private double vz;

        private float pitch;
        private float yaw;
        private float roll;

        private float prevPitch;
        private float prevYaw;
        private float prevRoll;

        private float spinPitch;
        private float spinYaw;
        private float spinRoll;

        private float scale;

        private int age;
        private int life;

        private double drag;
        private double gravity;
    }
}
