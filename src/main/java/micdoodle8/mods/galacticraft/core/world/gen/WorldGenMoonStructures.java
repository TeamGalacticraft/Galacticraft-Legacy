/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen;

import java.util.Random;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockBasic;
import micdoodle8.mods.galacticraft.core.blocks.BlockBasicMoon;
import micdoodle8.mods.galacticraft.core.blocks.BlockBrightLamp;
import micdoodle8.mods.galacticraft.core.entities.EntityFlag;
import micdoodle8.mods.galacticraft.core.entities.EntityLander;
import micdoodle8.mods.galacticraft.core.event.LootHandlerGC;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFallenMeteor;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;

/**
 * Small things earlier visitors left on the moon: a landing site, a buried
 * outpost and a crashed satellite. <p> The moon is divided into squares, with one
 * structure in each of them. All structures are small enough to be generated
 * while a single chunk is decorated.
 */
public class WorldGenMoonStructures
{

    private static final int SEED_SALT = 72518391;
    private static final IBlockState AIR = Blocks.AIR.getDefaultState();
    private static final IBlockState TURF = ChunkProviderMoon.BLOCK_TOP;
    private static final IBlockState ROCK = ChunkProviderMoon.BLOCK_LOWER;
    private static final IBlockState FLOOR = GCBlocks.basicBlock.getDefaultState().withProperty(BlockBasic.BASIC_TYPE, BlockBasic.EnumBlockBasic.ALUMINUM_DECORATION_BLOCK_0);
    private static final IBlockState WALL = GCBlocks.basicBlock.getDefaultState().withProperty(BlockBasic.BASIC_TYPE, BlockBasic.EnumBlockBasic.ALUMINUM_DECORATION_BLOCK_1);

    // Size of the outpost, including the walls
    private static final int OUTPOST_X = 13;
    private static final int OUTPOST_Y = 5;
    private static final int OUTPOST_Z = 9;
    private static final int OUTPOST_DEPTH = 4;

    /**
     * @return the chunk with the structure of this square
     */
    public static ChunkPos getStructureChunk(World world, int regionX, int regionZ)
    {
        final Random rand = getRandom(world, regionX, regionZ);
        final int spacing = ConfigManagerCore.moonStructureSpacing;
        // Leave a gap, so that the structures of two squares are never side by side
        final int range = spacing - spacing / 3;
        return new ChunkPos(regionX * spacing + rand.nextInt(range), regionZ * spacing + rand.nextInt(range));
    }

    private static Random getRandom(World world, int regionX, int regionZ)
    {
        return new Random(regionX * 341873128712L + regionZ * 132897987541L + world.getSeed() + SEED_SALT);
    }

    /**
     * This has its own random numbers, to not change what else generates on the moon
     */
    public void generate(World world, int chunkX, int chunkZ)
    {
        final int regionX = Math.floorDiv(chunkX, ConfigManagerCore.moonStructureSpacing);
        final int regionZ = Math.floorDiv(chunkZ, ConfigManagerCore.moonStructureSpacing);

        if (!getStructureChunk(world, regionX, regionZ).equals(new ChunkPos(chunkX, chunkZ)))
        {
            return;
        }

        final Random rand = new Random(getRandom(world, regionX, regionZ).nextLong());
        // The usual offset, so that all chunks around this area are loaded
        final BlockPos origin = new BlockPos(chunkX * 16 + 8, 0, chunkZ * 16 + 8);
        final int type = rand.nextInt(3);

        // If one does not fit here, try the others
        for (int i = 0; i < 3; i++)
        {
            if (this.generate(world, rand, origin, (type + i) % 3))
            {
                return;
            }
        }
    }

    private boolean generate(World world, Random rand, BlockPos origin, int type)
    {
        switch (type)
        {
            case 0:
                return this.generateLandingSite(world, rand, origin.add(7, 0, 7));
            case 1:
                return this.generateCrashedSatellite(world, rand, origin.add(7, 0, 7));
            default:
                return this.generateOutpost(world, rand, origin.add(1, 0, 3));
        }
    }

