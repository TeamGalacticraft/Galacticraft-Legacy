/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen.structure;

import java.util.Random;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockBasicMoon;
import micdoodle8.mods.galacticraft.core.entities.EntityFlag;
import micdoodle8.mods.galacticraft.core.entities.EntityLander;
import micdoodle8.mods.galacticraft.core.event.LootHandlerGC;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class MoonSurveyCamp extends MoonStructure
{

    private static final int PAD_X = 7;
    private static final int PAD_Z = 20;
    private static final int RIG_X = 20;
    private static final int RIG_Z = 8;
    private static final int RIG_HEIGHT = 11;
    private static final int SHAFT_DEPTH = 18;
    private static final double CAVE_RADIUS = 6.6D;
    private static final double CAVE_HEIGHT = 5.5D;

    private static final IBlockState WHITE = concrete(EnumDyeColor.WHITE);
    private static final IBlockState GRAY = concrete(EnumDyeColor.GRAY);
    private static final IBlockState YELLOW = concrete(EnumDyeColor.YELLOW);
    private static final IBlockState BLACK = concrete(EnumDyeColor.BLACK);

    public MoonSurveyCamp(World world, Random rand, BlockPos corner)
    {
        super(world, rand, corner, 8);
    }

    @Override
    protected boolean canBuild(int ground)
    {
        final int bottom = ground - SHAFT_DEPTH;
        return this.isUndisturbed(0, bottom - 1, 0, SIZE - 1, bottom + 5, SIZE - 1) && this.isUndisturbed(RIG_X - 2, bottom, RIG_Z - 2, RIG_X + 2, ground - 3, RIG_Z + 2);
    }

    @Override
    protected void build(int ground)
    {
        this.levelGround(13, 13, 13, 18, ground);
        this.placePaths(ground);
        this.placeLandingPad(ground);
        this.placeDrillRig(ground);
        this.placeShaft(ground);
        this.placeHabitat(ground);
        this.placeBuggyParkingSpace(ground);
        this.placeSolarPanelOnGround(3, ground, 10);
        this.placeSolarPanelOnGround(3, ground, 13);
        this.placeInstruments(ground);
    }

    private void placePaths(int ground)
    {
        for (int i = 0; i <= 14; i++)
        {
            this.placePath(PAD_X + i, ground, 14 + this.rand.nextInt(2));
            this.placePath(7 + this.rand.nextInt(2), ground, 6 + i);
            this.placePath(RIG_X - this.rand.nextInt(2), ground, RIG_Z + i / 2);
        }
    }

    private void placePath(int x, int ground, int z)
    {
        this.place(x, ground - 1, z, DIRT);
    }

    private void placeLandingPad(int ground)
    {
        for (int dx = -4; dx <= 4; dx++)
        {
            for (int dz = -4; dz <= 4; dz++)
            {
                final double distance = getDistance(dx, dz);

                if (distance <= 4.5D)
                {
                    final boolean marking = dx == 0 || dz == 0;
                    this.place(PAD_X + dx, ground - 1, PAD_Z + dz, distance > 3.5D ? YELLOW : marking ? WHITE : GRAY);
                }
            }
        }

        this.placeMachine(PAD_X + 5, ground, PAD_Z, GCBlocks.fuelLoader.getDefaultState(), EnumFacing.WEST);

        for (int dx = -4; dx <= 4; dx += 8)
        {
            this.place(PAD_X + dx, ground, PAD_Z - 4, BLACK);
            this.placeTorch(PAD_X + dx, ground + 1, PAD_Z - 4, EnumFacing.UP);
        }

        final BlockPos pos = this.getPos(PAD_X, ground, PAD_Z);
        final EntityLander lander = new EntityLander(this.getWorld());
        lander.setSizeInventory(3);
        lander.setPosition(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        // Otherwise it would start its landing
        lander.onGround = true;
        this.getWorld().spawnEntity(lander);

        final BlockPos flagPos = this.getPos(14, ground, 22);
        final EntityFlag flag = new EntityFlag(this.getWorld(), flagPos.getX() + 0.5D, flagPos.getY(), flagPos.getZ() + 0.5D, this.rand.nextInt(360));
        flag.setType(0);
        this.getWorld().spawnEntity(flag);
    }

    private void placeDrillRig(int ground)
    {
        this.fill(RIG_X - 3, ground - 1, RIG_Z - 3, RIG_X + 3, ground - 1, RIG_Z + 3, PLATE);

        for (int y = 0; y < RIG_HEIGHT; y++)
        {
            final int offset = y < 4 ? 3 : y < 8 ? 2 : 1;
            final boolean platform = y == 3 || y == 7;

            for (int dx = -offset; dx <= offset; dx++)
            {
                for (int dz = -offset; dz <= offset; dz++)
                {
                    final boolean edgeX = Math.abs(dx) == offset;
                    final boolean edgeZ = Math.abs(dz) == offset;

                    if (edgeX && edgeZ)
                    {
                        this.place(RIG_X + dx, ground + y, RIG_Z + dz, YELLOW);
                    } else if (platform && (edgeX || edgeZ))
                    {
                        this.place(RIG_X + dx, ground + y, RIG_Z + dz, GRATING);
                    }
                }
            }
        }

        this.fill(RIG_X - 1, ground + RIG_HEIGHT, RIG_Z - 1, RIG_X + 1, ground + RIG_HEIGHT, RIG_Z + 1, PANEL);
        this.fill(RIG_X, ground + 4, RIG_Z, RIG_X, ground + RIG_HEIGHT - 1, RIG_Z, BARS);
        this.placeCoal(ground + 3);
        this.placeArcLamp(RIG_X + 1, ground + RIG_HEIGHT - 1, RIG_Z, EnumFacing.UP);
        this.placeMachine(RIG_X + 2, ground, RIG_Z - 2, GCBlocks.machineBase.getDefaultState(), EnumFacing.SOUTH);
        this.placeMachine(RIG_X + 2, ground, RIG_Z + 1, GCBlocks.oxygenCollector.getDefaultState(), EnumFacing.EAST);
        this.placeChest(RIG_X - 2, ground, RIG_Z - 2, EnumFacing.SOUTH, LootHandlerGC.TABLE_MOON_SUPPLIES);
    }

    private void placeCoal(int centerY)
    {
        for (int dx = -1; dx <= 1; dx++)
        {
            for (int dy = -1; dy <= 1; dy++)
            {
                for (int dz = -1; dz <= 1; dz++)
                {
                    final int distance = Math.abs(dx) + Math.abs(dy) + Math.abs(dz);

                    if (distance < 2 || distance == 2 && this.rand.nextInt(3) == 0)
                    {
                        this.place(RIG_X + dx, centerY + dy, RIG_Z + dz, Blocks.COAL_BLOCK.getDefaultState());
                    }
                }
            }
        }
    }

    private void placeShaft(int ground)
    {
        final int bottom = ground - SHAFT_DEPTH;
        this.placeCave(bottom);
        this.placeMinerTunnel(15, bottom, RIG_Z, EnumFacing.WEST, 15);
        this.placeMinerTunnel(RIG_X, bottom, 13, EnumFacing.SOUTH, 14);
        this.placeMinerTunnel(5, bottom, 9, EnumFacing.SOUTH, 14);
        this.placeChest(5, bottom, 22, EnumFacing.NORTH, LootHandlerGC.TABLE_MOON_SUPPLIES);
        this.fill(RIG_X - 2, bottom + 6, RIG_Z - 2, RIG_X + 2, ground - 2, RIG_Z + 2, PANEL);
        this.fill(RIG_X, bottom, RIG_Z - 2, RIG_X, bottom + 5, RIG_Z - 2, PANEL);
        this.fill(RIG_X - 1, bottom, RIG_Z - 1, RIG_X + 1, ground - 1, RIG_Z + 1, AIR);
        this.placeLadder(RIG_X, bottom, ground - 1, RIG_Z - 1, EnumFacing.SOUTH);
        this.placeTorch(RIG_X - 1, ground - 4, RIG_Z, EnumFacing.EAST);
        this.placeTorch(RIG_X + 1, ground - 4, RIG_Z, EnumFacing.WEST);
        this.placeChest(RIG_X + 2, bottom, RIG_Z + 1, EnumFacing.WEST, LootHandlerGC.TABLE_MOON_BASE);
        this.placeMachine(17, bottom, 5, GCBlocks.machineTiered.getDefaultState(), EnumFacing.SOUTH);
        this.fill(18, bottom, 4, 18, bottom + 1, 4, GCBlocks.fluidTank.getDefaultState());
        this.placeTorch(16, bottom, 5, EnumFacing.UP);
        this.placeTorch(24, bottom, 5, EnumFacing.UP);
        this.placeTorch(24, bottom, 11, EnumFacing.UP);
        this.placeTorch(RIG_X - 2, bottom, RIG_Z + 1, EnumFacing.UP);
    }

    private void placeCave(int bottom)
    {
        for (int dx = -7; dx <= 7; dx++)
        {
            for (int dz = -7; dz <= 7; dz++)
            {
                final double horizontal = getDistance(dx, dz) / CAVE_RADIUS;

                if (horizontal <= 1)
                {
                    this.place(RIG_X + dx, bottom - 1, RIG_Z + dz, ROCK);
                }

                for (int dy = 0; dy <= 6; dy++)
                {
                    final double distance = getDistance(horizontal, dy / CAVE_HEIGHT);

                    if (distance <= 1)
                    {
                        this.place(RIG_X + dx, bottom + dy, RIG_Z + dz, AIR);
                    } else if (distance <= 1.17D && this.rand.nextInt(4) == 0)
                    {
                        this.place(RIG_X + dx, bottom + dy, RIG_Z + dz, this.getOre());
                    }
                }
            }
        }
    }

    /** Has the shape of the tunnels which an Astro Miner digs */
    private void placeMinerTunnel(int startX, int floor, int startZ, EnumFacing direction, int length)
    {
        final boolean alongX = direction.getAxis() == EnumFacing.Axis.X;

        for (int i = 0; i <= length; i++)
        {
            final int x = startX + direction.getXOffset() * i;
            final int z = startZ + direction.getZOffset() * i;

            for (int side = -2; side <= 1; side++)
            {
                for (int dy = 0; dy <= 3; dy++)
                {
                    final boolean corner = (side == -2 || side == 1) && (dy == 0 || dy == 3);

                    if (!corner && i < length)
                    {
                        this.place(alongX ? x : x + side, floor + dy, alongX ? z + side : z, AIR);
                    } else if (!corner && this.rand.nextInt(2) == 0)
                    {
                        this.place(alongX ? x : x + side, floor + dy, alongX ? z + side : z, this.getOre());
                    }
                }
            }

            if (i % 5 == 4 && i < length)
            {
                this.place(alongX ? x : x - 3, floor + 2, alongX ? z - 3 : z, ROCK);
                this.placeTorch(alongX ? x : x - 2, floor + 2, alongX ? z - 2 : z, alongX ? EnumFacing.SOUTH : EnumFacing.EAST);
            }
        }
    }

    private IBlockState getOre()
    {
        final BlockBasicMoon.EnumBlockBasicMoon[] ores =
            {BlockBasicMoon.EnumBlockBasicMoon.ORE_COPPER_MOON, BlockBasicMoon.EnumBlockBasicMoon.ORE_TIN_MOON, BlockBasicMoon.EnumBlockBasicMoon.ORE_CHEESE_MOON};
        return moonOre(ores[this.rand.nextInt(ores.length)]);
    }

    private void placeHabitat(int ground)
    {
        for (int x = 3; x <= 11; x++)
        {
            for (int dz = -3; dz <= 3; dz++)
            {
                this.place(x, ground - 1, 4 + dz, PLATE);

                for (int y = 0; y <= 3; y++)
                {
                    final double distance = getDistance(dz, y);

                    if (distance > 3.7D)
                    {
                        continue;
                    }

                    final boolean end = x == 3 || x == 11;
                    final boolean shell = distance > 2.7D;
                    this.place(x, ground + y, 4 + dz, shell ? x % 4 == 3 ? YELLOW : WHITE : end ? PANEL : AIR);
                }
            }
        }

        this.fill(11, ground, 4, 11, ground + 1, 4, AIR);
        this.fill(3, ground + 1, 4, 3, ground + 1, 4, GLASS);
        this.place(7, ground, 7, AIR);
        this.fill(7, ground, 6, 7, ground + 1, 7, AIR);
        this.placeChest(4, ground, 4, EnumFacing.EAST, LootHandlerGC.TABLE_MOON_SUPPLIES);
        this.placeBed(5, ground, 2, EnumFacing.WEST, EnumDyeColor.ORANGE);
        this.placeBed(5, ground, 6, EnumFacing.WEST, EnumDyeColor.ORANGE);
        this.fill(5, ground, 4, 9, ground, 4, carpet(EnumDyeColor.GRAY));
        this.place(8, ground, 2, Blocks.CRAFTING_TABLE.getDefaultState());
        this.placeFurnace(7, ground, 2, EnumFacing.SOUTH);
        this.fill(9, ground, 2, 10, ground, 2, TABLE);
        this.placeDeadPlant(10, ground + 1, 2);
        this.placeSeat(9, ground, 3, EnumFacing.NORTH);
        this.fill(9, ground, 6, 10, ground, 6, Blocks.BOOKSHELF.getDefaultState());
        this.placeTorch(4, ground + 2, 4, EnumFacing.EAST);
    }

    private void placeBuggyParkingSpace(int ground)
    {
        this.fill(18, ground - 1, 19, 22, ground - 1, 22, DIRT);
        this.placeBuggy(20, ground, 20, EnumFacing.EAST);
        this.placeChest(17, ground, 22, EnumFacing.WEST, LootHandlerGC.TABLE_MOON_SUPPLIES);
        this.fill(17, ground, 23, 18, ground, 23, PLATE);
        this.place(17, ground + 1, 23, PANEL);
    }

    private void placeInstruments(int ground)
    {
        this.place(14, ground, 18, WHITE);
        this.place(14, ground + 1, 18, Blocks.DAYLIGHT_DETECTOR.getDefaultState());
        this.fill(25, ground, 15, 25, ground + 2, 15, BARS);
    }
}
