/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import micdoodle8.mods.galacticraft.api.item.IItemElectric;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.tile.TileEntityElectricFurnace;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotFurnaceOutput;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;

public class ContainerElectricFurnace extends Container
{
	private final TileEntityElectricFurnace tileEntity;

	public ContainerElectricFurnace(InventoryPlayer inventoryPlayer, TileEntityElectricFurnace tileEntity)
	{
		this.tileEntity = tileEntity;

		// Electric Input Slot
		this.addSlotToContainer(new SlotSpecific(tileEntity, 0, 8, 49, IItemElectric.class));

		// To be smelted
		this.addSlotToContainer(new Slot(tileEntity, 1, 56, 25));

		// Smelting result
		this.addSlotToContainer(new SlotFurnaceOutput(inventoryPlayer.player, tileEntity, 2, 109, 25));

		if (tileEntity.tierGC == 2)
		{
			this.addSlotToContainer(new SlotFurnaceOutput(inventoryPlayer.player, tileEntity, 3, 127, 25));
		}

		int row;

		for (row = 0; row < 3; ++row)
		{
			for (int column = 0; column < 9; ++column)
			{
				this.addSlotToContainer(new Slot(inventoryPlayer, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
			}
		}

		for (row = 0; row < 9; ++row)
		{
			this.addSlotToContainer(new Slot(inventoryPlayer, row, 8 + row * 18, 142));
		}

		tileEntity.playersUsing.add(inventoryPlayer.player);
	}

	@Override
	public void onContainerClosed(EntityPlayer player)
	{
		super.onContainerClosed(player);
		this.tileEntity.playersUsing.remove(player);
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
		int offset = this.tileEntity.tierGC == 2 ? 1 : 0;

		if (slot != null && slot.getHasStack())
		{
			ItemStack slotStack = slot.getStack();
			itemStack = slotStack.copy();

			if (index >= 2 && index <= 2 + offset)
			{
				if (!this.mergeItemStack(slotStack, 3 + offset, 39 + offset, true))
				{
					return ItemStack.EMPTY;
				}

				slot.onSlotChange(slotStack, itemStack);
			}
			else if (index != 1 && index != 0)
			{
				if (EnergyUtil.isElectricItem(slotStack.getItem()))
				{
					if (!this.mergeItemStack(slotStack, 0, 1, false))
					{
						return ItemStack.EMPTY;
					}
				}
				else if (!FurnaceRecipes.instance().getSmeltingResult(slotStack).isEmpty())
				{
					if (!this.mergeItemStack(slotStack, 1, 2, false))
					{
						return ItemStack.EMPTY;
					}
				}
				else if (index >= 3 + offset && index < 30 + offset)
				{
					if (!this.mergeItemStack(slotStack, 30 + offset, 39 + offset, false))
					{
						return ItemStack.EMPTY;
					}
				}
				else if (index >= 30 + offset && index < 39 + offset && !this.mergeItemStack(slotStack, 3 + offset, 30 + offset, false))
				{
					return ItemStack.EMPTY;
				}
			}
			else if (!this.mergeItemStack(slotStack, 3 + offset, 39 + offset, false))
			{
				return ItemStack.EMPTY;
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
}
