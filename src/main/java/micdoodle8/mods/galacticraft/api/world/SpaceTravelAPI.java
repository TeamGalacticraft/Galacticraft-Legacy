/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.world;

import java.util.Collection;
import javax.annotation.Nullable;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.galaxies.Satellite;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.PlanetSelectionHandler;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.server.permission.PermissionAPI;

/**
 * Space travel for add-ons which have their own vehicles. Only use this on the
 * server.
 */
public final class SpaceTravelAPI
{

    private SpaceTravelAPI()
    {
    }

    /**
     * Opens the planet selection for a pilot who does not use a Galacticraft
     * rocket. The passengers wait, and travel to the destination the pilot picks.
     * <p> A passenger gets their own planet selection if the pilot leaves the game,
     * or if the passenger may not enter the space station the pilot picked. <p>
     * Nobody gets a rocket back on arrival. Remove your vehicle and take care of
     * its contents before calling this.
     *
     * @param pilot the player who picks the destination
     * @param passengers the players who come along, can be empty
     * @param tier the rocket tier, this limits the possible destinations
     */
    public static void openPlanetSelection(EntityPlayerMP pilot, Collection<EntityPlayerMP> passengers, int tier)
    {
        PlanetSelectionHandler.open(pilot, passengers, tier);
    }

    /**
     * @return whether the player has the planet selection open and did not travel
     *         yet. This is false for waiting passengers.
     */
    public static boolean isSelectingPlanet(EntityPlayerMP player)
    {
        return GCPlayerStats.get(player).isUsingPlanetSelectionGui();
    }

    /**
     * @param homePlanetID the dimension ID of the body the space station orbits
     * @return the dimension ID of the player's space station, or null if the player
     *         has none there
     */
    @Nullable
    public static Integer getSpaceStation(EntityPlayerMP player, int homePlanetID)
    {
        Integer stationID = GCPlayerStats.get(player).getSpaceStationDimensionData().get(homePlanetID);
        // 0 and -1 both mean that there is no station
        return stationID == null || stationID == 0 || stationID == -1 ? null : stationID;
    }

    /**
     * Finds the player's space station, or creates it for free if there is none
     * yet.
     *
     * @param homePlanetID the dimension ID of the body the space station orbits
     * @return the dimension ID of the space station, or null if the player has none
     *         and may not create one there
     */
    @Nullable
    public static Integer getOrCreateSpaceStation(EntityPlayerMP player, int homePlanetID)
    {
        Integer stationID = getSpaceStation(player, homePlanetID);

        if (stationID == null && canHaveSpaceStation(homePlanetID) && !ConfigManagerCore.disableSpaceStationCreation && PermissionAPI.hasPermission(player, Constants.PERMISSION_CREATE_STATION))
        {
            WorldUtil.bindSpaceStationToNewDimension(player.world, player, homePlanetID);
            stationID = getSpaceStation(player, homePlanetID);
        }

        return stationID;
    }

    /**
     * @param homePlanetID the dimension ID of a celestial body
     * @return whether space stations can orbit this body
     */
    public static boolean canHaveSpaceStation(int homePlanetID)
    {
        for (Satellite satellite : GalaxyRegistry.getRegisteredSatellites().values())
        {
            if (satellite.getParentPlanet().getDimensionID() == homePlanetID)
            {
                return true;
            }
        }

        return false;
    }
}
