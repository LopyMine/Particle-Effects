package net.lopymine.pe.modmenu.yacl;

import dev.isxander.yacl3.gui.image.ImageRenderer;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.stream.IntStream;
import net.lopymine.pe.ParticleEffects;
import net.lopymine.pe.utils.EffectSprites;
import net.minecraft.resources.Identifier;

//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

public class ParticlePreviewRenderer implements ImageRenderer {

	private final List<Identifier> modTextures;
	private final List<Identifier> vanillaTextures;
	private final BooleanSupplier modParticleSelected;

	public ParticlePreviewRenderer(String effectId, BooleanSupplier modParticleSelected) {
		this.modTextures = IntStream.rangeClosed(1, 2)
				.mapToObj((i) -> ParticleEffects.id("textures/particle/%s/%s.png".formatted(effectId, i)))
				.toList();
		this.vanillaTextures = getVanillaTextures(effectId);
		this.modParticleSelected = modParticleSelected;
	}

	private static List<Identifier> getVanillaTextures(String effectId) {
		return switch (effectId) {
			case "oozing" -> List.of(getVanillaTexture("item/slime_ball"));
			case "weaving" -> List.of(getVanillaTexture("block/cobweb"));
			default -> EffectSprites.getVanillaSprites(effectId).stream().map((sprite) -> getVanillaTexture("particle/" + sprite.getPath())).toList();
		};
	}

	private static Identifier getVanillaTexture(String path) {
		return ParticleEffects.parseId("minecraft:textures/%s.png".formatted(path));
	}

	@Override
	public int render(/*? if >=26.1 {*/ GuiGraphicsExtractor /*?} else {*/ /*GuiGraphics *//*?}*/ graphics, int x, int y, int renderWidth, float tickDelta) {
		int maxSize = 64;
		int modFrameTime = 1000;
		int vanillaFrameTime = 250;

		boolean modParticle = this.modParticleSelected.getAsBoolean();
		List<Identifier> textures = modParticle ? this.modTextures : this.vanillaTextures;
		int frameTime = modParticle ? modFrameTime : vanillaFrameTime;
		Identifier texture = textures.get((int) (System.currentTimeMillis() / frameTime % textures.size()));

		int size = Math.min(maxSize, renderWidth);
		int textureX = x + (renderWidth - size) / 2;

		//? if >=26.4 {
		graphics.blit(net.minecraft.client.gui.GuiPipeline.TEXTURED, texture, textureX, y, 0.0F, 0.0F, size, size, size, size);
		//?} elif >=1.21.11 {
		/*graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, texture, textureX, y, 0.0F, 0.0F, size, size, size, size);
		*///?} else {
		/*com.mojang.blaze3d.systems.RenderSystem.enableBlend();
		graphics.blit(texture, textureX, y, 0.0F, 0.0F, size, size, size, size);
		com.mojang.blaze3d.systems.RenderSystem.disableBlend();
		*///?}

		return size;
	}

	@Override
	public void close() {
	}

}
