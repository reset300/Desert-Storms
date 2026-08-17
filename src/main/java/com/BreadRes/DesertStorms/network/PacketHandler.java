package com.BreadRes.DesertStorms.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class PacketHandler {

    private static final String PROTOCOL = "2";

    private PacketHandler() {
    }

    @SubscribeEvent
    public static void register(
            RegisterPayloadHandlersEvent event
    ) {
        PayloadRegistrar registrar =
                event.registrar(PROTOCOL);

        registrar.playToClient(
                StartSandstormPacket.TYPE,
                StartSandstormPacket.STREAM_CODEC,
                StartSandstormPacket::handle
        );

        registrar.playToClient(
                UpdateSandstormPacket.TYPE,
                UpdateSandstormPacket.STREAM_CODEC,
                UpdateSandstormPacket::handle
        );

        registrar.playToClient(
                StopSandstormPacket.TYPE,
                StopSandstormPacket.STREAM_CODEC,
                StopSandstormPacket::handle
        );

        registrar.playToClient(
                LightningShakePacket.TYPE,
                LightningShakePacket.STREAM_CODEC,
                LightningShakePacket::handle
        );

        registrar.playToClient(
                LightningFlashPacket.TYPE,
                LightningFlashPacket.STREAM_CODEC,
                LightningFlashPacket::handle
        );

        registrar.playToClient(
                PhaseChangePacket.TYPE,
                PhaseChangePacket.STREAM_CODEC,
                PhaseChangePacket::handle
        );

        registrar.playToClient(
                StormVisualPulsePacket.TYPE,
                StormVisualPulsePacket.STREAM_CODEC,
                StormVisualPulsePacket::handle
        );

        registrar.playToClient(
                StormWarningPacket.TYPE,
                StormWarningPacket.STREAM_CODEC,
                StormWarningPacket::handle
        );
    }

    public static void sendToClient(
            ServerPlayer player,
            CustomPacketPayload payload
    ) {
        PacketDistributor.sendToPlayer(
                player,
                payload
        );
    }

    public static void sendToAll(
            CustomPacketPayload payload
    ) {
        PacketDistributor.sendToAllPlayers(
                payload
        );
    }
}
