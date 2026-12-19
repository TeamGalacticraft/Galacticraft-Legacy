/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus;

import micdoodle8.mods.galacticraft.api.world.BiomeData;
import micdoodle8.mods.galacticraft.planets.venus.world.gen.BiomeGenFlatVenus;
import micdoodle8.mods.galacticraft.planets.venus.world.gen.BiomeGenVenusMountain;
import micdoodle8.mods.galacticraft.planets.venus.world.gen.BiomeGenVenusValley;
import net.minecraft.world.biome.Biome;

public class VenusBiomes
{
	public static final Biome venusFlat = new BiomeGenFlatVenus(BiomeData.builder().biomeName("Venus Flat").baseHeight(0.5F).heightVariation(0.4F).temperature(4.0F).build());
	public static final Biome venusMountain = new BiomeGenVenusMountain(BiomeData.builder().biomeName("Venus Mountain").baseHeight(2.0F).heightVariation(1.0F).temperature(4.0F).build());
	public static final Biome venusValley = new BiomeGenVenusValley(BiomeData.builder().biomeName("Venus Valley").baseHeight(-0.4F).heightVariation(0.2F).temperature(4.0F).build());
}
