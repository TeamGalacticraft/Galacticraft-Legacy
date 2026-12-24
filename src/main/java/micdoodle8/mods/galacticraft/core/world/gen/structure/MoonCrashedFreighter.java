/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen.structure;

import java.util.Random;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.event.LootHandlerGC;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFallenMeteor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class MoonCrashedFreighter extends MoonStructure
{

    private static final double OUTER_RADIUS = 4.4D;
    private static final double INNER_RADIUS = 3.5D;
    private static final int TAIL_START = 3;
    private static final int TAIL_END = 11;
    private static final int NOSE_START = 15;
    private static final int NOSE_END = 23;
    private static final int TAIL_Z = 12;
    private static final int NOSE_Z = 15;

    private static final IBlockState WHITE = concrete(EnumDyeColor.WHITE);
    private static final IBlockState ORANGE = concrete(EnumDyeColor.ORANGE);
    private static final IBlockState BLACK = concrete(EnumDyeColor.BLACK);

    public MoonCrashedFreighter(World world, Random rand, BlockPos corner)
    {
        super(world, rand, corner, 7);
    }

    @Override
    protected void build(int ground)
    {
        this.levelGround(13, 13, 11, 18, ground);
        this.digTrench(ground);

        final int tailY = ground + 2;
        final int noseY = ground + 1;
        this.placeHull(TAIL_START, TAIL_END, tailY, TAIL_Z, TAIL_END);
        this.placeHull(NOSE_START, NOSE_END, noseY, NOSE_Z, NOSE_START);
        this.placeEngine(tailY);
        this.placeFins(tailY);
        this.placeCockpit(noseY);
        this.placeCargo(tailY);
        this.placeCabin(noseY);
        this.scatterDebris();
    }

    private void digTrench(int ground)
    {
        for (int x = 0; x < SIZE; x++)
        {
            final double center = TAIL_Z + (NOSE_Z - TAIL_Z) * x / (double) SIZE;
            final double depth = 1.5D + x * 0.09D;

            for (int z = 0; z < SIZE; z++)
            {
                final double distance = Math.abs(z - center);

                if (distance < 6)
                {
                    final int level = (int) Math.round(ground - depth * (1 - distance * distance / 36));
                    this.setGround(x, z, Math.min(this.getGround(x, z), level), this.rand.nextInt(9) == 0 ? Blocks.OBSIDIAN.getDefaultState() : DIRT);
                } else if (distance < 8)
                {
                    this.setGround(x, z, Math.max(this.getGround(x, z), ground) + this.rand.nextInt(2), DIRT);
                }
            }
        }
    }

    private void placeHull(int minX, int maxX, int centerY, int centerZ, int brokenEnd)
    {
        for (int x = minX; x <= maxX; x++)
        {
            final double damage = 0.75D - Math.abs(x - brokenEnd) * 0.27D;

            for (int dy = -4; dy <= 4; dy++)
            {
                for (int dz = -4; dz <= 4; dz++)
                {
                    final double distance = getDistance(dy, dz);

                    if (distance > OUTER_RADIUS)
                    {
                        continue;
                    }

                    if (distance <= INNER_RADIUS)
                    {
                        this.place(x, centerY + dy, centerZ + dz, dy <= -3 ? ROCK : dy == -2 ? PLATE : AIR);
                    } else if (dy <= -2 || this.rand.nextDouble() > damage)
                    {
                        this.place(x, centerY + dy, centerZ + dz, this.getHullBlock(x, dy, dz));
                    } else
                    {
                        this.place(x, centerY + dy, centerZ + dz, AIR);
                    }
                }
            }
        }
    }

    private IBlockState getHullBlock(int x, int dy, int dz)
    {
        if (Math.abs(dz) == 4 && dy == 0 && x % 3 == 1)
        {
            return GLASS;
        }

        if (x == 5 || x == 21)
        {
            return ORANGE;
        }

        return dy == 4 || dy == -4 ? PANEL : WHITE;
    }

    private void placeEngine(int centerY)
    {
        for (int dy = -4; dy <= 4; dy++)
        {
            for (int dz = -4; dz <= 4; dz++)
            {
                final double distance = getDistance(dy, dz);

                if (distance <= OUTER_RADIUS)
                {
                    this.place(TAIL_START, centerY + dy, TAIL_Z + dz, PANEL);
                }

                if (distance <= 3.2D && distance > 1.5D)
                {
                    this.fill(1, centerY + dy, TAIL_Z + dz, 2, centerY + dy, TAIL_Z + dz, BLACK);
                } else if (distance <= 1.5D)
                {
                    this.fill(1, centerY + dy, TAIL_Z + dz, 1, centerY + dy, TAIL_Z + dz, AIR);
                    this.place(2, centerY + dy, TAIL_Z + dz, Blocks.MAGMA.getDefaultState());
                }
            }
        }
    }

    private void placeFins(int centerY)
    {
        for (int i = 0; i < 3; i++)
        {
            this.fill(TAIL_START - 1, centerY + 5 + i, TAIL_Z, TAIL_START + 3 - i, centerY + 5 + i, TAIL_Z, ORANGE);
            this.fill(TAIL_START - 1, centerY, TAIL_Z - 5 - i, TAIL_START + 3 - i, centerY, TAIL_Z - 5 - i, ORANGE);
        }

        this.fill(TAIL_START, centerY, TAIL_Z + 5, TAIL_START + 2, centerY, TAIL_Z + 5, ORANGE);
    }

    private void placeCockpit(int centerY)
    {
        final double[] radii = {3.7D, 3.0D, 1.8D};

        for (int i = 0; i < radii.length; i++)
        {
            for (int dy = -4; dy <= 4; dy++)
            {
                for (int dz = -4; dz <= 4; dz++)
                {
                    final double distance = getDistance(dy, dz);

                    if (distance <= radii[i])
                    {
                        final boolean inside = i < 2 && distance <= radii[i] - 1.1D;
                        this.place(NOSE_END + 1 + i, centerY + dy, NOSE_Z + dz, inside ? dy <= -2 ? PLATE : AIR : dy > 0 && dy < 3 ? GLASS : BLACK);
                    }
                }
            }
        }
    }

    private void placeCargo(int centerY)
    {
        final int floor = centerY - 1;
        this.fill(TAIL_START + 1, floor, TAIL_Z - 2, TAIL_START + 1, floor + 1, TAIL_Z - 1, PANEL);
        this.fill(TAIL_START + 1, floor, TAIL_Z + 1, TAIL_START + 2, floor, TAIL_Z + 2, PANEL);
        this.place(TAIL_START + 1, floor + 1, TAIL_Z + 2, PLATE);
        this.place(8, floor, TAIL_Z + 2, GCBlocks.fluidTank.getDefaultState());
        this.placeMachine(9, floor, TAIL_Z + 2, GCBlocks.cargoLoader.getDefaultState(), EnumFacing.NORTH);
        this.placeChest(TAIL_START + 1, floor, TAIL_Z, EnumFacing.EAST, LootHandlerGC.TABLE_MOON_CRASHED_FREIGHTER);
        this.placeChest(7, floor, TAIL_Z - 3, EnumFacing.SOUTH, LootHandlerGC.TABLE_MOON_SUPPLIES);
        this.place(6, centerY + 3, TAIL_Z, LIGHT);
    }

    private void placeCabin(int centerY)
    {
        final int floor = centerY - 1;
        this.placeSeat(22, floor, NOSE_Z - 1, EnumFacing.EAST);
        this.placeSeat(22, floor, NOSE_Z + 1, EnumFacing.EAST);
        this.fill(24, floor, NOSE_Z - 1, 24, floor, NOSE_Z + 1, BLACK);
        this.placeChest(20, floor, NOSE_Z + 3, EnumFacing.NORTH, LootHandlerGC.TABLE_MOON_SUPPLIES);
        this.placeArcLamp(20, centerY + 3, NOSE_Z, EnumFacing.UP);
    }

    private void scatterDebris()
    {
        final IBlockState[] debris = {WHITE, PANEL, GRATING, BARS, ORANGE, PLATE};

        for (int i = 0; i < 34; i++)
        {
            final int x = this.rand.nextInt(SIZE);
            final int z = this.rand.nextInt(SIZE);

            if (Math.abs(z - 13) > 6 || x > TAIL_END && x < NOSE_START)
            {
                this.place(x, this.getGround(x, z), z, debris[this.rand.nextInt(debris.length)]);
            }
        }

        this.placeMeteor(10, 22);
        this.placeMeteor(18, 5);
    }

    private void placeMeteor(int x, int z)
    {
        final int y = this.getGround(x, z);
        this.place(x, y, z, GCBlocks.fallenMeteor.getDefaultState());
        final TileEntity meteor = this.getWorld().getTileEntity(this.getPos(x, y, z));

        if (meteor instanceof TileEntityFallenMeteor)
        {
            ((TileEntityFallenMeteor) meteor).setHeatLevel(0);
        }
    }
}
