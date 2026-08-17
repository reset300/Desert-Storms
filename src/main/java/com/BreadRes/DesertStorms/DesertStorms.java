package com.BreadRes.DesertStorms;

import com.BreadRes.DesertStorms.commands.SandstormCommand;
import com.BreadRes.DesertStorms.commands.ScreenShakeTestCommand;
import com.BreadRes.DesertStorms.config.StormConfig;
import com.BreadRes.DesertStorms.logic.SandstormManager;
import com.BreadRes.DesertStorms.network.PacketHandler;
import com.BreadRes.DesertStorms.registry.ModSoundEvents;
import com.BreadRes.DesertStorms.registry.ModParticles;
import com.BreadRes.DesertStorms.registry.ModBlocks;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@Mod(DesertStorms.MODID)
public final class DesertStorms {
    public static final String MODID = "desertstorms";

    public DesertStorms(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, StormConfig.SPEC);

        ModSoundEvents.SOUND_EVENTS.register(modBus);
        ModParticles.PARTICLE_TYPES.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        modBus.register(PacketHandler.class);
        NeoForge.EVENT_BUS.register(this);
        NeoForge.EVENT_BUS.register(SandstormManager.class);
        NeoForge.EVENT_BUS.register(PlayerJoinHandler.class);
    }

    @SubscribeEvent
    public void onCommandRegister(RegisterCommandsEvent event) {
        SandstormCommand.register(event.getDispatcher());
        ScreenShakeTestCommand.register(event.getDispatcher());
    }

    public static final class PlayerJoinHandler {
        @SubscribeEvent
        public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getEntity() instanceof ServerPlayer player) {
                SandstormManager.syncStormStateWithPlayer(player);
            }
        }
    }
}
