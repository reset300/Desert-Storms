package com.BreadRes.DesertStorms.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import org.jetbrains.annotations.Nullable;

public final class StormClumpParticle extends WindDrivenStormParticle {

    private StormClumpParticle(
            ClientLevel level,
            double x,
            double y,
            double z,
            double xSpeed,
            double ySpeed,
            double zSpeed,
            SpriteSet sprites
    ) {
        super(
                level,
                x,
                y,
                z,
                xSpeed,
                ySpeed,
                zSpeed,
                sprites,
                0.55f + level.random.nextFloat() * 0.65f,
                36 + level.random.nextInt(28),
                0.16f + level.random.nextFloat() * 0.12f,
                0.0024,
                0.0014,
                0.972,
                0.0006
        );

        this.roll =
                level.random.nextFloat()
                        * 6.2831855f;

        this.oRoll = this.roll;

        float warmth =
                level.random.nextFloat();

        this.setColor(
                0.66f + warmth * 0.12f,
                0.43f + warmth * 0.08f,
                0.20f
        );
    }

    @Override
    protected void updateVisuals(float life) {
        this.quadSize =
                this.baseSize
                        * (
                        0.82f
                                + life * 0.54f
                );

        this.oRoll = this.roll;
        this.roll += 0.0035f;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static final class Provider implements ParticleProvider<SimpleParticleType> {

        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public @Nullable Particle createParticle(
                SimpleParticleType type,
                ClientLevel level,
                double x,
                double y,
                double z,
                double xSpeed,
                double ySpeed,
                double zSpeed
        ) {
            return new StormClumpParticle(
                    level,
                    x,
                    y,
                    z,
                    xSpeed,
                    ySpeed,
                    zSpeed,
                    this.sprites
            );
        }
    }
}
