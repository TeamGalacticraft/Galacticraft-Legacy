/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.wrappers;

import java.util.Arrays;
import java.util.List;
import net.minecraft.block.Block;

import lombok.Getter;

@Getter
public class BlockMetaList
{

    private final Block block;
    private final List<Integer> metaList;

    public BlockMetaList(Block blockID, Integer... metadata)
    {
        this(blockID, Arrays.asList(metadata));
    }

    public BlockMetaList(Block blockID, List<Integer> metadata)
    {
        this.block = blockID;
        this.metaList = metadata;
    }

    public void addMetadata(int meta)
    {
        this.metaList.add(meta);
    }

    public void removeMetadata(int meta)
    {
        this.metaList.remove(meta);
    }

    @Override
    public int hashCode()
    {
        return this.block.hashCode();
    }

    @Override
    public boolean equals(Object obj)
    {
        if (obj instanceof BlockMetaList)
        {
            return obj == this;
        }

        return false;
    }
}
