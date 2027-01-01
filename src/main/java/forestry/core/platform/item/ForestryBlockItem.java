package forestry.core.platform.item;

import forestry.core.platform.registration.RegistrationIds;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import java.util.ArrayList;
import forestry.core.platform.util.ItemTooltipUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class ForestryBlockItem<B extends Block> extends BlockItem {
	public ForestryBlockItem(B block, Item.Properties builder) {
		super(block, builder);
	}

	public ForestryBlockItem(B block) {
		this(block, RegistrationIds.item(new Item.Properties()));
	}

	@Override
	public B getBlock() {
		//noinspection unchecked
		return (B) super.getBlock();
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag advanced) {
		List<Component> lines = new ArrayList<>();
		addTooltip(stack, context, lines, advanced);
		lines.forEach(builder);
	}

	public void addTooltip(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag advanced) {
		ItemTooltipUtil.addInformation(stack, tooltip);
		if (getBlock() instanceof forestry.core.platform.block.ITooltipBlock block) {
			block.addTooltip(stack, context, tooltip, advanced);
		}
	}
}
