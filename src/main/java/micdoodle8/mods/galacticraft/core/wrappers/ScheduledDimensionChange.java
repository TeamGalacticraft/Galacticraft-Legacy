/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.wrappers;

import net.minecraft.entity.player.EntityPlayerMP;

import lombok.Getter;
import lombok.Setter;

@Setter
public class ScheduledDimensionChange
{

    @Getter
    private EntityPlayerMP player;
    private int dimensionName;

    public ScheduledDimensionChange(EntityPlayerMP player, int dimensionName)
    {
        this.player = player;
        this.dimensionName = dimensionName;
    }

    public int getDimensionId()
    {
        return this.dimensionName;
    }

}