    private boolean generateLandingSite(World world, Random rand, BlockPos center)
    {
        if (!this.isGround(world, center.add(-4, 0, -4), 12, 9, 4))
        {
            return false;
        }

        final BlockPos pad = world.getHeight(center);
        this.level(world, pad, 1);
        final int missing = rand.nextInt(9);

        for (int i = 0; i < 9; i++)
        {
            // Without all nine blocks this does not turn into a working launch pad
            if (i != missing && rand.nextInt(6) != 0)
            {
                this.set(world, pad.add(i % 3 - 1, 0, i / 3 - 1), GCBlocks.landingPad.getDefaultState());
            }
        }

        final BlockPos landerPos = new BlockPos(center.getX() + 5, pad.getY(), center.getZ());
        this.level(world, landerPos, 2);
        final EntityLander lander = new EntityLander(world);
        lander.setSizeInventory(3);
        lander.setPosition(landerPos.getX() + 0.5D, landerPos.getY(), landerPos.getZ() + 0.5D);
        // It landed long ago
        lander.onGround = true;
        world.spawnEntity(lander);

        final BlockPos flagPos = world.getHeight(center.add(-3, 0, 2));
        final EntityFlag flag = new EntityFlag(world, flagPos.getX() + 0.5D, flagPos.getY(), flagPos.getZ() + 0.5D, rand.nextInt(360));
        flag.setType(0);
        world.spawnEntity(flag);

        this.setChest(world, rand, world.getHeight(center.add(-3, 0, -2)), EnumFacing.EAST, LootHandlerGC.TABLE_MOON_LANDING_SITE);
        return true;
    }

    private boolean generateCrashedSatellite(World world, Random rand, BlockPos center)
    {
        final int radius = 5;

        if (!this.isGround(world, center.add(-radius, 0, -radius), radius * 2 + 1, radius * 2 + 1, 7))
        {
            return false;
        }

        final int surface = world.getHeight(center).getY();

        for (int x = -radius - 1; x <= radius + 1; x++)
        {
            for (int z = -radius - 1; z <= radius + 1; z++)
            {
                final int distanceSq = x * x + z * z;
                final BlockPos top = world.getHeight(center.add(x, 0, z));

                if (distanceSq <= radius * radius)
                {
                    final int bottom = surface - (int) Math.round(Math.sqrt(radius * radius - distanceSq) * 0.8D);

                    for (int y = top.getY() - 1; y >= bottom; y--)
                    {
                        this.set(world, new BlockPos(top.getX(), y, top.getZ()), AIR);
                    }

                    final BlockPos floor = new BlockPos(top.getX(), Math.min(bottom, top.getY()) - 1, top.getZ());
                    this.set(world, floor, ROCK);
                } else if (distanceSq <= (radius + 1) * (radius + 1) && rand.nextBoolean() && this.isMoon(world.getBlockState(top.down())))
                {
                    // Thrown out by the impact
                    this.set(world, top, TURF);
                }
            }
        }

        // The body, with a wing on each side. One of them is broken off.
        final BlockPos body = new BlockPos(center.getX(), surface - 4, center.getZ());
        this.set(world, body.north(), WALL);
        this.set(world, body.south(), WALL);
        this.set(world, body.up().north(), FLOOR);
        this.setChest(world, rand, body, EnumFacing.EAST, LootHandlerGC.TABLE_MOON_CRASHED_SATELLITE);

        this.set(world, body.up(2).north(), Blocks.IRON_BARS.getDefaultState());

        for (int i = 2; i <= 3; i++)
        {
            this.set(world, body.add(0, 1, -i), GCBlocks.grating.getDefaultState());
        }

        this.set(world, world.getHeight(center.add(2, 0, 3)), GCBlocks.grating.getDefaultState());
        this.set(world, world.getHeight(center.add(3, 0, 2)), GCBlocks.grating.getDefaultState());

        final BlockPos meteorPos = world.getHeight(center.add(-2, 0, 1));
        this.set(world, meteorPos, GCBlocks.fallenMeteor.getDefaultState());
        final TileEntity meteor = world.getTileEntity(meteorPos);

        if (meteor instanceof TileEntityFallenMeteor)
        {
            ((TileEntityFallenMeteor) meteor).setHeatLevel(0);
        }

        return true;
    }

