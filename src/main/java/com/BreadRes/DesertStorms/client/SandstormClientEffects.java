package com.BreadRes.DesertStorms.client;

import com.BreadRes.DesertStorms.DesertStorms;
import com.BreadRes.DesertStorms.client.screenshake.Easing;
import com.BreadRes.DesertStorms.client.screenshake.ScreenShakeHandler;
import com.BreadRes.DesertStorms.client.screenshake.ScreenshakeBuilder;
import com.BreadRes.DesertStorms.config.StormConfig;
import com.BreadRes.DesertStorms.logic.SandstormManager;
import com.BreadRes.DesertStorms.logic.SandstormPhase;
import com.BreadRes.DesertStorms.logic.SandstormUtils;
import com.BreadRes.DesertStorms.logic.ShelterDetector;
import com.BreadRes.DesertStorms.sounds.SandstormSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(
        value = Dist.CLIENT,
        modid = DesertStorms.MODID
)
public final class SandstormClientEffects {

    private static final Minecraft mc =
            Minecraft.getInstance();

    private static int lightningFlashTicks;
    private static int lightningFlashDuration;
    private static int stormSoundTimer;
    private static int previousStormSoundStopTimer;

    private static SoundInstance currentStormSound;
    private static SoundInstance previousStormSound;
    private static SandstormPhase currentStormSoundPhase;

    private SandstormClientEffects() {}

    public static void handleStart(
            SandstormPhase phase,
            float angle,
            int duration
    ) {
        stopStormSounds();
        SandstormManager.setPhase(phase);
        SandstormManager.setAngle(angle);
        SandstormManager.setDuration(duration);
        SandstormManager.setActive(true);
    }

    public static void handleStop() {
        SandstormManager.setActive(false);
        stopStormSounds();
    }

    public static void handlePhaseChange(
            SandstormPhase phase
    ) {
        stopStormSounds();
        SandstormManager.setPhase(phase);
    }

    public static void triggerLightningFlash(
            int duration
    ) {
        lightningFlashDuration =
                Math.min(
                        16,
                        Math.max(
                                1,
                                duration
                        )
                );

        lightningFlashTicks =
                lightningFlashDuration;
    }

    public static float getLightningFlashStrength() {
        if (
                !ClientStormSettings.get().lightningFlash
                        || lightningFlashTicks <= 0
                        || lightningFlashDuration <= 0
        ) {
            return 0f;
        }

        int age =
                lightningFlashDuration
                        - lightningFlashTicks;

        float strength;

        if (age <= 0) {
            strength = 0.52f;
        } else if (age == 1) {
            strength = 0.30f;
        } else if (age == 2) {
            strength = 0.14f;
        } else if (age == 3) {
            strength = 0.06f;
        } else {
            strength =
                    (float) Math.exp(
                            -(age - 3) * 0.95f
                    ) * 0.06f;
        }

        if (
                SandstormManager.getPhase()
                        == SandstormPhase.PHASE_5
        ) {
            strength *= 0.72f;
        }

        return Math.max(
                0f,
                Math.min(
                        1f,
                        strength
                )
        );
    }

    public static void triggerLightningShake(
            float intensity,
            int duration
    ) {
        ClientStormSettings.Data settings =
                ClientStormSettings.get();

        if (
                !settings.lightningShake
                        || settings.shakeIntensity <= 0.001f
        ) {
            return;
        }

        float visualExposure =
                StormExposureTracker.getExposure();

        if (visualExposure <= 0.05f) {
            return;
        }

        intensity *=
                settings.shakeIntensity
                        * visualExposure;

        ScreenShakeHandler.add(
                ScreenshakeBuilder.create()
                        .duration(duration)
                        .strength(
                                intensity,
                                intensity * 0.65f,
                                0f
                        )
                        .easing(
                                Easing.QUAD_OUT,
                                Easing.SINE_OUT
                        )
                        .build()
        );
    }

