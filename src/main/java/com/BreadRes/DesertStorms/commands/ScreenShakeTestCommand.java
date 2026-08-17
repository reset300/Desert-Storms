package com.BreadRes.DesertStorms.commands;

import com.BreadRes.DesertStorms.network.LightningShakePacket;
import com.BreadRes.DesertStorms.network.PacketHandler;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class ScreenShakeTestCommand {
    private ScreenShakeTestCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("testshake")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("intensity", FloatArgumentType.floatArg(0.05f, 10.0f))
                        .then(Commands.argument("duration", IntegerArgumentType.integer(1, 200))
                                .executes(ctx -> run(ctx.getSource(),
                                        FloatArgumentType.getFloat(ctx, "intensity"),
                                        IntegerArgumentType.getInteger(ctx, "duration")))))
                .executes(ctx -> run(ctx.getSource(), 2.0f, 30)));
    }

    private static int run(CommandSourceStack source, float intensity, int duration) {
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (Exception ignored) {
            source.sendFailure(Component.literal("This command must be run by a player."));
            return 0;
        }

        PacketHandler.sendToClient(player, new LightningShakePacket(intensity, duration));
        source.sendSuccess(() -> Component.translatable(
                "desertstorms.command.shake.success", intensity, duration).withStyle(ChatFormatting.GOLD), false);
        return 1;
    }
}
