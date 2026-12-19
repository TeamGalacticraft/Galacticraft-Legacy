/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen;

import java.util.Random;

import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.init.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraft.world.gen.structure.template.PlacementSettings;
import net.minecraft.world.gen.structure.template.Template;
import net.minecraft.world.gen.structure.template.TemplateManager;

public class WorldGenSpaceStation extends WorldGenerator
{
	private static final ResourceLocation SPACE_STATION_ID = new ResourceLocation(Constants.ASSET_PREFIX, "space_station");

	@Override
	public boolean generate(World world, Random random, BlockPos blockPos)
	{
		MinecraftServer server = world.getMinecraftServer();
		TemplateManager templateManager = world.getSaveHandler().getStructureTemplateManager();
		PlacementSettings placementSettings = new PlacementSettings().setRotation(Rotation.NONE).setReplacedBlock(Blocks.STRUCTURE_VOID);
		Template template = templateManager.getTemplate(server, SPACE_STATION_ID);
		template.addBlocksToWorldChunk(world, blockPos, placementSettings);
		return true;
	}
}
