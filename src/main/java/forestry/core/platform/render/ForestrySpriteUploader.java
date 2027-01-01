package forestry.core.platform.render;

import net.minecraft.client.Minecraft;
import forestry.api.ForestryConstants;
import forestry.api.client.ForestrySprites;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;

/**
 * Uploads the forestry gui icon texture sprites to the forestry gui atlas texture.
 *
 * @see ForestryTextureManager
 */
public class ForestrySpriteUploader {
	public static final Identifier ATLAS_PATH = ForestryConstants.forestry("gui");

	public TextureAtlasSprite getSprite(Identifier location) {
		return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(ATLAS_PATH).getSprite(location);
	}
}
