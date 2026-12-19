/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import java.util.LinkedList;
import java.util.List;

import micdoodle8.mods.galacticraft.api.item.IItemElectric;
import micdoodle8.mods.galacticraft.api.recipe.CircuitFabricatorRecipes;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.tile.TileEntityCircuitFabricator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotFurnaceOutput;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ContainerCircuitFabricator extends Container
{
	private final TileEntityCircuitFabricator tileEntity;

	public ContainerCircuitFabricator(InventoryPlayer inventoryPlayer, TileEntityCircuitFabricator tileEntity)
	{
		this.tileEntity = tileEntity;

		// Energy slot
		this.addSlotToContainer(new SlotSpecific(tileEntity, 0, 6, 69, IItemElectric.class));

		// Diamond
		List<ItemStack> slotContentsList = CircuitFabricatorRecipes.slotValidItems.get(0);
		this.addSlotToContainer(new SlotSpecific(tileEntity, 1, 15, 17, slotContentsList.toArray(new ItemStack[0])));

		// Silicon
		slotContentsList = CircuitFabricatorRecipes.slotValidItems.get(1);
		this.addSlotToContainer(new SlotSpecific(tileEntity, 2, 74, 46, slotContentsList.toArray(new ItemStack[0])));
		slotContentsList = CircuitFabricatorRecipes.slotValidItems.get(2);
		this.addSlotToContainer(new SlotSpecific(tileEntity, 3, 74, 64, slotContentsList.toArray(new ItemStack[0])));

		// Redstone
		slotContentsList = CircuitFabricatorRecipes.slotValidItems.get(3);
		this.addSlotToContainer(new SlotSpecific(tileEntity, 4, 122, 46, slotContentsList.toArray(new ItemStack[0])));

		// Optional
		slotContentsList = CircuitFabricatorRecipes.slotValidItems.get(4);
		this.addSlotToContainer(new SlotSpecific(tileEntity, 5, 145, 20, slotContentsList.toArray(new ItemStack[0])));

		// Smelting result
		this.addSlotToContainer(new SlotFurnaceOutput(inventoryPlayer.player, tileEntity, 6, 152, 86));

		int row;

		for (row = 0; row < 3; ++row)
		{
			for (int column = 0; column < 9; ++column)
			{
				this.addSlotToContainer(new Slot(inventoryPlayer, column + row * 9 + 9, 8 + column * 18, 110 + row * 18));
			}
		}

		for (row = 0; row < 9; ++row)
		{
			this.addSlotToContainer(new Slot(inventoryPlayer, row, 8 + row * 18, 168));
		}
	}

	@Override
	public boolean canInteractWith(EntityPlayer player)
	{
		return this.tileEntity.isUsableByPlayer(player);
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index)
	{
		ItemStack itemStack = ItemStack.EMPTY;
		Slot slot = this.inventorySlots.get(index);
		int size = this.inventorySlots.size();

		if (slot != null && slot.getHasStack())
		{
			ItemStack slotStack = slot.getStack();
			itemStack = slotStack.copy();

			if (index < size - 36)
			{
				if (!this.mergeItemStack(slotStack, size - 36, size, true))
				{
					return ItemStack.EMPTY;
				}

				if (index == 6)
				{
					slot.onSlotChange(slotStack, itemStack);
				}
			}
			else
			{
				Item item = slotStack.getItem();

				if (EnergyUtil.isElectricItem(item))
				{
					if (!this.mergeItemStack(slotStack, 0, 1, false))
					{
						return ItemStack.EMPTY;
					}
				}
				else if (item == Items.DIAMOND)
				{
					if (!this.mergeItemStack(slotStack, 1, 2, false))
					{
						return ItemStack.EMPTY;
					}
				}
				else if (this.isSilicon(slotStack))
				{
					if (!this.mergeEven(slotStack, 2, 4))
					{
						return ItemStack.EMPTY;
					}
				}
				else if (item == Items.REDSTONE)
				{
					if (!this.mergeItemStack(slotStack, 4, 5, false))
					{
						return ItemStack.EMPTY;
					}
				}
				else if (item == Items.REPEATER || item == new ItemStack(Blocks.REDSTONE_TORCH).getItem() || item == Items.DYE && item.getDamage(slotStack) == 4)
				{
					if (!this.mergeItemStack(slotStack, 5, 6, false))
					{
						return ItemStack.EMPTY;
					}
				}
				else if (index < size - 9)
				{
					if (!this.mergeItemStack(slotStack, size - 9, size, false))
					{
						return ItemStack.EMPTY;
					}
				}
				else if (!this.mergeItemStack(slotStack, size - 36, size - 9, false))
				{
					return ItemStack.EMPTY;
				}
			}

			if (slotStack.getCount() == 0)
			{
				slot.putStack(ItemStack.EMPTY);
			}
			else
			{
				slot.onSlotChanged();
			}

			if (slotStack.getCount() == itemStack.getCount())
			{
				return ItemStack.EMPTY;
			}

			slot.onTake(player, slotStack);
		}

		return itemStack;
	}

	private boolean mergeEven(ItemStack itemStack, int minIndex, int maxIndex)
	{
		List<Slot> acceptSlots = new LinkedList<>();
		List<Integer> acceptQuantity = new LinkedList<>();
		int minQuantity = 64;
		int acceptTotal = 0;

		for (int i = minIndex; i < maxIndex; i++)
		{
			Slot slot = this.inventorySlots.get(i);

			if (slot != null)
			{
				ItemStack target = slot.getStack();

				if (this.matchingStacks(itemStack, target))
				{
					acceptSlots.add(slot);
					int availSpace = itemStack.getMaxStackSize() - target.getCount();
					acceptQuantity.add(availSpace);
					acceptTotal += availSpace;

					if (availSpace < minQuantity)
					{
						minQuantity = availSpace;
					}
				}
			}
		}

		for (Slot slot : acceptSlots)
		{
			ItemStack target = slot.getStack();

			if (target.isEmpty())
			{
				target = itemStack.copy();
				target.setCount(1);
				slot.putStack(target);
				itemStack.shrink(1);

				if (itemStack.isEmpty())
				{
					return false;
				}
			}
		}

		// The stack more than exceeds what the crafting inventory requires
		if (itemStack.getCount() >= acceptTotal)
		{
			if (acceptTotal == 0)
			{
				return false;
			}

			for (Slot slot : acceptSlots)
			{
				ItemStack target = slot.getStack();
				itemStack.shrink(target.getMaxStackSize() - target.getCount());
				target.setCount(target.getMaxStackSize());
				slot.onSlotChanged();
			}
			return true;
		}

		int uneven = 0;

		for (int quantity : acceptQuantity)
		{
			uneven += quantity - minQuantity;
		}

		// Use the whole stack to try to even up the neediest slots
		if (itemStack.getCount() <= uneven)
		{
			do
			{
				Slot neediest = null;
				int smallestStack = 64;

				for (Slot slot : acceptSlots)
				{
					ItemStack target = slot.getStack();

					if (target.getCount() < smallestStack)
					{
						smallestStack = target.getCount();
						neediest = slot;
					}
				}
				neediest.getStack().grow(1);
				itemStack.shrink(1);
			}
			while (!itemStack.isEmpty());

			for (Slot slot : acceptSlots)
			{
				slot.onSlotChanged();
			}
			return true;
		}

		// Use some of the stack to even things up
		if (uneven > 0)
		{
			int targetSize = itemStack.getMaxStackSize() - minQuantity;

			for (Slot slot : acceptSlots)
			{
				ItemStack target = slot.getStack();
				itemStack.shrink(targetSize - target.getCount());
				acceptTotal -= targetSize - target.getCount();
				target.setCount(targetSize);
				slot.onSlotChanged();
			}
		}

		// Spread the remaining stack over all slots evenly
		int average = itemStack.getCount() / acceptSlots.size();
		int modulus = itemStack.getCount() - average * acceptSlots.size();

		for (Slot slot : acceptSlots)
		{
			if (slot != null)
			{
				ItemStack target = slot.getStack();
				int transfer = average;

				if (modulus > 0)
				{
					transfer++;
					modulus--;
				}
				if (transfer > itemStack.getCount())
				{
					transfer = itemStack.getCount();
				}

				itemStack.shrink(transfer);
				target.grow(transfer);

				if (target.getCount() > target.getMaxStackSize())
				{
					GalacticraftCore.logger.info("Shift clicking - slot " + slot.slotNumber + " wanted more than it could accept:" + target.getCount());
					itemStack.grow(target.getCount() - target.getMaxStackSize());
					target.setCount(target.getMaxStackSize());
				}

				slot.onSlotChanged();

				if (itemStack.isEmpty())
				{
					break;
				}
			}
		}
		return true;
	}

	private boolean isSilicon(ItemStack test)
	{
		for (ItemStack stack : CircuitFabricatorRecipes.slotValidItems.get(1))
		{
			if (stack.isItemEqual(test))
			{
				return true;
			}
		}
		return false;
	}

	private boolean matchingStacks(ItemStack stack, ItemStack target)
	{
		return target.isEmpty() || target.getItem() == stack.getItem() && (!stack.getHasSubtypes() || stack.getMetadata() == target.getMetadata()) && ItemStack.areItemStackTagsEqual(stack, target) && (target.isStackable() && target.getCount() < target.getMaxStackSize());
	}
}
