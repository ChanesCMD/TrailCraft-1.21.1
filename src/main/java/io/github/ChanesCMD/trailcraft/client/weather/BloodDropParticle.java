package io.github.ChanesCMD.trailcraft.client.weather;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/** Мелкая капля крови: падает вниз с ускорением, быстро исчезает. */
public class BloodDropParticle extends TextureSheetParticle {
    protected BloodDropParticle(ClientLevel level, double x, double y, double z,
                                double xd, double yd, double zd, SpriteSet sprites) {
        super(level, x, y, z);
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.gravity = 0.75f;
        this.friction = 0.98f;
        this.hasPhysics = false;
        this.lifetime = 14 + random.nextInt(10);
        this.quadSize = 0.04f + random.nextFloat() * 0.025f;
        this.rCol = 0.62f;
        this.gCol = 0.045f;
        this.bCol = 0.04f;
        this.alpha = 0.92f;
        pickSprite(sprites);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double xd, double yd, double zd) {
            return new BloodDropParticle(level, x, y, z, xd, yd, zd, sprites);
        }
    }
}
