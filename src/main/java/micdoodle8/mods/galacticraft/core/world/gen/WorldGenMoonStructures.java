/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen;

import java.util.Random;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.world.gen.structure.MoonBase;
import micdoodle8.mods.galacticraft.core.world.gen.structure.MoonCrashedFreighter;
import micdoodle8.mods.galacticraft.core.world.gen.structure.MoonCrashedSatellite;
import micdoodle8.mods.galacticraft.core.world.gen.structure.MoonExtractionSite;
import micdoodle8.mods.galacticraft.core.world.gen.structure.MoonStructure;
import micdoodle8.mods.galacticraft.core.world.gen.structure.MoonSurveyCamp;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;

public class WorldGenMoonStructures
{

    private static final int SEED_SALT = 72518391;
    private static final int STRUCTURE_TYPES = 5;

    public static ChunkPos getStructureChunk(World world, int regionX, int regionZ)
    {
        final Random rand = getRandom(world, regionX, regionZ);
        final int spacing = ConfigManagerCore.moonStructureSpacing;
        // Keeps structures of neighbouring squares apart
        final int range = spacing - spacing / 3;
        return new ChunkPos(regionX * spacing + rand.nextInt(range), regionZ * spacing + rand.nextInt(range));
    }

    private static Random getRandom(World world, int regionX, int regionZ)
    {
        return new Random(regionX * 341873128712L + regionZ * 132897987541L + world.getSeed() + SEED_SALT);
    }

    // Own random numbers, so that terrain and ores of existing seeds stay the same
    public void generate(World world, int chunkX, int chunkZ)
    {
        final int regionX = Math.floorDiv(chunkX, ConfigManagerCore.moonStructureSpacing);
        final int regionZ = Math.floorDiv(chunkZ, ConfigManagerCore.moonStructureSpacing);

        if (!getStructureChunk(world, regionX, regionZ).equals(new ChunkPos(chunkX, chunkZ)))
        {
            return;
        }

        final Random rand = new Random(getRandom(world, regionX, regionZ).nextLong());
        // Only the 2x2 chunks from here on are loaded, structures must not reach out of them
        final BlockPos corner = new BlockPos(chunkX * 16 + 2, 0, chunkZ * 16 + 2);
        final int type = rand.nextInt(STRUCTURE_TYPES);

        for (int i = 0; i < STRUCTURE_TYPES; i++)
        {
            if (create((type + i) % STRUCTURE_TYPES, world, rand, corner).generate())
            {
                return;
            }
        }
    }

    public static MoonStructure create(int type, World world, Random rand, BlockPos corner)
    {
        switch (type)
        {
            case 0:
                return new MoonCrashedFreighter(world, rand, corner);
            case 1:
                return new MoonBase(world, rand, corner);
            case 2:
                return new MoonSurveyCamp(world, rand, corner);
            case 3:
                return new MoonCrashedSatellite(world, rand, corner);
            default:
                return new MoonExtractionSite(world, rand, corner);
        }
    }
}
