package forestry.core.content.backpacks.items;

import net.minecraft.world.InteractionResult;
import forestry.core.platform.item.ItemForestry;
import forestry.core.platform.item.ITintedItem;
import forestry.core.platform.util.ItemStackUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

public class CratedItem extends ItemForestry implements ITintedItem {
	private final Supplier<ItemStack> contained;

	public CratedItem(Supplier<ItemStack> contained) {
		this.contained = contained;
	}

	public ItemStack getContained() {
		return this.contained.get();
	}

	@Override
	public InteractionResult use(Level worldIn, Player playerIn, InteractionHand handIn) {
		ItemStack heldItem = playerIn.getItemInHand(handIn);
		if (!worldIn.isClientSide()) {
			ItemStack contained = this.contained.get();
			if (contained.isEmpty() || heldItem.isEmpty()) {
				return InteractionResult.PASS;
			}

			heldItem.shrink(1);

			ItemStack dropStack = contained.copy();
			dropStack.setCount(9);
			ItemStackUtil.dropItemStackAsEntity(dropStack, worldIn, playerIn.getX() - playerIn.getBbWidth() / 2f, playerIn.getY(), playerIn.getZ() - playerIn.getBbWidth() / 2f, 40);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public Component getName(ItemStack itemstack) {
		ItemStack contained = this.contained.get();
		if (contained.isEmpty()) {
			return Component.translatable("item.forestry.crate");
		} else {
			Component containedName = contained.getHoverName();
			return Component.translatable("for.item.crated.grammar", containedName);
		}
	}

	@Override
	public int getColorFromItemStack(ItemStack stack, int renderPass) {
		// crate item models use tint index 0 and up for the layers of the crated item
		ItemStack inside = this.contained.get();
		if (inside.is(net.minecraft.world.item.Items.GRASS_BLOCK)) {
			return 0xFF91BD59;
		}
		return inside.getItem() instanceof ITintedItem tinted ? tinted.getColorFromItemStack(inside, renderPass) : -1;
	}
}
