package forestry.core.platform.tab;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

import java.util.Set;

/** Minecraft rejects an entry that a creative tab already holds, so repeats are skipped here. */
public final class CreativeTabUtil {
	public static CreativeModeTab.DisplayItemsGenerator unique(CreativeModeTab.DisplayItemsGenerator generator) {
		return (parameters, output) -> {
			Set<ItemStack> seen = ItemStackLinkedSet.createTypeAndComponentsSet();
			generator.accept(parameters, (stack, visibility) -> {
				if (!stack.isEmpty() && seen.add(stack)) {
					output.accept(stack, visibility);
				}
			});
		};
	}

	/** Appends an item from another module, unless the tab already lists it. */
	public static void addOnce(BuildCreativeModeTabContentsEvent event, ItemLike item) {
		ItemStack stack = new ItemStack(item);
		if (!event.getParentEntries().contains(stack) && !event.getSearchEntries().contains(stack)) {
			event.accept(stack);
		}
	}
}