    /**
     * Three rooms in a row, with a ladder up to a small crater
     */
    private boolean generateOutpost(World world, Random rand, BlockPos corner)
    {
        if (!this.isGround(world, corner, OUTPOST_X, OUTPOST_Z, 10))
        {
            return false;
        }

        int lowest = 255;

        for (int x = 0; x < OUTPOST_X; x++)
        {
            for (int z = 0; z < OUTPOST_Z; z++)
            {
                lowest = Math.min(lowest, world.getHeight(corner.add(x, 0, z)).getY());
            }
        }

        final BlockPos base = new BlockPos(corner.getX(), lowest - OUTPOST_DEPTH - OUTPOST_Y, corner.getZ());

        if (base.getY() < 5 || !this.isUndisturbed(world, base))
        {
            return false;
        }

        final int middle = OUTPOST_Z / 2;

        for (int x = 0; x < OUTPOST_X; x++)
        {
            for (int y = 0; y < OUTPOST_Y; y++)
            {
                for (int z = 0; z < OUTPOST_Z; z++)
                {
                    IBlockState state = AIR;

                    if (y == 0)
                    {
                        state = FLOOR;
                    } else if (y == OUTPOST_Y - 1 || z == 0 || z == OUTPOST_Z - 1 || x == 0 || x == OUTPOST_X - 1)
                    {
                        // Some of the wall has given way
                        state = rand.nextInt(12) == 0 ? ROCK : WALL;
                    } else if (x % 4 == 0 && (z != middle || y > 2))
                    {
                        state = WALL;
                    }

                    this.set(world, base.add(x, y, z), state);
                }
            }
        }

        this.generateEntrance(world, base.add(1, 1, middle));

        // The machines are in the middle room, and the supplies in the last one
        this.set(world, base.add(6, 1, 1), GCBlocks.oxygenSealer.getDefaultState());
        this.set(world, base.add(5, 1, 1), Blocks.IRON_BARS.getDefaultState());
        this.set(world, base.add(7, 1, OUTPOST_Z - 2), Blocks.CRAFTING_TABLE.getDefaultState());
        this.set(world, base.add(6, OUTPOST_Y - 2, middle), GCBlocks.brightLamp.getDefaultState().withProperty(BlockBrightLamp.FACING, EnumFacing.UP));
        // The lamp needs something to hold on to
        this.set(world, base.add(6, OUTPOST_Y - 1, middle), WALL);
        this.set(world, base.add(9, 1, 1), FLOOR);
        this.set(world, base.add(9, 1, OUTPOST_Z - 2), FLOOR);
        this.setChest(world, rand, base.add(OUTPOST_X - 2, 1, middle), EnumFacing.WEST, LootHandlerGC.TABLE_MOON_OUTPOST);
        return true;
    }

