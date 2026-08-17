package com.BreadRes.DesertStorms.network;

import com.BreadRes.DesertStorms.DesertStorms;
import com.BreadRes.DesertStorms.logic.SandstormManager;
import com.BreadRes.DesertStorms.logic.SandstormPhase;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record UpdateSandstormPacket(SandstormPhase phase, float angle, int duration) implements CustomPacketPayload {
    public static final Type<UpdateSandstormPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(DesertStorms.MODID, "update_sandstorm"));
    public static final StreamCodec<ByteBuf, UpdateSandstormPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, p -> p.phase().ordinal(),
            ByteBufCodecs.FLOAT, UpdateSandstormPacket::angle,
            ByteBufCodecs.VAR_INT, UpdateSandstormPacket::duration,
            (phase, angle, duration) -> new UpdateSandstormPacket(SandstormPhase.values()[phase], angle, duration)
    );
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    public static void handle(UpdateSandstormPacket msg, IPayloadContext context) {
        SandstormManager.setPhase(msg.phase());
        SandstormManager.setAngle(msg.angle());
        SandstormManager.setDuration(msg.duration());
        SandstormManager.setActive(true);
    }
}
