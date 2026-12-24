/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.FluidTankProperties;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.fluids.capability.IFluidTankProperties;

public class ItemCanisterGenericHandler implements IFluidHandlerItem, ICapabilityProvider
{

    @Nonnull protected ItemStack container;

    public ItemCanisterGenericHandler(@Nonnull ItemStack container)
    {
        this.container = container;
    }

    @Nonnull
    @Override
    public ItemStack getContainer()
    {
        return this.container; // never varies
    }

    @Nullable
    public FluidStack getFluid()
    {
        if (this.container.getCount() > 0 && this.container.getItem() instanceof ItemCanisterGeneric)
        {
            return ((ItemCanisterGeneric) this.container.getItem()).getFluid(this.container);
        }
        return null;
    }

    protected void setFluid(FluidStack fluid)
    {
        if (this.canFillFluidType(fluid))
        {
            this.container.getItem().setDamage(this.container, ItemCanisterGeneric.EMPTY - fluid.amount);
        }
    }

    @Override
    public IFluidTankProperties[] getTankProperties()
    {
        if (this.container.getCount() > 0 && this.container.getItem() instanceof ItemCanisterGeneric)
        {
            return new FluidTankProperties[]
            {new FluidTankProperties(this.getFluid(), ItemCanisterGeneric.EMPTY - 1)};
        }
        return new FluidTankProperties[0];
    }

    @Override
    public int fill(FluidStack resource, boolean doFill)
    {
        if (this.container.getCount() > 0 && this.container.getItem() instanceof ItemCanisterGeneric)
        {
            return ((ItemCanisterGeneric) this.container.getItem()).fill(this.container, resource, doFill);
        }
        return 0;
    }

    @Override
    public FluidStack drain(int maxDrain, boolean doDrain)
    {
        if (this.container.getCount() > 0 && this.container.getItem() instanceof ItemCanisterGeneric)
        {
            return ((ItemCanisterGeneric) this.container.getItem()).drain(this.container, maxDrain, doDrain);
        }
        return null;
    }

    @Override
    public FluidStack drain(FluidStack resource, boolean doDrain)
    {
        if (this.canDrainFluidType(resource))
        {
            return ((ItemCanisterGeneric) this.container.getItem()).drain(this.container, resource.amount, doDrain);
        }
        return null;
    }

    public boolean canFillFluidType(FluidStack fluid)
    {
        if (this.container.getCount() > 0 && this.container.getItem() instanceof ItemCanisterGeneric && fluid != null && fluid.getFluid() != null)
        {
            return ((ItemCanisterGeneric) this.container.getItem()).getAllowedFluid().equalsIgnoreCase(fluid.getFluid().getName());
        }
        return false;
    }

    public boolean canDrainFluidType(FluidStack fluid)
    {
        return this.canFillFluidType(fluid);
    }

    protected void setContainerToEmpty()
    {
        if (this.container.getCount() > 0 && this.container.getItem() instanceof ItemCanisterGeneric)
        {
            this.container.getItem().setDamage(this.container, ItemCanisterGeneric.EMPTY);
        }
    }

    @Override
    public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing)
    {
        return capability == CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY;
    }

    @SuppressWarnings("unchecked")
    @Override
    @Nullable
    public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing facing)
    {
        return capability == CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY ? (T) this : null;
    }
}
