package com.BreadRes.DesertStorms.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import org.jetbrains.annotations.Nullable;

public final class StormStreakParticle extends WindDrivenStormParticle {

    private StormStreakParticle(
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
                0.20f + level.random.nextFloat() * 0.20f,
                16 + level.random.nextInt(12),
                0.34f + level.random.nextFloat() * 0.16f,
                0.0011,
                0.00015,
                0.992,
                0.0028
        );

        this.roll =
                level.random.nextFloat()
                        * 6.2831855f;

        this.oRoll = this.roll;

        this.setColor(
                0.90f,
                0.64f,
                0.29f
        );
    }

    @Override
    protected void updateVisuals(float life) {
        super.updateVisuals(life);

        this.oRoll = this.roll;
        this.roll +=
                0.012f
                        + (float) Math.min(
                        0.035,
                        Math.abs(this.xd + this.zd) * 0.035
                );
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
            return new StormStreakParticle(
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
