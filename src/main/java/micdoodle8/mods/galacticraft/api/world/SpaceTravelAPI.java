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

/** Only use this on the server. */
public final class SpaceTravelAPI
{

    private SpaceTravelAPI()
    {
    }

    /** Remove your vehicle and its contents first: nobody gets a rocket back on arrival. */
    public static void openPlanetSelection(EntityPlayerMP pilot, Collection<EntityPlayerMP> passengers, int tier)
    {
        PlanetSelectionHandler.open(pilot, passengers, tier);
    }

    /** False for passengers who wait for the pilot. */
    public static boolean isSelectingPlanet(EntityPlayerMP player)
    {
        return GCPlayerStats.get(player).isUsingPlanetSelectionGui();
    }

    @Nullable
    public static Integer getSpaceStation(EntityPlayerMP player, int homePlanetID)
    {
        Integer stationID = GCPlayerStats.get(player).getSpaceStationDimensionData().get(homePlanetID);
        // 0 and -1 both mean that there is no station
        return stationID == null || stationID == 0 || stationID == -1 ? null : stationID;
    }

    /** Null if the player has none and may not create one there. */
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
