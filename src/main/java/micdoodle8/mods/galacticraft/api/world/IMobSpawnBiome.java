/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.world;

import java.util.List;

import net.minecraft.world.biome.Biome.SpawnListEntry;

/**
 * Implement this on any Galacticraft World Provider biome registered for a
 * Celestial Body
 */
public interface IMobSpawnBiome
{

    void initialiseMobLists(List<SpawnListEntry> mobInfo);
}
