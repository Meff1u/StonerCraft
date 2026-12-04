package net.meffiu.stonercraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/** A small bubble in bong water: wobbles up a little, grows, and pops on its last sprite. */
public class BubbleParticle extends SingleQuadParticle {
    private final SpriteSet sprites;

    protected BubbleParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, SpriteSet sprites) {
        super(level, x, y, z, sprites.first());
        this.sprites = sprites;
        this.xd = xd + (random.nextFloat() - 0.5f) * 0.01f;
        this.yd = yd + 0.01f + random.nextFloat() * 0.01f;
        this.zd = zd + (random.nextFloat() - 0.5f) * 0.01f;
        this.friction = 0.85f;
        this.gravity = 0.0f;
        this.hasPhysics = false;
        this.lifetime = 6 + random.nextInt(5);
        this.quadSize = 0.05f + random.nextFloat() * 0.03f;
        setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        if (!removed) {
            setSpriteFromAge(sprites);
        }
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z,
                double xAux, double yAux, double zAux, RandomSource random) {
            return new BubbleParticle(level, x, y, z, xAux, yAux, zAux, sprites);
        }
    }
}
