/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import micdoodle8.mods.galacticraft.api.item.IItemElectric;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.tile.TileEntityElectricIngotCompressor;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotFurnaceOutput;
import net.minecraft.item.ItemStack;

public class ContainerElectricIngotCompressor extends Container
{
	private final TileEntityElectricIngotCompressor tileEntity;

	public ContainerElectricIngotCompressor(InventoryPlayer inventoryPlayer, TileEntityElectricIngotCompressor tileEntity)
	{
		this.tileEntity = tileEntity;
		tileEntity.compressingCraftMatrix.eventHandler = this;

		for (int x = 0; x < 3; x++)
		{
			for (int y = 0; y < 3; y++)
			{
				this.addSlotToContainer(new Slot(tileEntity.compressingCraftMatrix, y + x * 3, 19 + y * 18, 18 + x * 18));
			}
		}

		// Battery Slot
		this.addSlotToContainer(new SlotSpecific(tileEntity, 0, 55, 75, IItemElectric.class));

		// Smelting result
		this.addSlotToContainer(new SlotFurnaceOutput(inventoryPlayer.player, tileEntity, 1, 138, 30));
		this.addSlotToContainer(new SlotFurnaceOutput(inventoryPlayer.player, tileEntity, 2, 138, 48));

		int row;

		for (row = 0; row < 3; ++row)
		{
			for (int column = 0; column < 9; ++column)
			{
				this.addSlotToContainer(new Slot(inventoryPlayer, column + row * 9 + 9, 8 + column * 18, 117 + row * 18));
			}
		}

		for (row = 0; row < 9; ++row)
		{
			this.addSlotToContainer(new Slot(inventoryPlayer, row, 8 + row * 18, 175));
		}
	}

	@Override
	public boolean canInteractWith(EntityPlayer player)
	{
		return this.tileEntity.isUsableByPlayer(player);
	}

	@Override
	public void onCraftMatrixChanged(IInventory inventory)
	{
		super.onCraftMatrixChanged(inventory);
		this.tileEntity.updateInput();
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index)
	{
		ItemStack itemStack = ItemStack.EMPTY;
		Slot slot = this.inventorySlots.get(index);

		if (slot != null && slot.getHasStack())
		{
			ItemStack slotStack = slot.getStack();
			itemStack = slotStack.copy();

			if (index <= 11)
			{
				if (!this.mergeItemStack(slotStack, 12, 48, true))
				{
					return ItemStack.EMPTY;
				}

				if (index == 10 || index == 11)
				{
					slot.onSlotChange(slotStack, itemStack);
				}
			}
			else
			{
				if (EnergyUtil.isElectricItem(slotStack.getItem()))
				{
					if (!this.mergeItemStack(slotStack, 9, 10, false))
					{
						return ItemStack.EMPTY;
					}
				}
				else if (index < 39)
				{
					if (!this.mergeItemStack(slotStack, 0, 9, false) && !this.mergeItemStack(slotStack, 39, 48, false))
					{
						return ItemStack.EMPTY;
					}
				}
				else if (!this.mergeItemStack(slotStack, 0, 9, false) && !this.mergeItemStack(slotStack, 12, 39, false))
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
}
