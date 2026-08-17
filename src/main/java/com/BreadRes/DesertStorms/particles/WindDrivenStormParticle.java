package com.BreadRes.DesertStorms.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;

public abstract class WindDrivenStormParticle extends TextureSheetParticle {

    protected final SpriteSet sprites;
    protected final float baseAlpha;
    protected final float fadeInFraction;
    protected final float fadeOutFraction;
    protected final double turbulence;
    protected final double lift;
    protected final double drag;
    protected final double windAcceleration;
    protected final float baseSize;

    protected WindDrivenStormParticle(
            ClientLevel level,
            double x,
            double y,
            double z,
            double xSpeed,
            double ySpeed,
            double zSpeed,
            SpriteSet sprites,
            float size,
            int lifetime,
            float alpha,
            double turbulence,
            double lift,
            double drag,
            double windAcceleration
    ) {
        super(level, x, y, z);

        this.sprites = sprites;
        this.baseSize = size;
        this.quadSize = size;
        this.lifetime = lifetime;
        this.baseAlpha = alpha;
        this.fadeInFraction = 0.10f;
        this.fadeOutFraction = 0.34f;
        this.turbulence = turbulence;
        this.lift = lift;
        this.drag = drag;
        this.windAcceleration = windAcceleration;

        this.gravity = 0f;
        this.hasPhysics = false;

        this.xd = xSpeed;
        this.yd = ySpeed;
        this.zd = zSpeed;

        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }

        float life = this.age / (float) this.lifetime;

        double phase =
                this.age * 0.37
                        + this.x * 0.19
                        + this.z * 0.23;

        this.xd += Math.sin(phase) * this.turbulence;
        this.zd += Math.cos(phase * 0.83) * this.turbulence;
        this.yd += this.lift + Math.sin(phase * 0.61) * this.turbulence * 0.28;

        double horizontalSpeed =
                Math.sqrt(
                        this.xd * this.xd
                                + this.zd * this.zd
                );

        if (horizontalSpeed > 0.0001) {
            this.xd +=
                    this.xd / horizontalSpeed
                            * this.windAcceleration;

            this.zd +=
                    this.zd / horizontalSpeed
                            * this.windAcceleration;
        }

        this.move(
                this.xd,
                this.yd,
                this.zd
        );

        this.xd *= this.drag;
        this.yd *= 0.985;
        this.zd *= this.drag;

        float fadeIn =
                Mth.clamp(
                        life / this.fadeInFraction,
                        0f,
                        1f
                );

        float fadeOut =
                Mth.clamp(
                        (1f - life) / this.fadeOutFraction,
                        0f,
                        1f
                );

        float pulse =
                0.88f
                        + 0.12f
                        * Mth.sin(
                        this.age * 0.48f
                                + (float) this.x
                );

        this.alpha =
                this.baseAlpha
                        * fadeIn
                        * fadeOut
                        * pulse;

        this.setSpriteFromAge(this.sprites);

        updateVisuals(life);
    }

    protected void updateVisuals(float life) {
        this.quadSize =
                this.baseSize
                        * (
                        0.90f
                                + life * 0.22f
                );
    }
}
