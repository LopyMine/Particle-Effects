package net.lopymine.pe.utils;

import java.util.List;
import java.util.stream.IntStream;
import net.lopymine.pe.ParticleEffects;
import net.lopymine.pe.manager.ParticleEffectsManager;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;

public class EffectSprites {

	private static final String WIND_CHARGED = "wind_charged";

	public static List<Identifier> getSelectedSprites(String effectId, RandomSource random) {
		if (!ParticleEffectsManager.isVanillaParticleSelected(effectId)) {
			return List.of(ParticleEffects.id("%s/%s".formatted(effectId, random.nextInt(1, 3))));
		}
		List<Identifier> sprites = getVanillaSprites(effectId);
		if (isVanillaAnimated(effectId)) {
			return sprites;
		}
		return List.of(sprites.get(random.nextInt(sprites.size())));
	}

	public static List<Identifier> getVanillaSprites(String effectId) {
		return switch (effectId) {
			case "oozing" -> getFrames("particle_effects:vanilla/slime_ball", 4);
			case "weaving" -> getFrames("particle_effects:vanilla/cobweb", 4);
			case WIND_CHARGED -> getFrames("minecraft:small_gust", 7);
			case "freezing" -> getFrames("minecraft:freezing", 6);
			default -> List.of(ParticleEffects.parseId("minecraft:" + effectId));
		};
	}

	public static boolean isVanillaAnimated(String effectId) {
		return effectId.equals(WIND_CHARGED);
	}

	public static boolean isVanillaWindSelected(String effectId) {
		return effectId.equals(WIND_CHARGED) && ParticleEffectsManager.isVanillaParticleSelected(effectId);
	}

	private static List<Identifier> getFrames(String sprite, int count) {
		return IntStream.range(0, count).mapToObj((i) -> ParticleEffects.parseId(sprite + "_" + i)).toList();
	}

}
