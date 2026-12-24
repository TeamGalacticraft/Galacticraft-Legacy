/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidEvent;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.network.PacketDynamic;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerServer;
import micdoodle8.mods.galacticraft.core.util.DelayTimer;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.wrappers.FluidHandlerWrapper;
import micdoodle8.mods.galacticraft.core.wrappers.IFluidHandlerWrapper;
import micdoodle8.mods.galacticraft.core.wrappers.ScheduledBlockChange;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

public class TileEntityFluidTank extends TileEntityAdvanced implements IFluidHandlerWrapper
{

    public FluidTankGC fluidTank = new FluidTankGC(16000, this);
    public boolean updateClient;
    private final DelayTimer delayTimer = new DelayTimer(1);
    private AxisAlignedBB renderAABB;

    public TileEntityFluidTank()
    {
        super("tile.fluid_tank.name");
    }

    @Override
    public int[] getSlotsForFace(EnumFacing side)
    {
        return new int[0];
    }

    @Override
    protected boolean handleInventory()
    {
        return false;
    }

    public void onBreak()
    {
        if (this.fluidTank.getFluidAmount() > 0)
        {
            FluidEvent.fireEvent(new FluidEvent.FluidSpilledEvent(this.fluidTank.getFluid(), this.world, this.pos));
            if (!this.world.isRemote && this.fluidTank.getFluidAmount() > 1000)
            {
                Block b = this.fluidTank.getFluid().getFluid().getBlock();
                if (!(b == null || b instanceof BlockAir))
                {
                    TickHandlerServer.scheduleNewBlockChange(GCCoreUtil.getDimensionID(this.world), new ScheduledBlockChange(this.pos, b.getStateFromMeta(0), 3));
                }
            }
        }
    }

    @Override
    public void update()
    {
        super.update();

        if (this.fluidTank.getFluid() != null)
        {
            this.moveFluidDown();
        }

        if (!this.world.isRemote && this.updateClient && this.delayTimer.markTimeIfDelay(this.world))
        {
            PacketDynamic packet = new PacketDynamic(this);
            GalacticraftCore.packetPipeline.sendToAllAround(packet,
                new NetworkRegistry.TargetPoint(GCCoreUtil.getDimensionID(this.world), this.getPos().getX(), this.getPos().getY(), this.getPos().getZ(), this.getPacketRange()));
            this.updateClient = false;
        }
    }

    @Override
    public int fill(EnumFacing from, FluidStack resource, boolean doFill)
    {
        if (resource == null)
        {
            return 0;
        }

        FluidStack copy = resource.copy();
        int totalUsed = 0;
        TileEntityFluidTank toFill = this.getLastTank();

        FluidStack fluid = toFill.fluidTank.getFluid();
        if (fluid != null && fluid.amount > 0 && !fluid.isFluidEqual(copy))
        {
            return 0;
        }

        while (toFill != null && copy.amount > 0)
        {
            int used = toFill.fluidTank.fill(copy, doFill);
            if (used > 0)
            {
                toFill.updateClient = true;
            }
            copy.amount -= used;
            totalUsed += used;
            toFill = this.getNextTank(toFill.getPos());
        }

        return totalUsed;
    }

    @Override
    public FluidStack drain(EnumFacing from, FluidStack resource, boolean doDrain)
    {
        if (resource == null)
        {
            return null;
        }
        TileEntityFluidTank last = this.getLastTank();
        if (!resource.isFluidEqual(last.fluidTank.getFluid()))
        {
            return null;
        }
        return this.drain(from, resource.amount, doDrain);
    }

    @Override
    public FluidStack drain(EnumFacing from, int maxDrain, boolean doDrain)
    {
        TileEntityFluidTank last = this.getLastTank();
        FluidStack stack = last.fluidTank.drain(maxDrain, doDrain);
        if (doDrain && stack != null && stack.amount > 0)
        {
            last.updateClient = true;
        }
        return stack;
    }

    @Override
    public boolean canFill(EnumFacing from, Fluid fluid)
    {
        return this.fluidTank.getFluid() == null || this.fluidTank.getFluid().getFluid() == null || fluid == null || this.fluidTank.getFluid().getFluid() == fluid;
    }

    @Override
    public boolean canDrain(EnumFacing from, Fluid fluid)
    {
        return fluid == null || this.fluidTank.getFluid() != null && this.fluidTank.getFluid().getFluid() == fluid;
    }

    @Override
    public FluidTankInfo[] getTankInfo(EnumFacing from)
    {
        FluidTank compositeTank = new FluidTank(this.fluidTank.getCapacity());
        TileEntityFluidTank last = this.getLastTank();

        if (last != null && last.fluidTank.getFluid() != null)
        {
            compositeTank.setFluid(last.fluidTank.getFluid().copy());
        } else
        {
            return new FluidTankInfo[]
            {compositeTank.getInfo()};
        }

        int capacity = last.fluidTank.getCapacity();
        last = this.getNextTank(last.getPos());

        while (last != null)
        {
            FluidStack fluid = last.fluidTank.getFluid();
            if (fluid == null || fluid.amount == 0)
            {

            } else if (!compositeTank.getFluid().isFluidEqual(fluid))
            {
                break;
            } else
            {
                compositeTank.getFluid().amount += fluid.amount;
            }

            capacity += last.fluidTank.getCapacity();
            last = this.getNextTank(last.getPos());
        }

        compositeTank.setCapacity(capacity);
        return new FluidTankInfo[]
        {compositeTank.getInfo()};
    }

