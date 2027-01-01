package forestry.core.platform.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import forestry.core.platform.gui.TextColors;
import forestry.core.platform.item.ITintedItem;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/** Lets an item model definition ask the item for the colour of one tint index. */
public record ForestryTintSource(int index) implements ItemTintSource {
	public static final MapCodec<ForestryTintSource> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		Codec.INT.fieldOf("index").forGetter(ForestryTintSource::index)
	).apply(instance, ForestryTintSource::new));

	@Override
	public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
		return stack.getItem() instanceof ITintedItem tinted ? TextColors.opaque(tinted.getColorFromItemStack(stack, this.index)) : -1;
	}

	@Override
	public MapCodec<ForestryTintSource> type() {
		return CODEC;
	}
}
