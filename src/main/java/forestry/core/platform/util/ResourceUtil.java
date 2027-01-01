package forestry.core.platform.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;

/** Looks up textures that are stitched into the atlases. */
public class ResourceUtil {
	public static TextureAtlasSprite getMissingTexture() {
		return getBlockSprite(MissingTextureAtlasSprite.getLocation());
	}

	public static TextureAtlasSprite getSprite(Identifier atlas, Identifier sprite) {
		return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(atlas).getSprite(sprite);
	}

	public static TextureAtlasSprite getBlockSprite(Identifier location) {
		return getSprite(AtlasIds.BLOCKS, location);
	}

	public static TextureAtlasSprite getBlockSprite(String location) {
		return getBlockSprite(Identifier.parse(location));
	}
}
