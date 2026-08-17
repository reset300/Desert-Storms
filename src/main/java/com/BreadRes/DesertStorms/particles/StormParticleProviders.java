package com.BreadRes.DesertStorms.particles;

import com.BreadRes.DesertStorms.DesertStorms;
import com.BreadRes.DesertStorms.registry.ModParticles;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

@EventBusSubscriber(
        modid = DesertStorms.MODID,
        value = Dist.CLIENT,
        bus = EventBusSubscriber.Bus.MOD
)
public final class StormParticleProviders {

    private StormParticleProviders() {
    }

    @SubscribeEvent
    public static void registerParticleProviders(
            RegisterParticleProvidersEvent event
    ) {
        event.registerSpriteSet(
                ModParticles.STORM_GRAIN.get(),
                StormGrainParticle.Provider::new
        );

        event.registerSpriteSet(
                ModParticles.STORM_STREAK.get(),
                StormStreakParticle.Provider::new
        );

        event.registerSpriteSet(
                ModParticles.STORM_CLUMP.get(),
                StormClumpParticle.Provider::new
        );
    }
}