    public static boolean isWellCoveredClient(
            Player player
    ) {
        if (!StormConfig.ENABLE_SHELTER_SYSTEM.get()) {
            return false;
        }

        return ShelterDetector.isWellSheltered(player);
    }

    @SubscribeEvent
    public static void onRenderOverlay(
            RenderGuiEvent.Post event
    ) {
        if (mc.player == null) {
            return;
        }

        if (
                !SandstormManager.isActive()
                        && !StormWarningController.isWarningVisible()
        ) {
            return;
        }

        float proximity =
                SandstormUtils.getDesertProximity(
                        mc.player
                );

        if (proximity <= 0) {
            return;
        }

        GuiGraphics gui =
                event.getGuiGraphics();

        int w =
                mc.getWindow()
                        .getGuiScaledWidth();

        int h =
                mc.getWindow()
                        .getGuiScaledHeight();

        int seconds =
                SandstormManager
                        .getRemainingTime()
                        / 20;

        String text;

        if (SandstormManager.isActive()) {
            text =
                    Component.translatable(
                            "desertstorms.ui.storm_active",
                            String.valueOf(
                                    SandstormManager
                                            .getPhase()
                                            .ordinal()
                                            + 1
                            ),
                            String.format(
                                    "%02d:%02d",
                                    seconds / 60,
                                    seconds % 60
                            )
                    ).getString();
        } else {
            text =
                    Component.translatable(
                            "desertstorms.ui.storm_warning"
                    ).getString();
        }

        gui.drawString(
                mc.font,
                text,
                10,
                h - 20,
                0xF4C542
        );

    }

    @SubscribeEvent
    public static void onClientTick(
            ClientTickEvent.Post event
    ) {
        LocalPlayer player =
                mc.player;

        if (
                player == null
                        || mc.level == null
        ) {
            return;
        }

        if (lightningFlashTicks > 0) {
            lightningFlashTicks--;
        }

        if (
                SandstormManager.isActive()
                        && SandstormManager.getRemainingTime() > 0
        ) {
            SandstormManager.setDuration(
                    SandstormManager.getRemainingTime() - 1
            );
        }

        float shelter =
                StormConfig.ENABLE_SHELTER_SYSTEM.get()
                        ? ShelterDetector
                        .getShelterFactor(player)
                        : 0f;

        handleStormSounds(
                player,
                getArmorProtection(player),
                shelter
        );

        if (
                !SandstormManager.isActive()
                        || player.isCreative()
                        || player.isSpectator()
        ) {
            return;
        }

        float proximity =
                SandstormUtils.getDesertProximity(
                        player
                );

        if (proximity <= 0.1f) {
            return;
        }

        float exposure =
                1f - shelter;

        if (exposure <= 0.02f) {
            return;
        }

        float armorProtection =
                getArmorProtection(player);

        double base =
                SandstormManager
                        .getPhase()
                        .getWindStrength()
                        * (
                        1f
                                - Math.min(
                                0.7f,
                                armorProtection
                        )
                );

        double speed =
                0.5
                        * Math.pow(
                        base,
                        1.3
                )
                        * proximity
                        * exposure;

        if (player.isShiftKeyDown()) {
            speed *= 0.3;
        }

        Vec3 wind =
                SandstormManager
                        .getCurrentWindVec();

        if (speed > 0.01) {
            player.setDeltaMovement(
                    player
                            .getDeltaMovement()
                            .add(
                                    wind
                                            .normalize()
                                            .scale(speed)
                            )
            );
        }

    }

