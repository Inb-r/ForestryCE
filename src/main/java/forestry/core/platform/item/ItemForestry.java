package forestry.core.platform.item;

import forestry.core.platform.registration.RegistrationIds;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import java.util.ArrayList;
import forestry.core.platform.util.ItemTooltipUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class ItemForestry extends Item {
	public ItemForestry() {
		this(RegistrationIds.item(new Item.Properties()));
	}

	public ItemForestry(Item.Properties properties) {
		super(properties);
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag advanced) {
		List<Component> lines = new ArrayList<>();
		addTooltip(stack, context, lines, advanced);
		lines.forEach(builder);
	}

	public void addTooltip(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag advanced) {
		ItemTooltipUtil.addInformation(stack, tooltip);
	}
}
