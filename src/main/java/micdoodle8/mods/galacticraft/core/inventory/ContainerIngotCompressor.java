/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import micdoodle8.mods.galacticraft.core.tile.TileEntityIngotCompressor;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotFurnaceOutput;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityFurnace;

public class ContainerIngotCompressor extends Container
{
	private final TileEntityIngotCompressor tileEntity;

	public ContainerIngotCompressor(InventoryPlayer inventoryPlayer, TileEntityIngotCompressor tileEntity)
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

		// Coal slot
		this.addSlotToContainer(new Slot(tileEntity, 0, 55, 75));

		// Smelting result
		this.addSlotToContainer(new SlotFurnaceOutput(inventoryPlayer.player, tileEntity, 1, 138, 38));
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

			if (index <= 10)
			{
				if (!this.mergeItemStack(slotStack, 11, 47, true))
				{
					return ItemStack.EMPTY;
				}

				if (index == 10)
				{
					slot.onSlotChange(slotStack, itemStack);
				}
			}
			else
			{
				if (TileEntityFurnace.getItemBurnTime(slotStack) > 0)
				{
					if (!this.mergeItemStack(slotStack, 9, 10, false))
					{
						return ItemStack.EMPTY;
					}
				}
				else if (index < 38)
				{
					if (!this.mergeItemStack(slotStack, 0, 9, false) && !this.mergeItemStack(slotStack, 38, 47, false))
					{
						return ItemStack.EMPTY;
					}
				}
				else if (!this.mergeItemStack(slotStack, 0, 9, false) && !this.mergeItemStack(slotStack, 11, 38, false))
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
