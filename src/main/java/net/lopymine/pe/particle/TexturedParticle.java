package net.lopymine.pe.particle;

import lombok.*;
import net.minecraft.client.particle.*;
import net.minecraft.client.multiplayer.ClientLevel;

import net.minecraft.util.RandomSource;

@Setter
@Getter
public class TexturedParticle extends SpellParticle {

	private int holderColor;
	private boolean animated;

	protected TexturedParticle(ClientLevel clientWorld, double d, double e, double f, double g, double h, double i, SpriteSet spriteProvider, RandomSource random) {
		super(clientWorld, d, e, f, g, h, i, spriteProvider);
		super.setSprite(spriteProvider.get(random));
	}

	@Override
	public void setColor(float red, float green, float blue) {

	}

	@Override
	public void setSpriteFromAge(SpriteSet spriteSet) {
		if (this.animated) {
			super.setSpriteFromAge(spriteSet);
		}
	}

	@Override
	public void setAlpha(float alpha) {
		super.setAlpha(alpha);
	}

	@Override
	public void tick() {
		super.tick();
	}
}
