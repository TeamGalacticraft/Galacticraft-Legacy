/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.event.celestial;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.eventhandler.Cancelable;

/** If canceled there is no lander or parachute, and the player stays where the descent would start. */
@Cancelable
public class PlayerArrivalEvent extends PlayerEvent
{

    public final World world;
    public final boolean ridingAutoRocket;

    public PlayerArrivalEvent(EntityPlayerMP player, World world, boolean ridingAutoRocket)
    {
        super(player);
        this.world = world;
        this.ridingAutoRocket = ridingAutoRocket;
    }
}
