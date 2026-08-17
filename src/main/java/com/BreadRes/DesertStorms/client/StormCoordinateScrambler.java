package com.BreadRes.DesertStorms.client;

import com.BreadRes.DesertStorms.DesertStorms;
import com.BreadRes.DesertStorms.logic.SandstormManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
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
public final class StormCoordinateScrambler {

    private static final Minecraft MC =
            Minecraft.getInstance();

    private static final RandomSource RANDOM =
            RandomSource.create();

    private static double fakeX;
    private static double fakeY;
    private static double fakeZ;

    private static int shuffleTimer;
    private static boolean hudScope;

    private StormCoordinateScrambler() {
    }

    public static void beginHudScope() {
        hudScope =
                shouldInterfere();
    }

    public static void endHudScope() {
        hudScope =
                false;
    }

    public static boolean shouldSpoof(
            Entity entity
    ) {
        return hudScope
                && entity == MC.player
                && shouldInterfere();
    }

    public static boolean shouldInterfere() {
        return MC.player != null
                && MC.level != null
                && ClientStormSettings.get().coordinateInterference
                && SandstormManager.isActive();
    }

    public static double getFakeX() {
        return fakeX;
    }

    public static double getFakeY() {
        return fakeY;
    }

    public static double getFakeZ() {
        return fakeZ;
    }

    public static int getFakeBlockX() {
        return (int) Math.floor(
                fakeX
        );
    }

    public static int getFakeBlockY() {
        return (int) Math.floor(
                fakeY
        );
    }

    public static int getFakeBlockZ() {
        return (int) Math.floor(
                fakeZ
        );
    }

    @SubscribeEvent
    public static void onClientTick(
            ClientTickEvent.Post event
    ) {
        hudScope =
                false;

        LocalPlayer player =
                MC.player;

        if (
                player == null
                        || MC.level == null
                        || !shouldInterfere()
        ) {
            shuffleTimer = 0;
            return;
        }

        if (shuffleTimer > 0) {
            shuffleTimer--;
            return;
        }

        shuffleTimer =
                3 + RANDOM.nextInt(4);

        double realX =
                player.getX();

        double realY =
                player.getY();

        double realZ =
                player.getZ();

        int mode =
                RANDOM.nextInt(6);

        double offsetA =
                signedOffset();

        double offsetB =
                signedOffset();

        double x;
        double z;

        switch (mode) {
            case 0 -> {
                x = realX + offsetA;
                z = realZ + offsetB;
            }
            case 1 -> {
                x = realZ + offsetA;
                z = realX + offsetB;
            }
            case 2 -> {
                x = -realX + offsetA;
                z = realZ + offsetB;
            }
            case 3 -> {
                x = realX + offsetA;
                z = -realZ + offsetB;
            }
            case 4 -> {
                x = -realZ + offsetA;
                z = realX + offsetB;
            }
            default -> {
                x = randomWorldCoordinate();
                z = randomWorldCoordinate();
            }
        }

        fakeX =
                clampWorld(
                        x
                )
                        + RANDOM.nextDouble();

        fakeY =
                Math.max(
                        -48.0,
                        Math.min(
                                300.0,
                                realY
                                        + RANDOM.nextInt(
                                        129
                                )
                                        - 64
                        )
                )
                        + RANDOM.nextDouble();

        fakeZ =
                clampWorld(
                        z
                )
                        + RANDOM.nextDouble();
    }

    private static double signedOffset() {
        double value =
                768.0
                        + RANDOM.nextDouble()
                        * 14336.0;

        return RANDOM.nextBoolean()
                ? value
                : -value;
    }

    private static double randomWorldCoordinate() {
        return RANDOM.nextDouble()
                * 40000.0
                - 20000.0;
    }

    private static double clampWorld(
            double value
    ) {
        return Math.max(
                -29999900.0,
                Math.min(
                        29999900.0,
                        value
                )
        );
    }

    @SubscribeEvent
    public static void onLogout(
            ClientPlayerNetworkEvent.LoggingOut event
    ) {
        hudScope = false;
        shuffleTimer = 0;
        fakeX = 0;
        fakeY = 0;
        fakeZ = 0;
    }
}
