/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.tile;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.transmission.tile.ITransmitter;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class NetworkFinderSolar
{

    public World worldObj;
    public BlockVec3 start;
    private final BlockVec3 toIgnore;

    private final Set<BlockVec3> iterated = new HashSet<>();
    public List<ITransmitter> found = new LinkedList<>();

    public NetworkFinderSolar(World world, BlockVec3 location, BlockVec3 ignore)
    {
        this.worldObj = world;
        this.start = location;

        this.toIgnore = ignore;
    }

    private void loopAll(int x, int y, int z, int dirIn)
    {
        BlockVec3 obj = null;
        for (int dir = 0; dir < 6; dir++)
        {
            if (dir == dirIn)
            {
                continue;
            }
            switch (dir)
            {
                case 0:
                    obj = new BlockVec3(x, y - 1, z);
                    break;
                case 1:
                    obj = new BlockVec3(x, y + 1, z);
                    break;
                case 2:
                    obj = new BlockVec3(x, y, z - 1);
                    break;
                case 3:
                    obj = new BlockVec3(x, y, z + 1);
                    break;
                case 4:
                    obj = new BlockVec3(x - 1, y, z);
                    break;
                case 5:
                    obj = new BlockVec3(x + 1, y, z);
                    break;
            }

            if (!this.iterated.contains(obj))
            {
                this.iterated.add(obj);

                TileEntity tileEntity = this.worldObj.getTileEntity(new BlockPos(obj.x, obj.y, obj.z));

                if (tileEntity instanceof ITransmitter && ((ITransmitter) tileEntity).getNetworkType() == NetworkType.SOLAR_MODULE)
                {
                    this.found.add((ITransmitter) tileEntity);
                    this.loopAll(obj.x, obj.y, obj.z, dir ^ 1);
                }
            }
        }
    }

    public List<ITransmitter> exploreNetwork()
    {
        TileEntity tile = this.start.getTileEntity(this.worldObj);
        if (tile instanceof ITransmitter && ((ITransmitter) tile).getNetworkType() == NetworkType.SOLAR_MODULE)
        {
            this.iterated.add(this.start);
            this.iterated.add(this.toIgnore);
            this.found.add((ITransmitter) tile);
            this.loopAll(this.start.x, this.start.y, this.start.z, 6);
        }

        return this.found;
    }
}