    public void moveFluidDown()
    {
        TileEntityFluidTank next = this.getPreviousTank(this.getPos());
        if (next != null)
        {
            int used = next.fluidTank.fill(this.fluidTank.getFluid(), true);

            if (used > 0)
            {
                this.updateClient = true;
                next.updateClient = true;
                this.fluidTank.drain(used, true);
            }
        }
    }

    public TileEntityFluidTank getLastTank()
    {
        TileEntityFluidTank lastTank = this;

        while (true)
        {
            TileEntityFluidTank tank = this.getPreviousTank(lastTank.getPos());
            if (tank != null)
            {
                lastTank = tank;
            } else
            {
                break;
            }
        }

        return lastTank;
    }

    public TileEntityFluidTank getNextTank(BlockPos current)
    {
        TileEntity above = this.world.getTileEntity(current.up());
        if (above instanceof TileEntityFluidTank)
        {
            return (TileEntityFluidTank) above;
        }
        return null;
    }

    public TileEntityFluidTank getPreviousTank(BlockPos current)
    {
        TileEntity below = this.world.getTileEntity(current.down());
        if (below instanceof TileEntityFluidTank)
        {
            return (TileEntityFluidTank) below;
        }
        return null;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt)
    {
        super.readFromNBT(nbt);

        if (nbt.hasKey("fluidTank"))
        {
            this.fluidTank.readFromNBT(nbt.getCompoundTag("fluidTank"));
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound nbt)
    {
        super.writeToNBT(nbt);

        if (this.fluidTank.getFluid() != null) {
            nbt.setTag("fluidTank", this.fluidTank.writeToNBT(new NBTTagCompound()));
        }
        return nbt;
    }

    @Override
    public NBTTagCompound getUpdateTag()
    {
        return this.writeToNBT(new NBTTagCompound());
    }

    @Override
    public SPacketUpdateTileEntity getUpdatePacket()
    {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setString("net-type", "desc-packet");
        PacketDynamic packet = new PacketDynamic(this);
        ByteBuf buf = Unpooled.buffer();
        packet.encodeInto(buf);
        byte[] bytes = new byte[buf.readableBytes()];
        buf.readBytes(bytes);
        nbt.setByteArray("net-data", bytes);
        return new SPacketUpdateTileEntity(this.getPos(), 0, nbt);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt)
    {
        if (!this.world.isRemote)
        {
            return;
        }
        NBTTagCompound nbt = pkt.getNbtCompound();
        try
        {
            if ("desc-packet".equals(nbt.getString("net-type")))
            {
                byte[] bytes = nbt.getByteArray("net-data");
                ByteBuf data = Unpooled.wrappedBuffer(bytes);
                PacketDynamic packet = new PacketDynamic();
                packet.decodeInto(data);
                packet.handleClientSide(FMLClientHandler.instance().getClientPlayerEntity());
            }
        } catch (Throwable t)
        {
            throw new RuntimeException("[GC] Failed to read a packet! (" + nbt.getTag("net-type") + ", " + nbt.getTag("net-data"), t);
        }
    }

    @Override
    public void addExtraNetworkedData(List<Object> networkedList)
    {
        if (!this.world.isRemote)
        {
            if (this.fluidTank == null)
            {
                networkedList.add(0);
                networkedList.add("");
                networkedList.add(0);
            } else
            {
                networkedList.add(this.fluidTank.getCapacity());
                networkedList.add(this.fluidTank.getFluid() == null ? "" : this.fluidTank.getFluid().getFluid().getName());
                networkedList.add(this.fluidTank.getFluidAmount());
            }
        }
    }

    @Override
    public void readExtraNetworkedData(ByteBuf buffer)
    {
        if (this.world.isRemote)
        {
            int capacity = buffer.readInt();
            String fluidName = ByteBufUtils.readUTF8String(buffer);
            FluidTankGC fluidTank = new FluidTankGC(capacity, this);
            int amount = buffer.readInt();

            if (fluidName.isEmpty())
            {
                fluidTank.setFluid(null);
            } else
            {
                Fluid fluid = FluidRegistry.getFluid(fluidName);
                fluidTank.setFluid(new FluidStack(fluid, amount));
            }

            this.fluidTank = fluidTank;
        }
    }

    @Override
    public double getPacketRange()
    {
        return 40;
    }

    @Override
    public int getPacketCooldown()
    {
        return 1;
    }

    @Override
    public boolean isNetworkedTile()
    {
        return false;
    }

    @Override
    public boolean hasCapability(Capability<?> capability, @Nullable EnumFacing facing)
    {
        return capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY || super.hasCapability(capability, facing);
    }

    @Nullable
    @Override
    public <T> T getCapability(Capability<T> capability, @Nullable EnumFacing facing)
    {
        if (capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY)
        {
            return CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY.cast(new FluidHandlerWrapper(this, facing));
        }
        return super.getCapability(capability, facing);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox()
    {
        if (this.renderAABB == null)
        {
            this.renderAABB = new AxisAlignedBB(this.pos, this.pos.add(1, 1, 1));
        }
        return this.renderAABB;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public double getMaxRenderDistanceSquared()
    {
        return Constants.RENDERDISTANCE_MEDIUM;
    }
}
