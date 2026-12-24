/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.tick;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import micdoodle8.mods.galacticraft.planets.venus.tile.SolarModuleNetwork;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntitySolarTransmitter;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;

public class VenusTickHandlerServer
{

    private static final List<SolarModuleNetwork> solarModuleNetworks = new ArrayList<>();
    public static final List<TileEntitySolarTransmitter> solarTransmitterUpdates = new LinkedList<>();

    public static void addSolarNetwork(SolarModuleNetwork network)
    {
        solarModuleNetworks.add(network);
    }

    public static void removeSolarNetwork(SolarModuleNetwork network)
    {
        solarModuleNetworks.remove(network);
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event)
    {
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        // Prevent issues when clients switch to LAN servers
        if (server == null)
        {
            return;
        }

        if (event.phase == Phase.END)
        {
            solarModuleNetworks.removeIf(network -> network.getTransmitters().isEmpty());

            int maxPasses = 10;
            while (!solarTransmitterUpdates.isEmpty())
            {
                List<TileEntitySolarTransmitter> pass = new LinkedList<>(solarTransmitterUpdates);
                solarTransmitterUpdates.clear();
                for (TileEntitySolarTransmitter newTile : pass)
                {
                    if (!newTile.isInvalid())
                    {
                        newTile.refresh();
                    }
                }

                if (--maxPasses <= 0)
                {
                    break;
                }
            }
        }
    }
}
