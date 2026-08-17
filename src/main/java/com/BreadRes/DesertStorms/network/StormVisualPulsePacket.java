package com.BreadRes.DesertStorms.network;

import com.BreadRes.DesertStorms.DesertStorms;
import com.BreadRes.DesertStorms.client.StormAtmosphereController;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record StormVisualPulsePacket(
        float strength,
        int duration,
        long seed
) implements CustomPacketPayload {

    public static final Type<StormVisualPulsePacket> TYPE =
            new Type<>(
                    ResourceLocation.fromNamespaceAndPath(
                            DesertStorms.MODID,
                            "storm_visual_pulse"
                    )
            );

    public static final StreamCodec<ByteBuf, StormVisualPulsePacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.FLOAT,
                    StormVisualPulsePacket::strength,
                    ByteBufCodecs.VAR_INT,
                    StormVisualPulsePacket::duration,
                    ByteBufCodecs.VAR_LONG,
                    StormVisualPulsePacket::seed,
                    StormVisualPulsePacket::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(
            StormVisualPulsePacket msg,
            IPayloadContext context
    ) {
        StormAtmosphereController.triggerNetworkGust(
                msg.strength(),
                msg.duration(),
                msg.seed()
        );
    }
}
