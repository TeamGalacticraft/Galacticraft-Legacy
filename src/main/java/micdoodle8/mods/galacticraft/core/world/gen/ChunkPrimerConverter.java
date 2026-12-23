/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

public class ChunkPrimerConverter
{

    /**
     * Gives the same chunk as {@link Chunk#Chunk(World, ChunkPrimer, int, int)},
     * but is faster for primers which are mostly air: it only looks at the
     * blocks below the given height, and only asks for the material when the
     * block changes.
     *
     * @param height the primer must be empty from this y level upwards
     */
    public static Chunk createChunk(World world, ChunkPrimer primer, int chunkX, int chunkZ, int height)
    {
        final Chunk chunk = new Chunk(world, chunkX, chunkZ);
        final ExtendedBlockStorage[] storageArrays = chunk.getBlockStorageArray();
        final boolean hasSkyLight = world.provider.hasSkyLight();
        IBlockState lastState = Blocks.AIR.getDefaultState();
        boolean isAir = true;

        for (int x = 0; x < 16; ++x)
        {
            for (int z = 0; z < 16; ++z)
            {
                for (int y = 0; y < height; ++y)
                {
                    final IBlockState state = primer.getBlockState(x, y, z);

                    if (state != lastState)
                    {
                        lastState = state;
                        isAir = state.getMaterial() == Material.AIR;
                    }

                    if (!isAir)
                    {
                        ExtendedBlockStorage storage = storageArrays[y >> 4];

                        if (storage == null)
                        {
                            storage = new ExtendedBlockStorage(y >> 4 << 4, hasSkyLight);
                            storageArrays[y >> 4] = storage;
                        }

                        storage.set(x, y & 15, z, state);
                    }
                }
            }
        }

        return chunk;
    }
}