    /**
     * @param bottom the lowest part of the ladder, with a wall to the west
     */
    private void generateEntrance(World world, BlockPos bottom)
    {
        final int radius = 4;
        final int surface = world.getHeight(bottom).getY();

        for (int x = -radius; x <= radius; x++)
        {
            for (int z = -radius; z <= radius; z++)
            {
                final int distanceSq = x * x + z * z;

                if (distanceSq <= radius * radius)
                {
                    final int floor = surface - (distanceSq <= 4 ? 2 : 1);
                    final BlockPos top = world.getHeight(bottom.add(x, 0, z));

                    for (int y = top.getY() - 1; y >= floor; y--)
                    {
                        this.set(world, new BlockPos(top.getX(), y, top.getZ()), AIR);
                    }

                    if (top.getY() >= floor)
                    {
                        this.set(world, new BlockPos(top.getX(), floor - 1, top.getZ()), TURF);
                    }
                }
            }
        }

        final IBlockState ladder = Blocks.LADDER.getDefaultState().withProperty(BlockLadder.FACING, EnumFacing.EAST);

        for (int y = bottom.getY(); y < surface - 2; y++)
        {
            final BlockPos pos = new BlockPos(bottom.getX(), y, bottom.getZ());
            this.set(world, pos.west(), WALL);
            this.set(world, pos, ladder);
        }
    }

    /**
     * @return whether the outpost fits here without cutting into caves or other
     *         structures
     */
    private boolean isUndisturbed(World world, BlockPos base)
    {
        int open = 0;

        for (BlockPos pos : BlockPos.getAllInBoxMutable(base, base.add(OUTPOST_X - 1, OUTPOST_Y - 1, OUTPOST_Z - 1)))
        {
            final IBlockState state = world.getBlockState(pos);

            if (state.getBlock() == Blocks.AIR)
            {
                open++;
            } else if (!this.isMoon(state))
            {
                return false;
            }
        }

        return open < OUTPOST_X * OUTPOST_Y * OUTPOST_Z / 5;
    }

    /**
     * @return whether there is only natural ground in this area, which is not
     *         steeper than allowed
     */
    private boolean isGround(World world, BlockPos corner, int sizeX, int sizeZ, int maxDifference)
    {
        int min = 255;
        int max = 0;

        for (int x = 0; x < sizeX; x++)
        {
            for (int z = 0; z < sizeZ; z++)
            {
                final BlockPos top = world.getHeight(corner.add(x, 0, z));

                if (!this.isMoon(world.getBlockState(top.down())))
                {
                    return false;
                }

                min = Math.min(min, top.getY());
                max = Math.max(max, top.getY());
            }
        }

        return min > 10 && max - min <= maxDifference;
    }

    private boolean isMoon(IBlockState state)
    {
        return state.getBlock() == GCBlocks.blockMoon && state.getValue(BlockBasicMoon.BASIC_TYPE_MOON) != BlockBasicMoon.EnumBlockBasicMoon.MOON_DUNGEON_BRICK;
    }

    /**
     * Makes the ground around this position level, with this position just above it
     */
    private void level(World world, BlockPos center, int radius)
    {
        for (int x = -radius; x <= radius; x++)
        {
            for (int z = -radius; z <= radius; z++)
            {
                final BlockPos pos = center.add(x, 0, z);
                final int top = world.getHeight(pos).getY();

                for (int y = top - 1; y >= center.getY(); y--)
                {
                    this.set(world, new BlockPos(pos.getX(), y, pos.getZ()), AIR);
                }

                for (int y = Math.min(top, center.getY() - 1); y < center.getY(); y++)
                {
                    this.set(world, new BlockPos(pos.getX(), y, pos.getZ()), TURF);
                }
            }
        }
    }

    private void setChest(World world, Random rand, BlockPos pos, EnumFacing facing, ResourceLocation lootTable)
    {
        this.set(world, pos, Blocks.CHEST.getDefaultState().withProperty(BlockChest.FACING, facing));
        final TileEntity chest = world.getTileEntity(pos);

        if (chest instanceof TileEntityChest)
        {
            ((TileEntityChest) chest).setLootTable(lootTable, rand.nextLong());
        }
    }

    private void set(World world, BlockPos pos, IBlockState state)
    {
        // 16: no observer updates, there are no observers during worldgen
        world.setBlockState(pos, state, 2 | 16);
    }
}
