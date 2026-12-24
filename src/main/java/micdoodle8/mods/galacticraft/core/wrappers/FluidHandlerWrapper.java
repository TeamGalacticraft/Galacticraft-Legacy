/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.wrappers;

import net.minecraft.util.EnumFacing;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.capability.FluidTankProperties;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidTankProperties;

public class FluidHandlerWrapper implements IFluidHandler
{

    public IFluidHandlerWrapper wrapper;
    public EnumFacing side;

    public FluidHandlerWrapper(IFluidHandlerWrapper wrapper, EnumFacing facing)
    {
        this.wrapper = wrapper;
        this.side = facing;
    }

    @Override
    public IFluidTankProperties[] getTankProperties()
    {
        FluidTankInfo[] infos = this.wrapper.getTankInfo(this.side);
        if (infos != null)
        {
            FluidTankProperties[] properties = new FluidTankProperties[infos.length];
            for (int i = 0; i < infos.length; i++)
            {
                FluidTankInfo info = infos[i];
                properties[i] = new FluidTankProperties(info.fluid, info.capacity, this.wrapper.canFill(this.side, null), this.wrapper.canDrain(this.side, null));
            }
            return properties;
        }
        return new IFluidTankProperties[]
        {};
    }

    @Override
    public int fill(FluidStack resource, boolean doFill)
    {
        if (this.wrapper.canFill(this.side, resource != null ? resource.getFluid() : null))
        {
            return this.wrapper.fill(this.side, resource, doFill);
        }

        return 0;
    }

    @Override
    public FluidStack drain(FluidStack resource, boolean doDrain)
    {
        if (this.wrapper.canDrain(this.side, resource != null ? resource.getFluid() : null))
        {
            return this.wrapper.drain(this.side, resource, doDrain);
        }

        return null;
    }

    @Override
    public FluidStack drain(int maxDrain, boolean doDrain)
    {
        if (this.wrapper.canDrain(this.side, null))
        {
            return this.wrapper.drain(this.side, maxDrain, doDrain);
        }

        return null;
    }
}
