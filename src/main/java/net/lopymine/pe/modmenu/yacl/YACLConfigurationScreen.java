package net.lopymine.pe.modmenu.yacl;

import dev.isxander.yacl3.api.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;

import net.lopymine.pe.ParticleEffects;
import net.lopymine.pe.client.ParticleEffectsClient;
import net.lopymine.pe.config.ParticleEffectsConfig;
import net.lopymine.pe.manager.ParticleEffectsManager;
import net.lopymine.pe.modmenu.yacl.simple.*;
import net.lopymine.pe.utils.ModMenuUtils;

import java.util.Collection;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

public class YACLConfigurationScreen {

	private static final Function<Boolean, Component> ENABLED_OR_DISABLE_FORMATTER = ModMenuUtils.getEnabledOrDisabledFormatter();
	private static final Function<Boolean, Component> MOD_OR_VANILLA_FORMATTER = ModMenuUtils.getModOrVanillaFormatter();

	private YACLConfigurationScreen() {
		throw new IllegalStateException("Screen class");
	}

	public static Screen createScreen(Screen parent) {
		ParticleEffectsConfig defConfig = new ParticleEffectsConfig();
		ParticleEffectsConfig config = ParticleEffects.getConfig();

		return SimpleYACLScreenBuilder.startBuilder(parent, config::save)
				.categories(getGeneralCategory(defConfig, config), getVanillaParticlesCategory(config))
				.build();
	}

	private static ConfigCategory getGeneralCategory(ParticleEffectsConfig defConfig, ParticleEffectsConfig config) {
		return SimpleCategoryBuilder.startBuilder("general")
				.options(
						SimpleOptionBuilder.getBooleanOption(
								"mod_enabled",
								defConfig.isModEnabled(), config::isModEnabled, config::setModEnabled,
								ENABLED_OR_DISABLE_FORMATTER::apply, SimpleContent.NONE
						).build(),
						SimpleOptionBuilder.getBooleanOption(
								"potion_particles",
								defConfig.isPotionParticlesEnabled(), config::isPotionParticlesEnabled, config::setPotionParticlesEnabled,
								ENABLED_OR_DISABLE_FORMATTER::apply, SimpleContent.NONE
						).build(),
						SimpleOptionBuilder.getBooleanOption(
								"debug_log_enabled",
								defConfig.isDebugLogEnabled(), config::isDebugLogEnabled, config::setDebugLogEnabled,
								ENABLED_OR_DISABLE_FORMATTER::apply, SimpleContent.NONE
						).build()
						)
				.build();
	}

	private static ConfigCategory getVanillaParticlesCategory(ParticleEffectsConfig config) {
		Collection<MobEffect> effects = ParticleEffectsManager.getEffectsWithVanillaTexturedParticle();
		if (effects.isEmpty()) {
			return null;
		}
		return SimpleCategoryBuilder.startBuilder("vanilla_particles")
				.options(effects.stream().map((effect) -> getVanillaParticleOption(effect, config)).toArray(Option<?>[]::new))
				.build();
	}

	private static Option<Boolean> getVanillaParticleOption(MobEffect effect, ParticleEffectsConfig config) {
		String optionId = "vanilla_particle";
		String effectId = ParticleEffectsManager.getEffectPath(effect);
		AtomicReference<Option<Boolean>> reference = new AtomicReference<>();

		Option<Boolean> option = SimpleOptionBuilder.getBooleanOption(
						optionId,
						true, () -> !config.isVanillaParticleKept(effectId), (value) -> config.setVanillaParticleKept(effectId, !value),
						MOD_OR_VANILLA_FORMATTER::apply, SimpleContent.NONE
				)
				.name(effect.getDisplayName())
				.description(OptionDescription.createBuilder()
						.text(ModMenuUtils.getDescription(ModMenuUtils.getOptionKey(optionId)))
						.customImage(new ParticlePreviewRenderer(effectId, () -> {
							Option<Boolean> current = reference.get();
							return current == null || current.pendingValue();
						}))
						.build())
				.build();
		reference.set(option);
		return option;
	}

}


