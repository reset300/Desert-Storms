package com.BreadRes.DesertStorms.network;

import com.BreadRes.DesertStorms.DesertStorms;
import com.BreadRes.DesertStorms.client.StormWarningController;
import com.BreadRes.DesertStorms.logic.SandstormManager;
import com.BreadRes.DesertStorms.logic.SandstormPhase;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record StormWarningPacket(
        SandstormPhase phase,
        float angle,
        int duration
) implements CustomPacketPayload {

    public static final Type<StormWarningPacket> TYPE =
            new Type<>(
                    ResourceLocation.fromNamespaceAndPath(
                            DesertStorms.MODID,
                            "storm_warning"
                    )
            );

    public static final StreamCodec<ByteBuf, StormWarningPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    packet -> packet.phase().ordinal(),
                    ByteBufCodecs.FLOAT,
                    StormWarningPacket::angle,
                    ByteBufCodecs.VAR_INT,
                    StormWarningPacket::duration,
                    (phase, angle, duration) ->
                            new StormWarningPacket(
                                    SandstormPhase.values()[phase],
                                    angle,
                                    duration
                            )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(
            StormWarningPacket msg,
            IPayloadContext context
    ) {
        SandstormManager.setPhase(
                msg.phase()
        );

        SandstormManager.setAngle(
                msg.angle()
        );

        StormWarningController.trigger(
                msg.phase(),
                msg.duration()
        );
    }
}
