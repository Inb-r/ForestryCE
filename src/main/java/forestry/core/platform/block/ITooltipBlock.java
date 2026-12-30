package forestry.core.platform.block;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Blocks that add lines to the tooltip of their block item. */
public interface ITooltipBlock {
	void addTooltip(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag);
}
