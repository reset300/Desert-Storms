package com.BreadRes.DesertStorms.network;

import com.BreadRes.DesertStorms.DesertStorms;
import com.BreadRes.DesertStorms.client.SandstormClientEffects;
import com.BreadRes.DesertStorms.logic.SandstormPhase;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PhaseChangePacket(SandstormPhase phase) implements CustomPacketPayload {
    public static final Type<PhaseChangePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(DesertStorms.MODID, "phase_change"));
    public static final StreamCodec<ByteBuf, PhaseChangePacket> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(
            i -> new PhaseChangePacket(SandstormPhase.values()[i]),
            p -> p.phase().ordinal()
    );
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    public static void handle(PhaseChangePacket msg, IPayloadContext context) { SandstormClientEffects.handlePhaseChange(msg.phase()); }
}
