package net.lopymine.pe.config;

import com.google.gson.*;
import lombok.*;
import net.lopymine.pe.loader.MossyLoader;
import org.slf4j.*;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.lopymine.pe.ParticleEffects;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import org.jetbrains.annotations.NotNull;

@Getter
@Setter
@AllArgsConstructor
public class ParticleEffectsConfig {

	private static final Codec<Set<String>> STRING_SET_CODEC = Codec.STRING.listOf().xmap(Set::copyOf, (set) -> set.stream().sorted().toList());

	public static final Codec<ParticleEffectsConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.BOOL.fieldOf("mod_enabled").forGetter(ParticleEffectsConfig::isModEnabled),
			Codec.BOOL.optionalFieldOf("debug_log", false).forGetter(ParticleEffectsConfig::isDebugLogEnabled),
			Codec.BOOL.optionalFieldOf("potion_particles", true).forGetter(ParticleEffectsConfig::isPotionParticlesEnabled),
			STRING_SET_CODEC.optionalFieldOf("keep_vanilla_particles", Set.of()).forGetter(ParticleEffectsConfig::getKeepVanillaParticles)
	).apply(instance, ParticleEffectsConfig::new));

	private static final File CONFIG_FILE = MossyLoader.getConfigDir().resolve(ParticleEffects.MOD_ID + ".json5").toFile();
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Logger LOGGER = LoggerFactory.getLogger(ParticleEffects.MOD_NAME + "/Config");
	private boolean modEnabled;
	private boolean debugLogEnabled;
	private boolean potionParticlesEnabled;
	private Set<String> keepVanillaParticles;

	public ParticleEffectsConfig() {
		this.modEnabled = true;
		this.debugLogEnabled = false;
		this.potionParticlesEnabled = true;
		this.keepVanillaParticles = Set.of();
	}

	public boolean isVanillaParticleKept(String effectId) {
		return this.keepVanillaParticles.contains(effectId);
	}

	public void setVanillaParticleKept(String effectId, boolean kept) {
		Set<String> set = new HashSet<>(this.keepVanillaParticles);
		if (kept) {
			set.add(effectId);
		} else {
			set.remove(effectId);
		}
		this.keepVanillaParticles = Set.copyOf(set);
	}

	public static ParticleEffectsConfig getInstance() {
		return ParticleEffectsConfig.read();
	}

	private static @NotNull ParticleEffectsConfig create() {
		ParticleEffectsConfig config = new ParticleEffectsConfig();
		try (FileWriter writer = new FileWriter(CONFIG_FILE, StandardCharsets.UTF_8)) {
			String json = GSON.toJson(CODEC.encode(config, JsonOps.INSTANCE, JsonOps.INSTANCE.empty())/*? if >=1.20.5 {*/.getOrThrow());/*?} else*///.getOrThrow(false, LOGGER::error));
			writer.write(json);
		} catch (Exception e) {
			LOGGER.error("Failed to create config", e);
		}
		return config;
	}

	private static ParticleEffectsConfig read() {
		if (!CONFIG_FILE.exists()) {
			return ParticleEffectsConfig.create();
		}

		try (FileReader reader = new FileReader(CONFIG_FILE, StandardCharsets.UTF_8)) {
			return CODEC.decode(JsonOps.INSTANCE, JsonParser.parseReader(reader))/*? if >=1.20.5 {*/.getOrThrow()/*?} else {*//*.getOrThrow(false, LOGGER::error)*//*?}*/.getFirst();
		} catch (Exception e) {
			LOGGER.error("Failed to read config", e);
		}
		return ParticleEffectsConfig.create();
	}

	public void save() {
		ParticleEffects.setConfig(this);
		CompletableFuture.runAsync(() -> {
			try (FileWriter writer = new FileWriter(CONFIG_FILE, StandardCharsets.UTF_8)) {
				String json = GSON.toJson(CODEC.encode(this, JsonOps.INSTANCE, JsonOps.INSTANCE.empty())/*? if >=1.20.5 {*/.getOrThrow());/*?} else*///.getOrThrow(false, LOGGER::error));
				writer.write(json);
			} catch (Exception e) {
				LOGGER.error("Failed to save config", e);
			}
		});
	}
}
