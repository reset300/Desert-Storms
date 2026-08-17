package com.BreadRes.DesertStorms.network;

import com.BreadRes.DesertStorms.DesertStorms;
import com.BreadRes.DesertStorms.client.SandstormClientEffects;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record LightningFlashPacket(int duration) implements CustomPacketPayload {
    public static final Type<LightningFlashPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(DesertStorms.MODID, "lightning_flash"));
    public static final StreamCodec<ByteBuf, LightningFlashPacket> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(LightningFlashPacket::new, LightningFlashPacket::duration);
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    public static void handle(LightningFlashPacket msg, IPayloadContext context) { SandstormClientEffects.triggerLightningFlash(msg.duration()); }
}
