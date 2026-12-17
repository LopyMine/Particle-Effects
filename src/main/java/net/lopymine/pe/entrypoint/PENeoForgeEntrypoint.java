package net.lopymine.pe.entrypoint;

//? if neoforge {
/*import net.lopymine.pe.ParticleEffects;

import net.lopymine.pe.manager.ParticleEffectsManager;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(ParticleEffects.MOD_ID)
public class PENeoForgeEntrypoint {

	public PENeoForgeEntrypoint(IEventBus eventBus) {
		ParticleEffectsManager.PARTICLES_REGISTER.register(eventBus);
		eventBus.addListener(ParticleEffectsManager::onCommonSetup);
		//? if >=26.4 {
		ParticleEffectsManager.PARTICLE_PROVIDERS_REGISTER.register(eventBus);
		//?} else {
		/^eventBus.addListener(ParticleEffectsManager::registerParticleFactories);
		^///?}
		ParticleEffects.onInitialize();
		ParticleEffectsManager.registerParticleTypes();
	}

}

*///?}
