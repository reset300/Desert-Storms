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

public record StartSandstormPacket(SandstormPhase phase, float angle, int duration) implements CustomPacketPayload {
    public static final Type<StartSandstormPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(DesertStorms.MODID, "start_sandstorm"));
    public static final StreamCodec<ByteBuf, StartSandstormPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, p -> p.phase().ordinal(),
            ByteBufCodecs.FLOAT, StartSandstormPacket::angle,
            ByteBufCodecs.VAR_INT, StartSandstormPacket::duration,
            (phase, angle, duration) -> new StartSandstormPacket(SandstormPhase.values()[phase], angle, duration)
    );
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    public static void handle(StartSandstormPacket msg, IPayloadContext context) {
        SandstormClientEffects.handleStart(msg.phase(), msg.angle(), msg.duration());
    }
}
