package net.lopymine.pe.compat.ip;

//? if inventory-particles {


import java.util.List;
import lombok.*;
import net.lopymine.ip.element.texture.ITexture;
import net.lopymine.ip.element.texture.provider.*;
import net.lopymine.pe.utils.EffectSprites;
import net.minecraft.util.RandomSource;

@Getter
@Setter
public class DynamicPotionTextureProvider extends RandomStaticTextureProvider {

	private final OneTimeTextureProvider oneTimeTextureProvider;
	private boolean enabled;
	private List<ITexture> frames = List.of();
	private String effectId = "";

	public DynamicPotionTextureProvider(OneTimeTextureProvider provider) {
		super(provider.getTextures(), provider.getAnimationSpeed(), provider.getLifeTime());
		this.oneTimeTextureProvider = provider;
		this.setTicks(provider.getTicks());
	}

	public boolean isVanillaWind() {
		return this.enabled && EffectSprites.isVanillaWindSelected(this.effectId);
	}

	public void setFrames(List<ITexture> frames) {
		this.frames = frames;
		this.updateFrame();
	}

	private void updateFrame() {
		if (this.frames.isEmpty()) {
			return;
		}
		int frame = (int) (this.getTicks() * this.frames.size() / Math.max(1, this.getLifeTime()));
		this.setCurrentTexture(this.frames.get(Math.min(frame, this.frames.size() - 1)));
	}

	@Override
	protected ITexture getTextureFromNotEmptyTextures(RandomSource random) {
		if (!this.enabled) {
			this.oneTimeTextureProvider.setTicks(this.getTicks());
			return this.oneTimeTextureProvider.getTexture(random);
		}
		this.updateFrame();
		return super.getTextureFromNotEmptyTextures(random);
	}

	@Override
	protected ITexture getInitializationTextureFromNotEmptyTextures(RandomSource random) {
		if (!this.enabled) {
			this.oneTimeTextureProvider.setTicks(this.getTicks());
			return this.oneTimeTextureProvider.getTexture(random);
		}
		return super.getInitializationTextureFromNotEmptyTextures(random);
	}

	@Override
	public boolean isShouldDead() {
		if (!this.enabled) {
			return this.oneTimeTextureProvider.isShouldDead();
		}
		return super.isShouldDead();
	}
}

//?}
