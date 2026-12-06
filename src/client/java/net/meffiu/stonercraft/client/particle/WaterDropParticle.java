package net.meffiu.stonercraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/** A drop from the watering can's rose: flies along its arc and splashes where it lands (gravity matches WateringCanItem). */
public class WaterDropParticle extends SingleQuadParticle {
    private final SpriteSet sprites;

    protected WaterDropParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, SpriteSet sprites) {
        super(level, x, y, z, sprites.first());
        this.sprites = sprites;
        // A plain throw: WateringCanItem aims the speed at where the drop should land, so no drag and fixed gravity
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.friction = 1.0f;
        this.gravity = 0.9f;
        this.lifetime = 24 + random.nextInt(8);
        this.quadSize = 0.06f + random.nextFloat() * 0.03f;
        setSize(0.02f, 0.02f);
        setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        if (removed) {
            return;
        }
        if (onGround) {
            level.addParticle(ParticleTypes.SPLASH, x, y, z, 0.0, 0.0, 0.0);
            remove();
            return;
        }
        setSpriteFromAge(sprites);
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z,
                double xAux, double yAux, double zAux, RandomSource random) {
            return new WaterDropParticle(level, x, y, z, xAux, yAux, zAux, sprites);
        }
    }
}
