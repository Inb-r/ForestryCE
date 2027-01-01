package forestry.core.platform.gui;

/** Minecraft does not draw text with zero alpha, and Forestry's colours are mostly plain RGB. */
public final class TextColors {
	public static int opaque(int color) {
		return (color >>> 24) == 0 ? color | 0xFF000000 : color;
	}
}
