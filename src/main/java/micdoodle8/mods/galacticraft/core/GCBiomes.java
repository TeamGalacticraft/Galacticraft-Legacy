/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core;

import micdoodle8.mods.galacticraft.api.world.BiomeData;
import micdoodle8.mods.galacticraft.core.world.gen.BiomeFlatMoon;
import micdoodle8.mods.galacticraft.core.world.gen.BiomeOrbit;
import net.minecraft.world.biome.Biome;

public class GCBiomes
{
	public static final Biome space = new BiomeOrbit(BiomeData.builder().biomeName("Space").build());
	public static final Biome moonFlat = new BiomeFlatMoon(BiomeData.builder().biomeName("Moon").baseHeight(1.5F).heightVariation(0.4F).build());
}
