/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

import lombok.Getter;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public abstract class TileEntityInventory extends TileEntity implements ISidedInventory
{

    @Getter
    public NonNullList<ItemStack>             inventory;
    private final Map<EnumFacing, IItemHandler> itemHandlers = new HashMap<>();
    private final String tileName;

    public TileEntityInventory(String tileName)
    {
        this.tileName = tileName;
    }

    protected boolean handleInventory()
    {
        return true;
    }

    @Override
    public boolean isEmpty()
    {
		if(this.inventory == null) { return true; }
		return this.getInventory().isEmpty();
    }

    @Override
    public void readFromNBT(NBTTagCompound tags)
    {
        super.readFromNBT(tags);

        if (this.handleInventory())
        {
            NonNullList<ItemStack> stacks = NonNullList.withSize(this.getSizeInventory(), ItemStack.EMPTY);
            ItemStackHelper.loadAllItems(tags, stacks);
            this.inventory = stacks;
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tags)
    {
        super.writeToNBT(tags);

        if (this.handleInventory())
        {
            ItemStackHelper.saveAllItems(tags, this.getInventory());
        }

        return tags;
    }

    @Override
    public int getSizeInventory()
    {
        return this.getInventory() == null ? 0 : this.getInventory().size();
    }

    @Override
    public ItemStack getStackInSlot(int slot)
    {
        return this.getInventory() == null ? ItemStack.EMPTY : this.getInventory().get(slot);
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount)
    {
        if (this.getInventory() == null)
        {
            return ItemStack.EMPTY;
        }

        return ItemStackHelper.getAndSplit(this.getInventory(), slot, amount);
    }

    @Override
    public ItemStack removeStackFromSlot(int slot)
    {
        if (this.getInventory() == null)
        {
            return ItemStack.EMPTY;
        }

        return ItemStackHelper.getAndRemove(this.getInventory(), slot);
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack)
    {
        this.getInventory().set(slot, stack);
        if (!stack.isEmpty() && stack.getCount() > this.getInventoryStackLimit())
        {
            stack.setCount(this.getInventoryStackLimit());
        }
        this.markDirty();
    }

    @Override
    public boolean isUsableByPlayer(EntityPlayer player)
    {
        return !this.isInvalid() && this.world.isBlockLoaded(this.pos);
    }

    @Override
    public int getInventoryStackLimit()
    {
        return 64;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack)
    {
        return true;
    }

    @Override
    public boolean canInsertItem(int slot, ItemStack stack, EnumFacing side)
    {
        return this.isItemValidForSlot(slot, stack);
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack stack, EnumFacing side)
    {
        return true;
    }

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing side)
    {
        return capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(capability, side);
    }

    @Override
    public <T> T getCapability(Capability<T> capability, EnumFacing side)
    {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY)
        {
            IItemHandler handler = this.itemHandlers.computeIfAbsent(side, s -> new SidedInvWrapper(this, s));
            return CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(handler);
        }

        return super.getCapability(capability, side);
    }

    // We don't use these because we use forge containers
    @Override
    public void openInventory(EntityPlayer player)
    {
    }

    // We don't use these because we use forge containers
    @Override
    public void closeInventory(EntityPlayer player)
    {
    }

    @Override
    public int getField(int id)
    {
        return 0;
    }

    @Override
    public void setField(int id, int value)
    {
    }

    @Override
    public int getFieldCount()
    {
        return 0;
    }

    @Override
    public void clear()
    {
        Collections.fill(this.getInventory(), ItemStack.EMPTY);
    }

    /**
     * Override this and return true IF the inventory .getName() is ALREADY a
     * localized name e.g. by GCCoreUtil.translate()
     *
     **/
    @Override
    public boolean hasCustomName()
    {
        return true;
    }

    @Override
    public ITextComponent getDisplayName()
    {
        return this.hasCustomName() ? new TextComponentString(this.getName()) : new TextComponentTranslation(this.getName());
    }

    @Override
    public String getName()
    {
        return GCCoreUtil.translate(this.tileName);
    }

    @Override
    public synchronized void handleUpdateTag(NBTTagCompound tag)
    {
        this.readFromNBT(tag);
    }
}
