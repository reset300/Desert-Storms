package com.BreadRes.DesertStorms.network;

import com.BreadRes.DesertStorms.DesertStorms;
import com.BreadRes.DesertStorms.client.SandstormClientEffects;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record StopSandstormPacket() implements CustomPacketPayload {
    public static final Type<StopSandstormPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(DesertStorms.MODID, "stop_sandstorm"));
    public static final StreamCodec<ByteBuf, StopSandstormPacket> STREAM_CODEC = StreamCodec.unit(new StopSandstormPacket());
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    public static void handle(StopSandstormPacket msg, IPayloadContext context) { SandstormClientEffects.handleStop(); }
}
