/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import net.minecraft.world.World;

public class DelayTimer
{

    private long lastMark = Long.MIN_VALUE;
    private final long internalDelay;

    public DelayTimer(long delay)
    {
        this.internalDelay = delay;
    }

    public boolean markTimeIfDelay(World world)
    {
        return this.markTimeIfDelay(world, this.internalDelay);
    }

    public boolean markTimeIfDelay(World world, long delay)
    {
        if (world == null)
        {
            return false;
        }

        long currentTime = world.getTotalWorldTime();

        if (currentTime < this.lastMark)
        {
            this.lastMark = currentTime;
            return false;
        } else if (this.lastMark + delay <= currentTime)
        {
            this.lastMark = currentTime;
            return true;
        } else
        {
            return false;
        }
    }
}
