package com.BreadRes.DesertStorms.client.gui;

import com.BreadRes.DesertStorms.DesertStorms;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(
        modid = DesertStorms.MODID,
        value = Dist.CLIENT,
        bus = EventBusSubscriber.Bus.GAME
)
public final class StormSettingsButtonHandler {

    private StormSettingsButtonHandler() {
    }

    @SubscribeEvent
    public static void onScreenInit(
            ScreenEvent.Init.Post event
    ) {
        if (
                !(event.getScreen()
                        instanceof PauseScreen)
        ) {
            return;
        }

        Minecraft mc =
                Minecraft.getInstance();

        int width =
                mc.getWindow()
                        .getGuiScaledWidth();

        Button button =
                Button.builder(
                                Component.literal(
                                                "DESERT STORMS"
                                        )
                                        .withStyle(
                                                ChatFormatting.GOLD,
                                                ChatFormatting.BOLD
                                        ),
                                pressed ->
                                        mc.setScreen(
                                                new StormSettingsScreen(
                                                        event.getScreen()
                                                )
                                        )
                        )
                        .bounds(
                                width - 128,
                                8,
                                118,
                                20
                        )
                        .build();

        event.addListener(button);
    }
}
