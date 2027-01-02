package forestry.arboriculture.client;

import forestry.core.platform.block.IColoredBlock;
import forestry.core.platform.gui.TextColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Asks the block for the colour of one tint index. */
public record LeafTintSource(IColoredBlock block, int index) implements BlockTintSource {
	@Override
	public int color(BlockState state) {
		return TextColors.opaque(this.block.colorMultiplier(state, null, null, this.index));
	}

	@Override
	public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
		return TextColors.opaque(this.block.colorMultiplier(state, level, pos, this.index));
	}
}
