/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.world.gen;

import micdoodle8.mods.galacticraft.annotations.ForRemoval;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.BiomeProviderSpace;
import net.minecraft.world.biome.Biome;

@Deprecated
@ForRemoval(deadline = "4.1.0")
public class BiomeProviderMars extends BiomeProviderSpace
{
    @Override
    public Biome getBiome()
    {
        return BiomeMars.marsFlat;
    }
}
