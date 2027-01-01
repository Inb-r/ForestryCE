package forestry.apiculture.apiarist;

import forestry.core.platform.registration.RegistrationIds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.ArmorType;
import forestry.api.ForestryConstants;
import forestry.api.apiculture.IBeeProtection;
import forestry.api.apiculture.genetics.IBeeEffect;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class ApiaristSuitItem extends Item {
	private static final ArmorMaterial APIARIST_ARMOR_MATERIAL = new ArmorMaterial(
		0,
		Map.of(
			ArmorType.BOOTS, 1,
			ArmorType.LEGGINGS, 2,
			ArmorType.CHESTPLATE, 3,
			ArmorType.HELMET, 1,
			ArmorType.BODY, 3
		),
		15,
		SoundEvents.ARMOR_EQUIP_LEATHER,
		0.0F,
		0.0F,
		ItemTags.REPAIRS_LEATHER_ARMOR,
		ResourceKey.create(EquipmentAssets.ROOT_ID, ForestryConstants.forestry("apiarist_armor"))
	);

	// no durability, so the suit never wears out
	private static Item.Properties properties(ArmorType type) {
		return RegistrationIds.item(new Item.Properties())
			.attributes(APIARIST_ARMOR_MATERIAL.createAttributes(type))
			.enchantable(APIARIST_ARMOR_MATERIAL.enchantmentValue())
			.component(DataComponents.EQUIPPABLE, Equippable.builder(type.getSlot())
				.setEquipSound(APIARIST_ARMOR_MATERIAL.equipSound())
				.setAsset(APIARIST_ARMOR_MATERIAL.assetId())
				.build());
	}

	public enum BeeProtection implements IBeeProtection {
		INSTANCE;

		@Override
		public boolean protectEntity(LivingEntity entity, ItemStack armor, @Nullable IBeeEffect cause, boolean doProtect) {
			return true;
		}
	}

	public ApiaristSuitItem(ArmorType type) {
		super(properties(type));
	}
}
