package com.cukkoo.purrprise.client.particle;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.SimpleParticleType;

public class ConfettiParticle extends SpriteBillboardParticle {
    private static final float[][] PALETTE = new float[][] {
            { 1.00f, 0.24f, 0.36f }, // Canli kirmizi
            { 1.00f, 0.84f, 0.16f }, // Altin sari
            { 0.20f, 0.86f, 0.98f }, // Turkuaz
            { 1.00f, 0.48f, 0.82f }, // Pembe
            { 0.45f, 0.95f, 0.38f }, // Fistik yesili
            { 0.72f, 0.44f, 1.00f }  // Mor
    };

    private final float spinSpeed;
    private final float swayOffset;

    protected ConfettiParticle(ClientWorld world, double x, double y, double z, SpriteProvider sprites) {
        super(world, x, y, z, 0.0, 0.0, 0.0);
        this.setSprite(sprites);

        // Kutudan yukari ve disari dogru patlama hareketi
        double angle = this.random.nextDouble() * Math.PI * 2.0;
        double hSpeed = 0.06 + this.random.nextDouble() * 0.14;
        this.velocityX = Math.cos(angle) * hSpeed;
        this.velocityY = 0.24 + this.random.nextDouble() * 0.18;
        this.velocityZ = Math.sin(angle) * hSpeed;

        float[] rgb = PALETTE[this.random.nextInt(PALETTE.length)];
        this.setColor(rgb[0], rgb[1], rgb[2]);

        this.scale = 0.075f + this.random.nextFloat() * 0.045f;
        this.maxAge = 48 + this.random.nextInt(32);
        this.gravityStrength = 0.22f;
        this.collidesWithWorld = true;

        this.angle = this.random.nextFloat() * 6.283f;
        this.prevAngle = this.angle;
        this.spinSpeed = (this.random.nextBoolean() ? 1.0f : -1.0f) * (0.14f + this.random.nextFloat() * 0.18f);
        this.swayOffset = this.random.nextFloat() * 20.0f;
    }

    @Override
    public void tick() {
        this.prevAngle = this.angle;
        super.tick();
        if (!this.onGround) {
            this.angle += this.spinSpeed;
            this.velocityX *= 0.93;
            this.velocityZ *= 0.93;
            this.velocityX += Math.sin((this.age + this.swayOffset) * 0.32) * 0.0065;
            this.velocityZ += Math.cos((this.age + this.swayOffset) * 0.32) * 0.0065;
            if (this.velocityY < -0.042) {
                this.velocityY = -0.042;
            }
        } else {
            this.velocityX = 0.0;
            this.velocityZ = 0.0;
        }
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_OPAQUE;
    }

    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider sprites;

        public Factory(SpriteProvider sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType parameters, ClientWorld world,
                                       double x, double y, double z,
                                       double velocityX, double velocityY, double velocityZ) {
            return new ConfettiParticle(world, x, y, z, this.sprites);
        }
    }
}