    private static void handleStormSounds(
            Player player,
            float armorProtection,
            float shelter
    ) {
        ClientStormSettings.Data settings =
                ClientStormSettings.get();

        if (previousStormSoundStopTimer > 0) {
            previousStormSoundStopTimer--;

            if (
                    previousStormSoundStopTimer == 0
                            && previousStormSound != null
            ) {
                mc.getSoundManager()
                        .stop(previousStormSound);

                previousStormSound = null;
            }
        }

        if (
                !StormConfig
                        .ENABLE_STORM_SOUNDS
                        .get()
                        || !settings.stormSounds
                        || settings.soundVolume <= 0.001f
                        || mc.isPaused()
        ) {
            if (
                    !settings.stormSounds
                            || settings.soundVolume <= 0.001f
            ) {
                stopStormSounds();
            }

            return;
        }

        float warningStrength =
                StormWarningController.getStrength();

        if (
                (
                        !SandstormManager.isActive()
                                && warningStrength <= 0.001f
                )
                        || SandstormUtils
                        .getDesertProximity(player)
                        <= 0.1f
        ) {
            stopStormSounds();
            return;
        }

        SandstormPhase phase =
                SandstormManager.getPhase();

        if (
                currentStormSoundPhase != null
                        && currentStormSoundPhase != phase
        ) {
            stopStormSounds();
        }

        if (stormSoundTimer > 0) {
            stormSoundTimer--;
        }

        if (
                currentStormSound != null
                        && !mc.getSoundManager()
                        .isActive(currentStormSound)
        ) {
            currentStormSound = null;
            stormSoundTimer = 0;
        }

        if (stormSoundTimer > 0) {
            return;
        }

        SoundEvent sound =
                SandstormSounds.pickRandomSoundFor(
                        phase
                );

        if (sound == null) {
            return;
        }

        float proximity =
                SandstormUtils
                        .getDesertProximity(player);

        float exposure =
                1f - shelter;

        float visualExposure =
                StormExposureTracker.getExposure();

        float caveMuffle =
                0.12f
                        + visualExposure
                        * 0.88f;

        float warningScale =
                SandstormManager.isActive()
                        ? 1f
                        : 0.12f
                        + warningStrength
                        * 0.43f;

        float volume =
                Math.min(
                        0.82f,
                        proximity
                                * (
                                1f
                                        - armorProtection
                                        * 0.3f
                        )
                                * (
                                0.18f
                                        + exposure
                                        * 0.82f
                        )
                                * caveMuffle
                                * warningScale
                                * settings.soundVolume
                );

        if (volume <= 0.002f) {
            return;
        }

        SoundInstance nextSound =
                SimpleSoundInstance
                        .forLocalAmbience(
                                sound,
                                volume,
                                0.95f
                                        + mc.level.random
                                        .nextFloat()
                                        * 0.1f
                        );

        if (
                currentStormSound != null
                        && mc.getSoundManager()
                        .isActive(currentStormSound)
        ) {
            if (previousStormSound != null) {
                mc.getSoundManager()
                        .stop(previousStormSound);
            }

            previousStormSound =
                    currentStormSound;

            previousStormSoundStopTimer =
                    8;
        }

        currentStormSound =
                nextSound;

        currentStormSoundPhase =
                phase;

        mc.getSoundManager()
                .play(currentStormSound);

        stormSoundTimer =
                Math.max(
                        1,
                        SandstormSounds
                                .getSoundDurationTicks(sound)
                                - 6
                );
    }

    private static void stopStormSounds() {
        if (currentStormSound != null) {
            mc.getSoundManager()
                    .stop(currentStormSound);
        }

        if (previousStormSound != null) {
            mc.getSoundManager()
                    .stop(previousStormSound);
        }

        currentStormSound = null;
        previousStormSound = null;
        currentStormSoundPhase = null;
        stormSoundTimer = 0;
        previousStormSoundStopTimer = 0;
    }

    private static float getArmorProtection(
            Player player
    ) {
        long pieces =
                java.util.stream.Stream.of(
                                EquipmentSlot.HEAD,
                                EquipmentSlot.CHEST,
                                EquipmentSlot.LEGS,
                                EquipmentSlot.FEET
                        )
                        .filter(
                                slot ->
                                        !player
                                                .getItemBySlot(slot)
                                                .isEmpty()
                        )
                        .count();

        return pieces * 0.25f;
    }

}
