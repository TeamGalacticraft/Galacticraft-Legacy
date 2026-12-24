/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.energy.tile;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.util.CompatibilityManager;
import micdoodle8.mods.miccore.Annotations.RuntimeInterface;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class TileCableIC2Sealed extends TileEntity
{

    private static boolean onLoadedDone;
    private static boolean loadStateDone;
    private static boolean rSWTDone;
    private static boolean cableFieldsDone;
    private static Method onLoaded;
    private static Field loadState;
    private static Method requestSingleWorldTick;
    private static Field fieldInsulation;
    private static Field fieldCableType;

    @RuntimeInterface(clazz = "ic2.core.block.wiring.TileEntityCable", modID = CompatibilityManager.modidIC2, deobfName = "EXTENDS")
    public TileCableIC2Sealed setupInsulation(Object cableType, int insulation)
    {
        if (!cableFieldsDone)
            this.getCableFields();
        try
        {
            if (fieldInsulation != null)
                fieldInsulation.set(this, insulation);
            if (cableType != null)
            {
                if (fieldCableType != null)
                    fieldCableType.set(this, cableType);
            }
        } catch (Exception ignore)
        {
        }

        return this;
    }

    @Override
    public void validate()
    {
        this.tileEntityInvalid = false;
        World world = this.getWorld();
        if (this.hasWorld() && this.pos != null)
        {
            try
            {
                if (!loadStateDone)
                    this.getLoadState();
                if (loadState != null)
                    loadState.set(this, (byte) 1);
                Object tickHandler = CompatibilityManager.fieldIC2tickhandler.get(null);
                if (!rSWTDone)
                    this.getRSWT(tickHandler);
                if (requestSingleWorldTick != null)
                    requestSingleWorldTick.invoke(tickHandler, world, this);
            } catch (Exception ignore)
            {
            }
        }
    }

    @RuntimeInterface(clazz = "ic2.core.IWorldTickCallback", modID = CompatibilityManager.modidIC2)
    public void onTick(World worldIn)
    {
        if (!this.isInvalid() && this.world.isBlockLoaded(this.pos) && this.world.getBlockState(this.pos).getBlock() == GCBlocks.sealableBlock && this.world.getTileEntity(this.pos) == this)
        {
            if (!onLoadedDone)
                this.getOnLoaded();
            if (onLoaded != null)
            {
                try
                {
                    onLoaded.invoke(this);
                } catch (Exception ignore)
                {
                }
            }
        }
    }

    private void getOnLoaded()
    {
        Class<?> ic2Tile = this.getClass().getSuperclass().getSuperclass();
        try
        {
            onLoaded = ic2Tile.getDeclaredMethod("onLoaded");
        } catch (NoSuchMethodException e)
        {
            ic2Tile = this.getClass().getSuperclass();
            try
            {
                onLoaded = ic2Tile.getDeclaredMethod("onLoaded");
            } catch (Exception ex)
            {
                ex.printStackTrace();
            }
        } catch (SecurityException e)
        {
            e.printStackTrace();
        }
        onLoadedDone = true;
    }

    private void getLoadState()
    {
        Class<?> tileIC2 = this.getClass().getSuperclass().getSuperclass();
        try
        {
            loadState = tileIC2.getDeclaredField("loadState");
            loadState.setAccessible(true);
        } catch (NoSuchFieldException e)
        {
            tileIC2 = this.getClass().getSuperclass();
            try
            {
                loadState = tileIC2.getDeclaredField("loadState");
                loadState.setAccessible(true);
            } catch (Exception ex)
            {
                ex.printStackTrace();
            }
        } catch (SecurityException e)
        {
            e.printStackTrace();
        }
        loadStateDone = true;
    }

    private void getRSWT(Object tickHandler)
    {
        for (Method m : tickHandler.getClass().getMethods())
        {
            if (m.getName().equals("requestSingleWorldTick"))
            {
                requestSingleWorldTick = m;
                break;
            }
        }
        rSWTDone = true;
    }

    private void getCableFields()
    {
        Class<?> tileIC2 = this.getClass().getSuperclass();
        try
        {
            fieldInsulation = tileIC2.getDeclaredField("insulation");
            fieldInsulation.setAccessible(true);
        } catch (NoSuchFieldException | SecurityException e)
        {
            e.printStackTrace();
        }
        try
        {
            fieldCableType = tileIC2.getDeclaredField("cableType");
            fieldCableType.setAccessible(true);
        } catch (NoSuchFieldException | SecurityException e)
        {
            e.printStackTrace();
        }
        cableFieldsDone = true;
    }
}
