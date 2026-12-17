package net.lopymine.pe.mixin.ip;

//? if inventory-particles {

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import net.lopymine.ip.InventoryParticles;
import net.lopymine.ip.config.particle.ParticleConfig;
import net.lopymine.ip.element.controller.color.ColorController;
import net.lopymine.ip.element.mod.InventoryParticle;
import net.lopymine.ip.element.mod.spawner.ParticleSpawner;
import net.lopymine.ip.element.mod.spawner.context.ParticleSpawnContext;
import net.lopymine.ip.resourcepack.manager.ParticlesConfigsManager;
import net.lopymine.pe.compat.PotionParticleConfigs;
import net.lopymine.pe.compat.ip.DynamicPotionTextureProvider;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleSpawner.class)
public class ParticleSpawnerMixin {

	@Inject(at = @At("TAIL"), method = "setParticleColorController", remap = false)
	private void updateTextureRightNow(InventoryParticle particle, ParticleSpawnContext context, CallbackInfo ci) {
		ColorController<InventoryParticle> controller = particle.getColorController();
		if (controller == null) {
			return;
		}
		controller.tick(particle);
	}

	@WrapOperation(at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"), method = "createParticles(ILnet/lopymine/ip/element/mod/spawner/context/ParticleSpawnContext;Ljava/util/function/Consumer;)Ljava/util/List;", remap = false)
	private boolean swapWindParticle(List<InventoryParticle> instance, Object element, Operation<Boolean> original, @Local(argsOnly = true) ParticleSpawnContext context) {
		return original.call(instance, particleEffects$getWindParticle((InventoryParticle) element, context));
	}

	@Unique
	private static InventoryParticle particleEffects$getWindParticle(InventoryParticle particle, ParticleSpawnContext context) {
		if (!(particle.getTextureProvider() instanceof DynamicPotionTextureProvider provider) || !provider.isVanillaWind()) {
			return particle;
		}

		List<ParticleConfig> configs = ParticlesConfigsManager.REGISTERED_CONFIGS.get(ParticlesConfigsManager.getParticleConfigId(InventoryParticles.id(PotionParticleConfigs.WIND_CONFIG_PATH)));
		if (configs == null || configs.isEmpty()) {
			return particle;
		}

		InventoryParticle windParticle = configs.get(configs.size() - 1).createParticle(context);
		windParticle.setX(particle.getX());
		windParticle.setLastX(particle.getX());
		windParticle.setY(particle.getY());
		windParticle.setLastY(particle.getY());
		return windParticle;
	}

}
//?}
