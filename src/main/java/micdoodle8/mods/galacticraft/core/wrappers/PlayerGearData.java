/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.wrappers;

import lombok.Getter;
import lombok.Setter;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerHandler;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

public class PlayerGearData
{

    @Getter
    private final EntityPlayer player;
    @Setter
    @Getter
    private int mask;
    @Setter
    @Getter
    private int gear;
    @Setter
    @Getter
    private int leftTank;
    @Setter
    @Getter
    private int rightTank;
    private final int[] thermalPadding;
    @Setter
    @Getter
    private ResourceLocation parachute;
    @Setter
    @Getter
    private int frequencyModule;
    @Setter
    @Getter
    private int shieldController;

    public PlayerGearData(EntityPlayer player)
    {
        this(player, GCPlayerHandler.GEAR_NOT_PRESENT, GCPlayerHandler.GEAR_NOT_PRESENT, GCPlayerHandler.GEAR_NOT_PRESENT, GCPlayerHandler.GEAR_NOT_PRESENT, GCPlayerHandler.GEAR_NOT_PRESENT, new int[]
        {GCPlayerHandler.GEAR_NOT_PRESENT, GCPlayerHandler.GEAR_NOT_PRESENT, GCPlayerHandler.GEAR_NOT_PRESENT, GCPlayerHandler.GEAR_NOT_PRESENT});
    }

    public PlayerGearData(EntityPlayer player, int mask, int gear, int leftTank, int rightTank, int frequencyModule, int[] thermalPadding)
    {
        this.player = player;
        this.mask = mask;
        this.gear = gear;
        this.leftTank = leftTank;
        this.rightTank = rightTank;
        this.frequencyModule = frequencyModule;
        this.thermalPadding = thermalPadding;
    }

    public int getThermalPadding(int slot)
    {
        if (slot >= 0 && slot < this.thermalPadding.length)
        {
            return this.thermalPadding[slot];
        }

        return -1;
    }

    public void setThermalPadding(int slot, int thermalPadding)
    {
        if (slot >= 0 && slot < this.thermalPadding.length)
        {
            this.thermalPadding[slot] = thermalPadding;
        }
    }

    @Override
    public int hashCode()
    {
        return PlayerUtil.getName(this.player).hashCode();
    }

    @Override
    public boolean equals(Object obj)
    {
        if (obj instanceof PlayerGearData)
        {
            return PlayerUtil.getName(((PlayerGearData) obj).player).equals(PlayerUtil.getName(this.player));
        }

        return false;
    }
}
