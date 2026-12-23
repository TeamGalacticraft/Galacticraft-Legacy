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

/**
 * Posted on the server when a player has arrived somewhere by space travel, just
 * before the lander, entry pod or parachute is set up. The player is already in
 * the new world, at the position where the descent would start. <p> Cancel this to
 * let the player arrive in another way. Then there is no lander, parachute or
 * parachest, and the player keeps the current position, which can be far above
 * the ground: move the player yourself. The contents of the rocket the player
 * came with are still in the player's Galacticraft stats.
 */
@Cancelable
public class PlayerArrivalEvent extends PlayerEvent
{

    public final World world;
    /**
     * Whether the player arrives inside a rocket which lands by itself
     */
    public final boolean ridingAutoRocket;

    public PlayerArrivalEvent(EntityPlayerMP player, World world, boolean ridingAutoRocket)
    {
        super(player);
        this.world = world;
        this.ridingAutoRocket = ridingAutoRocket;
    }
}
