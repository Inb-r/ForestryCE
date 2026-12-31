package forestry.core.platform.item;

import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;

import java.util.function.Consumer;
import java.util.function.Supplier;

public interface HasRemnants {
	// 1.21: tool item constructors are now (Tier, Properties); damage/speed modifiers must be baked into
	// the Item.Properties via ItemAttributeModifiers. The damageItem() override signature also tightened
	// from Consumer<T extends LivingEntity> to Consumer<Item> (matches IItemExtension default).

	class Pickaxe extends Item implements HasRemnants {
		private final Supplier<ItemStack> remnants;

		public Pickaxe(ToolMaterial tier, int damageBonus, float speedModifier, Properties properties, Supplier<ItemStack> remnants) {
			super(properties.pickaxe(tier, damageBonus, speedModifier));
			this.remnants = remnants;
		}

		@Override
		public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @javax.annotation.Nullable T entity, Consumer<Item> onBroken) {
			if (stack.getDamageValue() + amount >= stack.getMaxDamage()) {
				if (entity instanceof Player player) {
					// make sure it's really broken
					stack.shrink(1);
					player.getInventory().add(this.remnants.get());
				}
			}
			return super.damageItem(stack, amount, entity, onBroken);
		}
	}

	class Shovel extends ShovelItem implements HasRemnants {
		private final Supplier<ItemStack> remnants;

		public Shovel(ToolMaterial tier, float damageBonus, float speedModifier, Properties properties, Supplier<ItemStack> remnants) {
			super(tier, damageBonus, speedModifier, properties);
			this.remnants = remnants;
		}

		@Override
		public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @javax.annotation.Nullable T entity, Consumer<Item> onBroken) {
			if (stack.getDamageValue() + amount >= stack.getMaxDamage()) {
				if (entity instanceof Player player) {
					// make sure it's really broken
					stack.shrink(1);
					player.getInventory().add(this.remnants.get());
				}
			}
			return super.damageItem(stack, amount, entity, onBroken);
		}
	}

	class Axe extends AxeItem implements HasRemnants {
		private final Supplier<ItemStack> remnants;

		public Axe(ToolMaterial tier, float damageBonus, float speedModifier, Properties properties, Supplier<ItemStack> remnants) {
			super(tier, damageBonus, speedModifier, properties);
			this.remnants = remnants;
		}

		@Override
		public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @javax.annotation.Nullable T entity, Consumer<Item> onBroken) {
			if (stack.getDamageValue() + amount >= stack.getMaxDamage()) {
				if (entity instanceof Player player) {
					// make sure it's really broken
					stack.shrink(1);
					player.getInventory().add(this.remnants.get());
				}
			}
			return super.damageItem(stack, amount, entity, onBroken);
		}
	}

	class Sword extends Item implements HasRemnants {
		private final Supplier<ItemStack> remnants;

		public Sword(ToolMaterial tier, int damageBonus, float speedModifier, Properties properties, Supplier<ItemStack> remnants) {
			super(properties.sword(tier, damageBonus, speedModifier));
			this.remnants = remnants;
		}

		@Override
		public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @javax.annotation.Nullable T entity, Consumer<Item> onBroken) {
			if (stack.getDamageValue() + amount >= stack.getMaxDamage()) {
				if (entity instanceof Player player) {
					// make sure it's really broken
					stack.shrink(1);
					player.getInventory().add(this.remnants.get());
				}
			}
			return super.damageItem(stack, amount, entity, onBroken);
		}
	}

	class Hoe extends HoeItem implements HasRemnants {
		private final Supplier<ItemStack> remnants;

		public Hoe(ToolMaterial tier, int damageBonus, float speedModifier, Properties properties, Supplier<ItemStack> remnants) {
			super(tier, damageBonus, speedModifier, properties);
			this.remnants = remnants;
		}

		@Override
		public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @javax.annotation.Nullable T entity, Consumer<Item> onBroken) {
			if (stack.getDamageValue() + amount >= stack.getMaxDamage()) {
				if (entity instanceof Player player) {
					// make sure it's really broken
					stack.shrink(1);
					player.getInventory().add(this.remnants.get());
				}
			}
			return super.damageItem(stack, amount, entity, onBroken);
		}
	}
}
