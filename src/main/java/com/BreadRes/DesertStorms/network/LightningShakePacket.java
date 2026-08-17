package com.BreadRes.DesertStorms.network;

import com.BreadRes.DesertStorms.DesertStorms;
import com.BreadRes.DesertStorms.client.SandstormClientEffects;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record LightningShakePacket(float intensity, int duration) implements CustomPacketPayload {
    public static final Type<LightningShakePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(DesertStorms.MODID, "lightning_shake"));
    public static final StreamCodec<ByteBuf, LightningShakePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, LightningShakePacket::intensity,
            ByteBufCodecs.VAR_INT, LightningShakePacket::duration,
            LightningShakePacket::new
    );
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    public static void handle(LightningShakePacket msg, IPayloadContext context) { SandstormClientEffects.triggerLightningShake(msg.intensity(), msg.duration()); }
}
