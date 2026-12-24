/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets;

import java.util.List;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;

public interface IPlanetsModuleClient
{

    void preInit(FMLPreInitializationEvent event);

    void registerVariants();

    void init(FMLInitializationEvent event);

    void postInit(FMLPostInitializationEvent event);

    void getGuiIDs(List<Integer> idList);

    Object getGuiElement(Side side, int id, EntityPlayer player, World world, int x, int y, int z);

    void spawnParticle(String particleID, Vector3 position, Vector3 motion, Object... extraData);
}
