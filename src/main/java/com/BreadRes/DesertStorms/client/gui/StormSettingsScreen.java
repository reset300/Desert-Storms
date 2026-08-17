package com.BreadRes.DesertStorms.client.gui;

import com.BreadRes.DesertStorms.client.ClientStormSettings;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public final class StormSettingsScreen extends Screen {

    private static final int BG = 0xF20B0A09;
    private static final int PANEL = 0xF3171512;
    private static final int SIDEBAR = 0xF5100F0D;
    private static final int ROW = 0xA824211D;
    private static final int ROW_HOVER = 0xC8322D26;
    private static final int ACCENT = 0xFFF0A43A;
    private static final int ACCENT_DARK = 0xFF8B5520;
    private static final int TEXT = 0xFFF3EEE7;
    private static final int MUTED = 0xFF9C948A;
    private static final int GREEN = 0xFF6FCF84;
    private static final int RED = 0xFFE36B61;

    private final Screen parent;
    private Tab tab = Tab.GRAPHICS;
    private Slider activeSlider;

    public StormSettingsScreen(
            Screen parent
    ) {
        super(
                Component.literal(
                        "Desert Storms Settings"
                )
        );
        this.parent = parent;
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        graphics.fill(
                0,
                0,
                width,
                height,
                BG
        );

        int panelW =
                Math.min(
                        780,
                        width - 30
                );

        int panelH =
                Math.min(
                        440,
                        height - 16
                );

        int panelX =
                (width - panelW) / 2;

        int panelY =
                (height - panelH) / 2;

        int sidebarW = 154;
        int contentX =
                panelX + sidebarW;

        graphics.fill(
                panelX - 2,
                panelY - 2,
                panelX + panelW + 2,
                panelY + panelH + 2,
                0x7A000000
        );

        graphics.fill(
                panelX,
                panelY,
                panelX + panelW,
                panelY + panelH,
                PANEL
        );

        graphics.fill(
                panelX,
                panelY,
                contentX,
                panelY + panelH,
                SIDEBAR
        );

        graphics.fill(
                contentX,
                panelY,
                contentX + 1,
                panelY + panelH,
                0xFF332A20
        );

        graphics.fill(
                panelX,
                panelY,
                panelX + panelW,
                panelY + 3,
                ACCENT
        );

        renderSidebar(
                graphics,
                mouseX,
                mouseY,
                panelX,
                panelY,
                sidebarW,
                panelH
        );

        renderContent(
                graphics,
                mouseX,
                mouseY,
                contentX,
                panelY,
                panelW - sidebarW,
                panelH
        );
    }

    private void renderSidebar(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            int x,
            int y,
            int w,
            int h
    ) {
        graphics.drawString(
                font,
                "DESERT",
                x + 18,
                y + 22,
                TEXT,
                false
        );

        graphics.drawString(
                font,
                "STORMS",
                x + 18,
                y + 34,
                ACCENT,
                false
        );

        graphics.drawString(
                font,
                "CLIENT VISUALS",
                x + 18,
                y + 53,
                MUTED,
                false
        );

        int tabY =
                y + (
                        compact()
                                ? 70
                                : 88
                );

        for (Tab value : Tab.values()) {
            boolean hovered =
                    inside(
                            mouseX,
                            mouseY,
                            x + 10,
                            tabY,
                            w - 20,
                            compact()
                                    ? 26
                                    : 30
                    );

            boolean selected =
                    tab == value;

            if (selected) {
                graphics.fill(
                        x + 10,
                        tabY,
                        x + w - 10,
                        tabY + (
                                compact()
                                        ? 26
                                        : 30
                        ),
                        0xFF2E261D
                );

                graphics.fill(
                        x + 10,
                        tabY,
                        x + 13,
                        tabY + (
                                compact()
                                        ? 26
                                        : 30
                        ),
                        ACCENT
                );
            } else if (hovered) {
                graphics.fill(
                        x + 10,
                        tabY,
                        x + w - 10,
                        tabY + 30,
                        0x8A28231E
                );
            }

            graphics.drawString(
                    font,
                    value.label,
                    x + 22,
                    tabY + (
                            compact()
                                    ? 9
                                    : 11
                    ),
                    selected
                            ? TEXT
                            : MUTED,
                    false
            );

            tabY +=
                    compact()
                            ? 30
                            : 36;
        }

        ClientStormSettings.Data d =
                ClientStormSettings.get();

        graphics.drawString(
                font,
                "PROFILE",
                x + 18,
                y + h - 56,
                MUTED,
                false
        );

        graphics.drawString(
                font,
                d.preset.name(),
                x + 18,
                y + h - 42,
                d.preset == ClientStormSettings.Preset.HIGH
                        ? ACCENT
                        : TEXT,
                false
        );

        graphics.drawString(
                font,
                "Saved automatically",
                x + 18,
                y + h - 24,
                0xFF6F685F,
                false
        );
    }

    private void renderContent(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            int x,
            int y,
            int w,
            int h
    ) {
        graphics.drawString(
                font,
                tab.title,
                x + 22,
                y + 20,
                TEXT,
                false
        );

        graphics.drawString(
                font,
                tab.subtitle,
                x + 22,
                y + 34,
                MUTED,
                false
        );

        renderPresets(
                graphics,
                mouseX,
                mouseY,
                x + 22,
                y + (
                        compact()
                                ? 46
                                : 58
                ),
                w - 44
        );

        int rowsY =
                y + (
                        compact()
                                ? 80
                                : 116
                );

        switch (tab) {
            case GRAPHICS ->
                    renderGraphics(
                            graphics,
                            mouseX,
                            mouseY,
                            x + 22,
                            rowsY,
                            w - 44
                    );
            case PERFORMANCE ->
                    renderPerformance(
                            graphics,
                            mouseX,
                            mouseY,
                            x + 22,
                            rowsY,
                            w - 44
                    );
            case EFFECTS ->
                    renderEffects(
                            graphics,
                            mouseX,
                            mouseY,
                            x + 22,
                            rowsY,
                            w - 44
                    );
        }

        int doneW = 76;
        int doneX =
                x + w - doneW - 18;
        int doneY =
                y + h - 24;

        boolean hovered =
                inside(
                        mouseX,
                        mouseY,
                        doneX,
                        doneY,
                        doneW,
                        18
                );

        graphics.fill(
                doneX,
                doneY,
                doneX + doneW,
                doneY + 18,
                hovered
                        ? ACCENT
                        : ACCENT_DARK
        );

        graphics.drawCenteredString(
                font,
                "DONE",
                doneX + doneW / 2,
                doneY + 5,
                0xFFFFFFFF
        );
    }

    private void renderPresets(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            int x,
            int y,
            int w
    ) {
        ClientStormSettings.Preset[] presets = {
                ClientStormSettings.Preset.LOW,
                ClientStormSettings.Preset.MEDIUM,
                ClientStormSettings.Preset.HIGH,
                ClientStormSettings.Preset.ULTRA
        };

        int gap = 6;
        int cardW =
                (w - gap * 3) / 4;

        ClientStormSettings.Data d =
                ClientStormSettings.get();

        for (
                int i = 0;
                i < presets.length;
                i++
        ) {
            ClientStormSettings.Preset preset =
                    presets[i];

            int cardX =
                    x + i * (cardW + gap);

            boolean hovered =
                    inside(
                            mouseX,
                            mouseY,
                            cardX,
                            y,
                            cardW,
                            compact()
                                    ? 28
                                    : 38
                    );

            boolean selected =
                    d.preset == preset;

            int color =
                    selected
                            ? 0xFF4B351F
                            : hovered
                            ? 0xFF302A24
                            : 0xFF24201C;

            graphics.fill(
                    cardX,
                    y,
                    cardX + cardW,
                    y + (
                            compact()
                                    ? 28
                                    : 38
                    ),
                    color
            );

            if (selected) {
                graphics.fill(
                        cardX,
                        y + (
                                compact()
                                        ? 25
                                        : 35
                        ),
                        cardX + cardW,
                        y + (
                                compact()
                                        ? 28
                                        : 38
                        ),
                        ACCENT
                );
            }

            graphics.drawCenteredString(
                    font,
                    preset.name(),
                    cardX + cardW / 2,
                    y + (
                            compact()
                                    ? 6
                                    : 8
                    ),
                    selected
                            ? 0xFFFFFFFF
                            : 0xFFD6CFC5
            );

            String detail =
                    switch (preset) {
                        case LOW -> "fast";
                        case MEDIUM -> "balanced";
                        case HIGH -> "cinematic";
                        case ULTRA -> "maximum";
                        default -> "";
                    };

            if (!compact()) {
                graphics.drawCenteredString(
                        font,
                        detail,
                        cardX + cardW / 2,
                        y + 22,
                        preset == ClientStormSettings.Preset.HIGH
                                ? ACCENT
                                : MUTED
                );
            }
        }
    }

    private void renderGraphics(
            GuiGraphics g,
            int mouseX,
            int mouseY,
            int x,
            int y,
            int w
    ) {
        ClientStormSettings.Data d =
                ClientStormSettings.get();

        int step =
                compact()
                        ? 26
                        : 44;

        rowToggle(
                g,
                mouseX,
                mouseY,
                x,
                y,
                w,
                "Sand cloud field",
                "Large world-space storm masses",
                d.stormClouds
        );

        rowToggle(
                g,
                mouseX,
                mouseY,
                x,
                y + step,
                w,
                "Wind debris",
                "Client-side low-poly debris renderer",
                d.debris
        );

        rowToggle(
                g,
                mouseX,
                mouseY,
                x,
                y + step * 2,
                w,
                "Storm fog",
                "Phase-based Minecraft fog",
                d.fog
        );

        rowToggle(
                g,
                mouseX,
                mouseY,
                x,
                y + step * 3,
                w,
                "Cinematic cloud shader",
                "Higher-detail storm cloud shader",
                d.cinematicCloudShader
        );

        rowToggle(
                g,
                mouseX,
                mouseY,
                x,
                y + step * 4,
                w,
                "Vignette",
                "Dust veil and dark storm edges",
                d.vignette
        );

        rowToggle(
                g,
                mouseX,
                mouseY,
                x,
                y + step * 5,
                w,
                "World darkness",
                "Darkens actual world lighting",
                d.worldDarkness
        );

        rowSlider(
                g,
                mouseX,
                mouseY,
                x,
                y + step * 6,
                w,
                "Darkness strength",
                String.format(
                        Locale.ROOT,
                        "%d%%",
                        Math.round(
                                d.darknessIntensity * 100f
                        )
                ),
                d.darknessIntensity / 1.25f
        );
    }

    private void renderPerformance(
            GuiGraphics g,
            int mouseX,
            int mouseY,
            int x,
            int y,
            int w
    ) {
        ClientStormSettings.Data d =
                ClientStormSettings.get();

        int step =
                compact()
                        ? 26
                        : 44;

        rowSlider(
                g,
                mouseX,
                mouseY,
                x,
                y,
                w,
                "Cloud render distance",
                d.renderDistanceChunks + " chunks",
                (
                        d.renderDistanceChunks - 4f
                ) / 14f
        );

        rowSlider(
                g,
                mouseX,
                mouseY,
                x,
                y + step,
                w,
                "Cloud density",
                Math.round(
                        d.cloudDensity * 100f
                ) + "%",
                (
                        d.cloudDensity - 0.15f
                ) / 1.05f
        );

        rowSlider(
                g,
                mouseX,
                mouseY,
                x,
                y + step * 2,
                w,
                "Particle density",
                Math.round(
                        d.particleDensity * 100f
                ) + "%",
                d.particleDensity / 1.50f
        );

        rowSlider(
                g,
                mouseX,
                mouseY,
                x,
                y + step * 3,
                w,
                "Debris density",
                Math.round(
                        d.debrisDensity * 100f
                ) + "%",
                d.debrisDensity / 1.50f
        );

        int phase = 5;

        rowInfo(
                g,
                x,
                y + step * 4,
                w,
                "Phase 5 cloud budget",
                String.valueOf(
                        ClientStormSettings.getCloudMaxClumps(
                                phase
                        )
                )
        );

        rowInfo(
                g,
                x,
                y + step * 5,
                w,
                "Cloud shader",
                d.cinematicCloudShader
                        ? "CINEMATIC"
                        : "OPTIMIZED"
        );

        if (
                !compact()
                        && d.preset
                        == ClientStormSettings.Preset.HIGH
        ) {
            g.drawString(
                    font,
                    "HIGH enables maximum cloud density and the cinematic shader. It is intentionally heavy.",
                    x + 10,
                    y + step * 6 + 12,
                    ACCENT,
                    false
            );
        }
    }

    private void renderEffects(
            GuiGraphics g,
            int mouseX,
            int mouseY,
            int x,
            int y,
            int w
    ) {
        ClientStormSettings.Data d =
                ClientStormSettings.get();

        int step =
                compact()
                        ? 25
                        : 38;

        rowToggle(
                g,
                mouseX,
                mouseY,
                x,
                y,
                w,
                "Lightning flash",
                "White fullscreen lightning flash",
                d.lightningFlash
        );

        rowToggle(
                g,
                mouseX,
                mouseY,
                x,
                y + step,
                w,
                "Camera shake",
                "Lightning and gust screen shake",
                d.lightningShake
        );

        rowSliderCompact(
                g,
                mouseX,
                mouseY,
                x,
                y + step * 2,
                w,
                "Shake strength",
                Math.round(
                        d.shakeIntensity * 100f
                ) + "%",
                d.shakeIntensity / 1.50f
        );

        rowToggle(
                g,
                mouseX,
                mouseY,
                x,
                y + step * 3,
                w,
                "Storm sounds",
                "Local wind and sand ambience",
                d.stormSounds
        );

        rowSliderCompact(
                g,
                mouseX,
                mouseY,
                x,
                y + step * 4,
                w,
                "Sound volume",
                Math.round(
                        d.soundVolume * 100f
                ) + "%",
                d.soundVolume
        );

        rowSliderCompact(
                g,
                mouseX,
                mouseY,
                x,
                y + step * 5,
                w,
                "Fade in",
                d.fadeInSeconds + " s",
                d.fadeInSeconds / 60f
        );

        rowSliderCompact(
                g,
                mouseX,
                mouseY,
                x,
                y + step * 6,
                w,
                "Fade out",
                d.fadeOutSeconds + " s",
                d.fadeOutSeconds / 60f
        );

        rowToggle(
                g,
                mouseX,
                mouseY,
                x,
                y + step * 7,
                w,
                "Navigation interference",
                "Scrambles coordinate readouts during storms",
                d.coordinateInterference
        );
    }

    private void rowToggle(
            GuiGraphics g,
            int mouseX,
            int mouseY,
            int x,
            int y,
            int w,
            String label,
            String description,
            boolean enabled
    ) {
        int rowH =
                compact()
                        ? 24
                        : 38;

        boolean hovered =
                inside(
                        mouseX,
                        mouseY,
                        x,
                        y,
                        w,
                        rowH
                );

        g.fill(
                x,
                y,
                x + w,
                y + rowH,
                hovered
                        ? ROW_HOVER
                        : ROW
        );

        g.drawString(
                font,
                label,
                x + 10,
                y + 8,
                TEXT,
                false
        );

        if (!compact()) {
            g.drawString(
                    font,
                    description,
                    x + 10,
                    y + 22,
                    MUTED,
                    false
            );
        }

        int tw = 42;
        int tx =
                x + w - tw - 10;
        int ty =
                y + (
                        compact()
                                ? 3
                                : 10
                );

        g.fill(
                tx,
                ty,
                tx + tw,
                ty + 18,
                enabled
                        ? 0xFF315E3C
                        : 0xFF3B3530
        );

        int knobX =
                enabled
                        ? tx + tw - 16
                        : tx + 3;

        g.fill(
                knobX,
                ty + 3,
                knobX + 13,
                ty + 15,
                enabled
                        ? GREEN
                        : 0xFF8B8278
        );
    }

    private void rowSlider(
            GuiGraphics g,
            int mouseX,
            int mouseY,
            int x,
            int y,
            int w,
            String label,
            String value,
            float normalized
    ) {
        rowSliderBase(
                g,
                mouseX,
                mouseY,
                x,
                y,
                w,
                compact()
                        ? 24
                        : 38,
                label,
                value,
                normalized
        );
    }

    private void rowSliderCompact(
            GuiGraphics g,
            int mouseX,
            int mouseY,
            int x,
            int y,
            int w,
            String label,
            String value,
            float normalized
    ) {
        rowSliderBase(
                g,
                mouseX,
                mouseY,
                x,
                y,
                w,
                compact()
                        ? 24
                        : 32,
                label,
                value,
                normalized
        );
    }

    private void rowSliderBase(
            GuiGraphics g,
            int mouseX,
            int mouseY,
            int x,
            int y,
            int w,
            int h,
            String label,
            String value,
            float normalized
    ) {
        boolean hovered =
                inside(
                        mouseX,
                        mouseY,
                        x,
                        y,
                        w,
                        h
                );

        g.fill(
                x,
                y,
                x + w,
                y + h,
                hovered
                        ? ROW_HOVER
                        : ROW
        );

        g.drawString(
                font,
                label,
                x + 10,
                y + 8,
                TEXT,
                false
        );

        int trackW = 150;
        int trackX =
                x + w - trackW - 64;
        int trackY =
                y + h / 2;

        float t =
                clamp01(normalized);

        g.fill(
                trackX,
                trackY,
                trackX + trackW,
                trackY + 3,
                0xFF4A4138
        );

        g.fill(
                trackX,
                trackY,
                trackX + Math.round(
                        trackW * t
                ),
                trackY + 3,
                ACCENT
        );

        int knobX =
                trackX
                        + Math.round(
                        trackW * t
                );

        g.fill(
                knobX - 2,
                trackY - 3,
                knobX + 3,
                trackY + 7,
                0xFFF4D2A0
        );

        g.drawString(
                font,
                value,
                x + w - 54,
                y + 8,
                ACCENT,
                false
        );
    }

    private void rowInfo(
            GuiGraphics g,
            int x,
            int y,
            int w,
            String label,
            String value
    ) {
        g.fill(
                x,
                y,
                x + w,
                y + 38,
                ROW
        );

        g.drawString(
                font,
                label,
                x + 10,
                y + 14,
                TEXT,
                false
        );

        int valueWidth =
                font.width(value);

        g.drawString(
                font,
                value,
                x + w - valueWidth - 10,
                y + 14,
                ACCENT,
                false
        );
    }

    @Override
    public boolean mouseClicked(
            double mouseX,
            double mouseY,
            int button
    ) {
        if (button != 0) {
            return super.mouseClicked(
                    mouseX,
                    mouseY,
                    button
            );
        }

        int panelW =
                Math.min(
                        780,
                        width - 30
                );

        int panelH =
                Math.min(
                        440,
                        height - 16
                );

        int panelX =
                (width - panelW) / 2;

        int panelY =
                (height - panelH) / 2;

        int sidebarW = 154;
        int contentX =
                panelX + sidebarW;

        int tabY =
                panelY
                        + (
                        compact()
                                ? 70
                                : 88
                );

        for (Tab value : Tab.values()) {
            if (
                    inside(
                            mouseX,
                            mouseY,
                            panelX + 10,
                            tabY,
                            sidebarW - 20,
                            compact()
                                    ? 26
                                    : 30
                    )
            ) {
                tab = value;
                activeSlider = null;
                return true;
            }

            tabY +=
                    compact()
                            ? 30
                            : 36;
        }

        int presetX =
                contentX + 22;
        int presetY =
                panelY
                        + (
                        compact()
                                ? 46
                                : 58
                );
        int presetW =
                panelW - sidebarW - 44;
        int gap = 6;
        int cardW =
                (presetW - gap * 3) / 4;

        ClientStormSettings.Preset[] presets = {
                ClientStormSettings.Preset.LOW,
                ClientStormSettings.Preset.MEDIUM,
                ClientStormSettings.Preset.HIGH,
                ClientStormSettings.Preset.ULTRA
        };

        for (
                int i = 0;
                i < presets.length;
                i++
        ) {
            int cardX =
                    presetX
                            + i * (
                            cardW + gap
                    );

            if (
                    inside(
                            mouseX,
                            mouseY,
                            cardX,
                            presetY,
                            cardW,
                            compact()
                                    ? 28
                                    : 38
                    )
            ) {
                ClientStormSettings.applyPreset(
                        presets[i]
                );
                return true;
            }
        }

        int doneX =
                contentX
                        + panelW
                        - sidebarW
                        - 76
                        - 18;
        int doneY =
                panelY
                        + panelH
                        - 24;

        if (
                inside(
                        mouseX,
                        mouseY,
                        doneX,
                        doneY,
                        76,
                        18
                )
        ) {
            onClose();
            return true;
        }

        int x =
                contentX + 22;
        int y =
                panelY
                        + (
                        compact()
                                ? 80
                                : 116
                );
        int w =
                panelW
                        - sidebarW
                        - 44;

        boolean handled =
                switch (tab) {
                    case GRAPHICS ->
                            clickGraphics(
                                    mouseX,
                                    mouseY,
                                    x,
                                    y,
                                    w
                            );
                    case PERFORMANCE ->
                            clickPerformance(
                                    mouseX,
                                    mouseY,
                                    x,
                                    y,
                                    w
                            );
                    case EFFECTS ->
                            clickEffects(
                                    mouseX,
                                    mouseY,
                                    x,
                                    y,
                                    w
                            );
                };

        if (handled) {
            ClientStormSettings.save();
            return true;
        }

        return super.mouseClicked(
                mouseX,
                mouseY,
                button
        );
    }

    private boolean clickGraphics(
            double mouseX,
            double mouseY,
            int x,
            int y,
            int w
    ) {
        ClientStormSettings.Data d =
                ClientStormSettings.get();

        int step =
                compact()
                        ? 26 : 44;

        if (rowHit(mouseX, mouseY, x, y, w, compact() ? 24 : 38)) {
            custom();
            d.stormClouds = !d.stormClouds;
            return true;
        }

        if (rowHit(mouseX, mouseY, x, y + step, w, compact() ? 24 : 38)) {
            custom();
            d.debris = !d.debris;
            return true;
        }

        if (rowHit(mouseX, mouseY, x, y + step * 2, w, compact() ? 24 : 38)) {
            custom();
            d.fog = !d.fog;
            return true;
        }

        if (rowHit(mouseX, mouseY, x, y + step * 3, w, compact() ? 24 : 38)) {
            custom();
            d.cinematicCloudShader = !d.cinematicCloudShader;
            return true;
        }

        if (rowHit(mouseX, mouseY, x, y + step * 4, w, compact() ? 24 : 38)) {
            custom();
            d.vignette = !d.vignette;
            return true;
        }

        if (rowHit(mouseX, mouseY, x, y + step * 5, w, compact() ? 24 : 38)) {
            custom();
            d.worldDarkness = !d.worldDarkness;
            return true;
        }

        if (rowHit(mouseX, mouseY, x, y + step * 6, w, compact() ? 24 : 38)) {
            activeSlider = Slider.DARKNESS;
            updateSlider(
                    Slider.DARKNESS,
                    mouseX,
                    x,
                    w
            );
            return true;
        }

        return false;
    }

    private boolean clickPerformance(
            double mouseX,
            double mouseY,
            int x,
            int y,
            int w
    ) {
        int step =
                compact()
                        ? 26 : 44;

        if (rowHit(mouseX, mouseY, x, y, w, compact() ? 24 : 38)) {
            activeSlider = Slider.RENDER_DISTANCE;
            updateSlider(
                    Slider.RENDER_DISTANCE,
                    mouseX,
                    x,
                    w
            );
            return true;
        }

        if (rowHit(mouseX, mouseY, x, y + step, w, compact() ? 24 : 38)) {
            activeSlider = Slider.CLOUD_DENSITY;
            updateSlider(
                    Slider.CLOUD_DENSITY,
                    mouseX,
                    x,
                    w
            );
            return true;
        }

        if (rowHit(mouseX, mouseY, x, y + step * 2, w, compact() ? 24 : 38)) {
            activeSlider = Slider.PARTICLE_DENSITY;
            updateSlider(
                    Slider.PARTICLE_DENSITY,
                    mouseX,
                    x,
                    w
            );
            return true;
        }

        if (rowHit(mouseX, mouseY, x, y + step * 3, w, compact() ? 24 : 38)) {
            activeSlider = Slider.DEBRIS_DENSITY;
            updateSlider(
                    Slider.DEBRIS_DENSITY,
                    mouseX,
                    x,
                    w
            );
            return true;
        }

        return false;
    }

    private boolean clickEffects(
            double mouseX,
            double mouseY,
            int x,
            int y,
            int w
    ) {
        ClientStormSettings.Data d =
                ClientStormSettings.get();

        int step =
                compact()
                        ? 25 : 38;

        if (rowHit(mouseX, mouseY, x, y, w, compact() ? 24 : 32)) {
            custom();
            d.lightningFlash = !d.lightningFlash;
            return true;
        }

        if (rowHit(mouseX, mouseY, x, y + step, w, compact() ? 24 : 32)) {
            custom();
            d.lightningShake = !d.lightningShake;
            return true;
        }

        if (rowHit(mouseX, mouseY, x, y + step * 2, w, compact() ? 24 : 32)) {
            activeSlider = Slider.SHAKE;
            updateSlider(
                    Slider.SHAKE,
                    mouseX,
                    x,
                    w
            );
            return true;
        }

        if (rowHit(mouseX, mouseY, x, y + step * 3, w, compact() ? 24 : 32)) {
            custom();
            d.stormSounds = !d.stormSounds;
            return true;
        }

        if (rowHit(mouseX, mouseY, x, y + step * 4, w, compact() ? 24 : 32)) {
            activeSlider = Slider.SOUND;
            updateSlider(
                    Slider.SOUND,
                    mouseX,
                    x,
                    w
            );
            return true;
        }

        if (rowHit(mouseX, mouseY, x, y + step * 5, w, compact() ? 24 : 32)) {
            activeSlider = Slider.FADE_IN;
            updateSlider(
                    Slider.FADE_IN,
                    mouseX,
                    x,
                    w
            );
            return true;
        }

        if (rowHit(mouseX, mouseY, x, y + step * 6, w, compact() ? 24 : 32)) {
            activeSlider = Slider.FADE_OUT;
            updateSlider(
                    Slider.FADE_OUT,
                    mouseX,
                    x,
                    w
            );
            return true;
        }

        if (rowHit(mouseX, mouseY, x, y + step * 7, w, compact() ? 24 : 38)) {
            d.coordinateInterference = !d.coordinateInterference;
            return true;
        }

        return false;
    }

    @Override
    public boolean mouseDragged(
            double mouseX,
            double mouseY,
            int button,
            double dragX,
            double dragY
    ) {
        if (
                button == 0
                        && activeSlider != null
        ) {
            int panelW =
                    Math.min(
                            780,
                            width - 30
                    );

            int panelX =
                    (width - panelW) / 2;

            int contentX =
                    panelX + 154;

            int x =
                    contentX + 22;

            int w =
                    panelW - 154 - 44;

            updateSlider(
                    activeSlider,
                    mouseX,
                    x,
                    w
            );

            ClientStormSettings.save();
            return true;
        }

        return super.mouseDragged(
                mouseX,
                mouseY,
                button,
                dragX,
                dragY
        );
    }

    @Override
    public boolean mouseReleased(
            double mouseX,
            double mouseY,
            int button
    ) {
        activeSlider = null;
        return super.mouseReleased(
                mouseX,
                mouseY,
                button
        );
    }

    private void updateSlider(
            Slider slider,
            double mouseX,
            int rowX,
            int rowW
    ) {
        ClientStormSettings.Data d =
                ClientStormSettings.get();

        int trackW = 150;
        int trackX =
                rowX + rowW - trackW - 64;

        float t =
                clamp01(
                        (
                                (float) mouseX
                                        - trackX
                        ) / trackW
                );

        custom();

        switch (slider) {
            case DARKNESS ->
                    d.darknessIntensity =
                            t * 1.25f;
            case RENDER_DISTANCE ->
                    d.renderDistanceChunks =
                            4
                                    + Math.round(
                                    t * 14f
                            );
            case CLOUD_DENSITY ->
                    d.cloudDensity =
                            0.15f
                                    + t * 1.05f;
            case PARTICLE_DENSITY ->
                    d.particleDensity =
                            t * 1.50f;
            case DEBRIS_DENSITY ->
                    d.debrisDensity =
                            t * 1.50f;
            case SHAKE ->
                    d.shakeIntensity =
                            t * 1.50f;
            case SOUND ->
                    d.soundVolume = t;
            case FADE_IN ->
                    d.fadeInSeconds =
                            Math.round(
                                    t * 60f
                            );
            case FADE_OUT ->
                    d.fadeOutSeconds =
                            Math.round(
                                    t * 60f
                            );
        }
    }

    private void custom() {
        ClientStormSettings.markCustom();
    }

    private static boolean rowHit(
            double mouseX,
            double mouseY,
            int x,
            int y,
            int w,
            int h
    ) {
        return inside(
                mouseX,
                mouseY,
                x,
                y,
                w,
                h
        );
    }

    private static boolean inside(
            double mouseX,
            double mouseY,
            int x,
            int y,
            int w,
            int h
    ) {
        return mouseX >= x
                && mouseX < x + w
                && mouseY >= y
                && mouseY < y + h;
    }

    private boolean compact() {
        return height < 400;
    }

    private static float clamp01(
            float value
    ) {
        return Math.max(
                0f,
                Math.min(
                        1f,
                        value
                )
        );
    }

    @Override
    public void onClose() {
        ClientStormSettings.save();
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    private enum Tab {
        GRAPHICS(
                "GRAPHICS",
                "Graphics",
                "Storm appearance and world rendering"
        ),
        PERFORMANCE(
                "PERFORMANCE",
                "Performance",
                "Cloud density, distance and particles"
        ),
        EFFECTS(
                "EFFECTS",
                "Effects & Audio",
                "Lightning, shake, sound and transitions"
        );

        private final String label;
        private final String title;
        private final String subtitle;

        Tab(
                String label,
                String title,
                String subtitle
        ) {
            this.label = label;
            this.title = title;
            this.subtitle = subtitle;
        }
    }

    private enum Slider {
        DARKNESS,
        RENDER_DISTANCE,
        CLOUD_DENSITY,
        PARTICLE_DENSITY,
        DEBRIS_DENSITY,
        SHAKE,
        SOUND,
        FADE_IN,
        FADE_OUT
    }
}
