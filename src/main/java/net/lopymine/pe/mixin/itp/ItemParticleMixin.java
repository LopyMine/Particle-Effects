package net.lopymine.pe.mixin.itp;

//? if item-particles {

import java.util.List;
import net.lopymine.itp.ItemParticles;
import net.lopymine.itp.config.particle.ParticleConfig;
import net.lopymine.itp.element.controller.color.ColorController;
import net.lopymine.itp.manager.ItemParticleManager.ItemParticleRequest;
import net.lopymine.itp.particle.ItemParticle;
import net.lopymine.itp.resourcepack.manager.ParticlesConfigsManager;
import net.lopymine.pe.compat.*;
import net.lopymine.pe.compat.itp.*;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemParticle.class)
public class ItemParticleMixin implements IItemPotionParticle {

	@Unique
	private boolean particleEffects$bl = false;

	@Unique
	@Nullable
	private Integer particleEffects$lastColor;

	@Inject(at = @At("RETURN"), method = "create(Lnet/lopymine/itp/manager/ItemParticleManager$ItemParticleRequest;DDD)Lnet/lopymine/itp/particle/ItemParticle;", remap = false, cancellable = true)
	private static void markPotionParticle(ItemParticleRequest request, double x, double y, double z, CallbackInfoReturnable<ItemParticle> cir) {
		ItemParticle particle = cir.getReturnValue();
		if (particle == null || !(request.getConfig() instanceof IPotionParticleThing thing) || !thing.particleEffects$get()) {
			return;
		}
		((IItemPotionParticle) particle).particleEffects$set(true);

		ColorController<ItemParticle> controller = particle.getColorController();
		if (controller != null) {
			controller.tick(particle);
		}

		if (particle.getTextureProvider() instanceof DynamicPotionTextureProvider provider && provider.isVanillaWind()) {
			ItemParticle windParticle = particleEffects$createWindParticle(request, x, y, z);
			if (windParticle != null) {
				cir.setReturnValue(windParticle);
			}
		}
	}

	@Unique
	@Nullable
	private static ItemParticle particleEffects$createWindParticle(ItemParticleRequest request, double x, double y, double z) {
		List<ParticleConfig> configs = ParticlesConfigsManager.REGISTERED_CONFIGS.get(ParticlesConfigsManager.getParticleConfigId(ItemParticles.id(PotionParticleConfigs.WIND_CONFIG_PATH)));
		if (configs == null || configs.isEmpty()) {
			return null;
		}

		ItemParticleRequest windRequest = new ItemParticleRequest();
		windRequest.setContext(request.getContext());
		windRequest.setConfig(configs.get(configs.size() - 1));
		return windRequest.create(x, y, z);
	}

	@Override
	public boolean particleEffects$get() {
		return this.particleEffects$bl;
	}

	@Override
	public void particleEffects$set(boolean bl) {
		this.particleEffects$bl = bl;
	}

	@Override
	public @Nullable Integer particleEffects$getLastColor() {
		return this.particleEffects$lastColor;
	}

	@Override
	public void particleEffects$setLastColor(int color) {
		this.particleEffects$lastColor = color;
	}
}
//?}
