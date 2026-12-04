package net.meffiu.stonercraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * A soft puff of smoke or vapour: keeps the velocity it was sent with (exhaled smoke drifts out of the mouth),
 * slows down, rises, grows and fades out while its sprites break up.
 */
public class SmokePuffParticle extends SingleQuadParticle {
    private final SpriteSet sprites;
    private final float startAlpha;
    private final float startSize;
    private final float growth;

    protected SmokePuffParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd,
            SpriteSet sprites, Style style) {
        super(level, x, y, z, sprites.first());
        this.sprites = sprites;
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.friction = style.friction;
        this.gravity = -style.lift;
        this.speedUpWhenYMotionIsBlocked = true;
        this.lifetime = style.minLifetime + random.nextInt(style.extraLifetime + 1);
        float shade = 1.0f - random.nextFloat() * 0.08f;
        this.rCol = style.red * shade;
        this.gCol = style.green * shade;
        this.bCol = style.blue * shade;
        this.startAlpha = style.alpha;
        this.alpha = style.alpha;
        this.startSize = style.size * (0.85f + random.nextFloat() * 0.3f);
        this.quadSize = startSize;
        this.growth = style.growth;
        this.roll = random.nextFloat() * Mth.TWO_PI;
        this.oRoll = roll;
        setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        if (removed) {
            return;
        }
        float life = (float) age / lifetime;
        quadSize = startSize * (1.0f + growth * life);
        // Full strength for the first half, then fades out
        alpha = startAlpha * Math.min(1.0f, 2.0f * (1.0f - life));
        oRoll = roll;
        roll += 0.01f;
        setSpriteFromAge(sprites);
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    /** How a kind of puff looks and moves; colours multiply the light grey sprites. */
    public record Style(float red, float green, float blue, float alpha, float size, float growth,
            int minLifetime, int extraLifetime, float friction, float lift) {
        public static final Style SMOKE = new Style(1.0f, 1.0f, 1.0f, 0.85f, 0.14f, 1.4f, 40, 25, 0.94f, 0.0015f);
        public static final Style DIRTY_SMOKE = SMOKE.tinted(0.55f, 0.55f, 0.58f);
        public static final Style LARGE_SMOKE = new Style(1.0f, 1.0f, 1.0f, 0.8f, 0.2f, 2.0f, 55, 30, 0.945f, 0.0012f);
        public static final Style HUGE_SMOKE = new Style(1.0f, 1.0f, 1.0f, 0.8f, 0.26f, 2.8f, 70, 35, 0.95f, 0.001f);
        public static final Style HUGE_DIRTY_SMOKE = HUGE_SMOKE.tinted(0.55f, 0.55f, 0.58f);
        public static final Style VAPOUR = new Style(1.0f, 1.0f, 1.0f, 0.65f, 0.17f, 1.8f, 35, 20, 0.93f, 0.001f);

        private Style tinted(float r, float g, float b) {
            return new Style(r, g, b, alpha, size, growth, minLifetime, extraLifetime, friction, lift);
        }
    }

    public record Provider(SpriteSet sprites, Style style) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z,
                double xAux, double yAux, double zAux, RandomSource random) {
            return new SmokePuffParticle(level, x, y, z, xAux, yAux, zAux, sprites, style);
        }
    }
}
