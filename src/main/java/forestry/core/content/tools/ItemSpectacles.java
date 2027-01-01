package forestry.core.content.tools;

import forestry.core.platform.registration.RegistrationIds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import java.util.ArrayList;
import forestry.api.ForestryConstants;
import forestry.api.core.ISpectacleVision;
import forestry.core.platform.capabilities.SpectacleVision;
import forestry.core.platform.util.ItemTooltipUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import java.util.List;

public class ItemSpectacles extends Item {
	public static final ISpectacleVision SPECTACLE_VISION = SpectacleVision.INSTANCE;

	public ItemSpectacles() {
		super(RegistrationIds.item(new Item.Properties()).durability(100).component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD)
			.setEquipSound(SoundEvents.ARMOR_EQUIP_LEATHER)
			.setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, ForestryConstants.forestry("spectacles")))
			.build()));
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
