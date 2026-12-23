/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import micdoodle8.mods.galacticraft.api.world.SpaceTravelAPI;
import micdoodle8.mods.galacticraft.core.entities.EntityCelestialFake;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;

/**
 * Keeps track of players who travel without a Galacticraft rocket, see
 * {@link SpaceTravelAPI#openPlanetSelection}
 */
public class PlanetSelectionHandler
{

    /** Space between the landers of the passengers, in blocks */
    private static final int LANDER_DISTANCE = 8;
    private static final List<Selection> selections = new ArrayList<>();

    private static class Selection
    {

        private final EntityPlayerMP pilot;
        private final List<EntityPlayerMP> passengers = new ArrayList<>();
        private final int tier;

        private Selection(EntityPlayerMP pilot, int tier)
        {
            this.pilot = pilot;
            this.tier = tier;
        }
    }

    public static void open(EntityPlayerMP pilot, Collection<EntityPlayerMP> passengers, int tier)
    {
        forget(pilot);
        Selection selection = new Selection(pilot, tier);
        prepare(pilot, 0);
        WorldUtil.toCelestialSelection(pilot, GCPlayerStats.get(pilot), tier);

        for (EntityPlayerMP passenger : passengers)
        {
            if (passenger != pilot && !selection.passengers.contains(passenger))
            {
                forget(passenger);
                selection.passengers.add(passenger);
                prepare(passenger, selection.passengers.size() * LANDER_DISTANCE);
                passenger.dismountRidingEntity();
                EntityCelestialFake holder = new EntityCelestialFake(passenger.world, passenger.posX, passenger.posY, passenger.posZ);
                passenger.world.spawnEntity(holder);
                passenger.startRiding(holder, true);
            }
        }

        selections.add(selection);
    }

    private static void forget(EntityPlayerMP player)
    {
        selections.removeIf(selection -> selection.pilot == player && selection.passengers.isEmpty());

        for (Selection selection : selections)
        {
            selection.passengers.remove(player);
        }
    }

    /**
     * Removes what is left from the last rocket, or the player would get it again
     */
    private static void prepare(EntityPlayerMP player, int offset)
    {
        GCPlayerStats stats = GCPlayerStats.get(player);
        stats.setCoordsTeleportedFromX(player.posX + offset);
        stats.setCoordsTeleportedFromZ(player.posZ);
        stats.setRocketStacks(NonNullList.withSize(2, ItemStack.EMPTY));
        stats.setRocketItem(null);
        stats.setLaunchpadStack(null);
        stats.setFuelLevel(0);
    }

    private static boolean isWaiting(EntityPlayerMP passenger)
    {
        return !passenger.hasDisconnected() && !passenger.isDead && passenger.getRidingEntity() instanceof EntityCelestialFake;
    }

    /**
     * @return whether the pilot has a rocket which has to come along
     */
    public static boolean hasRocket(EntityPlayerMP pilot)
    {
        return selections.stream().noneMatch(selection -> selection.pilot == pilot);
    }

    /**
     * The pilot has travelled to this dimension, so bring the passengers.
     */
    public static void onPilotArrived(EntityPlayerMP pilot, int dimensionID)
    {
        for (Selection selection : new ArrayList<>(selections))
        {
            if (selection.pilot != pilot)
            {
                continue;
            }

            selections.remove(selection);

            for (EntityPlayerMP passenger : selection.passengers)
            {
                if (!isWaiting(passenger))
                {
                    continue;
                }

                if (WorldUtil.getPossibleDimensionsForSpaceshipTier(selection.tier, passenger).contains(dimensionID))
                {
                    WorldUtil.transferEntityToDimension(passenger, dimensionID, (WorldServer) passenger.world, false, null);
                    GCPlayerStats.get(passenger).setTeleportCooldown(10);
                } else
                {
                    open(passenger, Collections.emptyList(), selection.tier);
                }
            }
        }
    }

    public static void onServerTick()
    {
        for (Selection selection : new ArrayList<>(selections))
        {
            selection.passengers.removeIf(passenger -> !isWaiting(passenger));

            if (selection.pilot.hasDisconnected() || !SpaceTravelAPI.isSelectingPlanet(selection.pilot))
            {
                selections.remove(selection);

                // Nobody picks a destination for them any more
                for (EntityPlayerMP passenger : selection.passengers)
                {
                    open(passenger, Collections.emptyList(), selection.tier);
                }
            }
        }
    }

    /**
     * Waiting passengers cannot get out, so they pick a destination themselves when
     * they come back. This is called before the player is saved.
     */
    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerLoggedOutEvent event)
    {
        for (Selection selection : selections)
        {
            if (selection.passengers.remove(event.player))
            {
                GCPlayerStats stats = GCPlayerStats.get(event.player);
                stats.setSpaceshipTier(selection.tier);
                stats.setUsingPlanetSelectionGui(true);
            }
        }
    }
}
