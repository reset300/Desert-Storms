package com.BreadRes.DesertStorms.registry;

import com.BreadRes.DesertStorms.DesertStorms;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModParticles {

    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(
                    BuiltInRegistries.PARTICLE_TYPE,
                    DesertStorms.MODID
            );

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> STORM_GRAIN =
            PARTICLE_TYPES.register(
                    "storm_grain",
                    () -> new SimpleParticleType(false)
            );

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> STORM_STREAK =
            PARTICLE_TYPES.register(
                    "storm_streak",
                    () -> new SimpleParticleType(false)
            );

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> STORM_CLUMP =
            PARTICLE_TYPES.register(
                    "storm_clump",
                    () -> new SimpleParticleType(false)
            );

    private ModParticles() {
    }
}
