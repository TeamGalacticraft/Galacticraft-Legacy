/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen.structure;

import java.util.Random;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachine;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachine2;
import micdoodle8.mods.galacticraft.core.event.LootHandlerGC;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class MoonBase extends MoonStructure
{

    private static final int CENTER = 13;
    private static final int DOME_RADIUS = 6;
    private static final int LAB_DEPTH = 8;

    private static final IBlockState OXYGEN_STORAGE = GCBlocks.machineBase2.getDefaultState().withProperty(BlockMachine2.TYPE, BlockMachine2.EnumMachineExtendedType.OXYGEN_STORAGE);
    private static final IBlockState CIRCUIT_FABRICATOR = GCBlocks.machineBase2.getDefaultState().withProperty(BlockMachine2.TYPE, BlockMachine2.EnumMachineExtendedType.CIRCUIT_FABRICATOR);
    private static final IBlockState WHITE = concrete(EnumDyeColor.WHITE);
    private static final IBlockState ORANGE = concrete(EnumDyeColor.ORANGE);
    private static final IBlockState GRAY = concrete(EnumDyeColor.GRAY);

    public MoonBase(World world, Random rand, BlockPos corner)
    {
        super(world, rand, corner, 9);
    }

    @Override
    protected boolean canBuild(int ground)
    {
        return this.isUndisturbed(8, ground - LAB_DEPTH - 1, 8, 18, ground - 3, 18);
    }

    @Override
    protected void build(int ground)
    {
        this.levelGround(CENTER, CENTER, 13, 18, ground);
        this.placeDome(ground);
        this.placeQuarters(ground);
        this.placeGreenhouse(ground);
        this.placeWorkshop(ground);
        this.placeAirLock(ground);
        this.placeLab(ground);
        this.placeAntenna(ground);

        for (int z = 21; z <= 25; z += 4)
        {
            this.placeSolarPanelOnGround(3, ground, z);
            this.placeSolarPanelOnGround(7, ground, z);
            this.placeSolarPanelOnGround(23, ground, z);
        }
    }

    private void placeDome(int ground)
    {
        for (int dx = -DOME_RADIUS; dx <= DOME_RADIUS; dx++)
        {
            for (int dz = -DOME_RADIUS; dz <= DOME_RADIUS; dz++)
            {
                final double flat = getDistance(dx, dz);

                if (flat <= DOME_RADIUS + 0.4D)
                {
                    this.place(CENTER + dx, ground - 1, CENTER + dz, flat > 3 && flat < 4.3D ? GRAY : PLATE);
                }

                for (int y = 0; y <= DOME_RADIUS; y++)
                {
                    final double distance = getDistance(flat, y);

                    if (distance <= DOME_RADIUS - 0.6D)
                    {
                        this.place(CENTER + dx, ground + y, CENTER + dz, AIR);
                    } else if (distance <= DOME_RADIUS + 0.4D)
                    {
                        this.place(CENTER + dx, ground + y, CENTER + dz, this.getDomeBlock(dx, y, dz));
                    }
                }
            }
        }

        this.placeMachine(CENTER - 4, ground, CENTER + 3, OXYGEN_STORAGE, EnumFacing.EAST);
        this.placeMachine(CENTER - 3, ground, CENTER + 4, GCBlocks.oxygenDistributor.getDefaultState(), EnumFacing.NORTH);
        this.placeMachine(CENTER + 4, ground, CENTER + 3, GCBlocks.machineTiered.getDefaultState(), EnumFacing.WEST);
        this.placeMachine(CENTER + 3, ground, CENTER + 4, GCBlocks.machineTiered.getDefaultState(), EnumFacing.NORTH);
    }

    private IBlockState getDomeBlock(int dx, int y, int dz)
    {
        if (y < 2)
        {
            return WHITE;
        }

        if (dx == 0 || dz == 0 || y == 2 || y == DOME_RADIUS)
        {
            return PANEL;
        }

        final boolean breach = dx > 1 && dz < -1;
        return this.rand.nextInt(breach ? 2 : 14) == 0 ? AIR : GLASS;
    }

    private void placeQuarters(int ground)
    {
        this.placeModule(0, 9, 6, 17, ground, 4, WHITE, ORANGE);
        this.fill(2, ground + 5, 11, 4, ground + 5, 11, Blocks.IRON_TRAPDOOR.getDefaultState());
        this.fill(3, ground + 5, 15, 3, ground + 7, 15, BARS);
        this.fill(0, ground + 1, 11, 0, ground + 2, 12, GLASS);
        this.fill(0, ground + 1, 14, 0, ground + 2, 15, GLASS);
        this.placeDoorway(6, 7, CENTER, CENTER, ground);

        this.placeBed(1, ground, 11, EnumFacing.NORTH, EnumDyeColor.LIGHT_BLUE);
        this.placeBed(5, ground, 11, EnumFacing.NORTH, EnumDyeColor.LIGHT_BLUE);
        this.place(2, ground, 10, TABLE);
        this.placeDeadPlant(2, ground + 1, 10);
        this.placeChest(3, ground, 10, EnumFacing.SOUTH, LootHandlerGC.TABLE_MOON_SUPPLIES);
        this.place(4, ground, 10, PANEL);
        this.placeTorch(4, ground + 1, 10, EnumFacing.UP);
        this.fill(2, ground, 12, 4, ground, 14, carpet(EnumDyeColor.CYAN));
        this.fill(1, ground, 16, 1, ground + 2, 16, Blocks.BOOKSHELF.getDefaultState());
        this.place(2, ground, 16, Blocks.CRAFTING_TABLE.getDefaultState());
        this.placeFurnace(3, ground, 16, EnumFacing.NORTH);
        this.fill(4, ground, 16, 5, ground, 16, TABLE);
        this.placeDeadPlant(5, ground + 1, 16);
        this.placeSeat(4, ground, 15, EnumFacing.SOUTH);
        this.placeTorch(3, ground + 2, 16, EnumFacing.NORTH);
    }

    private void placeGreenhouse(int ground)
    {
        this.placeModule(20, 8, 27, 18, ground, 4, GLASS, GLASS);
        this.fill(21, ground + 4, 9, 26, ground + 4, 17, AIR);

        for (int z = 9; z <= 17; z++)
        {
            final IBlockState roof = z % 4 == 1 ? PANEL : GLASS;
            this.place(21, ground + 4, z, roof);
            this.place(26, ground + 4, z, roof);
            this.fill(22, ground + 5, z, 25, ground + 5, z, roof);
            this.fill(20, ground + 1, z, 20, ground + 2, z, z % 4 == 1 ? PANEL : GLASS);
            this.fill(27, ground + 1, z, 27, ground + 3, z, roof);
        }

        for (int z = 9; z <= 17; z += 8)
        {
            this.fill(22, ground + 4, z, 25, ground + 4, z, GLASS);
        }
        this.placeDoorway(19, 20, CENTER, CENTER, ground);

        for (int x = 21; x <= 25; x += 4)
        {
            this.fill(x, ground, 9, x + 1, ground, 17, x == 21 ? AIR : Blocks.DIRT.getDefaultState());
        }

        for (int z = 9; z <= 17; z++)
        {
            if (Math.abs(z - CENTER) > 1)
            {
                this.place(22, ground, z, Blocks.DIRT.getDefaultState());
                this.placePlant(22, ground + 1, z);
            }

            this.placePlant(25, ground + 1, z);
            this.placePlant(26, ground + 1, z);
        }

        this.place(24, ground - 1, 11, LIGHT);
        this.place(24, ground - 1, 15, LIGHT);
    }

    private void placePlant(int x, int y, int z)
    {
        if (this.rand.nextInt(3) == 0)
        {
            this.place(x, y, z, Blocks.DEADBUSH.getDefaultState());
        }
    }

    private void placeWorkshop(int ground)
    {
        this.placeModule(9, 0, 17, 6, ground, 4, WHITE, ORANGE);
        this.fill(11, ground + 5, 2, 11, ground + 6, 4, PANEL);
        this.fill(15, ground + 5, 2, 15, ground + 5, 4, Blocks.IRON_TRAPDOOR.getDefaultState());
        this.fill(12, ground + 1, 0, 14, ground + 2, 0, GLASS);
        this.placeDoorway(CENTER, CENTER, 6, 7, ground);
        this.placeMachine(10, ground, 2, GCBlocks.oxygenSealer.getDefaultState(), EnumFacing.EAST);
        this.placeMachine(10, ground, 4, GCBlocks.oxygenCompressor.getDefaultState(), EnumFacing.EAST);
        this.place(10, ground, 3, GCBlocks.fluidTank.getDefaultState());
        this.place(10, ground + 1, 3, GCBlocks.fluidTank.getDefaultState());
        this.placeMachine(12, ground, 1, GCBlocks.machineBase.getDefaultState(), EnumFacing.SOUTH);
        this.placeMachine(13, ground, 1, GCBlocks.machineBase.getDefaultState().withProperty(BlockMachine.TYPE, BlockMachine.EnumMachineType.COMPRESSOR), EnumFacing.SOUTH);
        this.placeMachine(14, ground, 1, GCBlocks.machineBase2.getDefaultState(), EnumFacing.SOUTH);
        this.placeChest(16, ground, 3, EnumFacing.WEST, LootHandlerGC.TABLE_MOON_SUPPLIES);
        this.fill(16, ground, 1, 16, ground + 1, 1, GCBlocks.fluidTank.getDefaultState());
        this.place(16, ground, 5, Blocks.CRAFTING_TABLE.getDefaultState());
        this.placeArcLamp(CENTER, ground + 3, 3, EnumFacing.UP);
    }

    private void placeAirLock(int ground)
    {
        this.placeModule(11, 19, 15, 24, ground, 3, WHITE, ORANGE);
        this.placeDoorway(CENTER, CENTER, 19, 19, ground);
        this.placeDoorway(CENTER, CENTER, 24, 24, ground);
        this.fill(12, ground - 1, 25, 14, ground - 1, 26, GRATING);
        this.placeTorch(12, ground + 1, 22, EnumFacing.EAST);
        this.placeTorch(14, ground + 1, 22, EnumFacing.WEST);
    }

    private void placeDoorway(int minX, int maxX, int minZ, int maxZ, int ground)
    {
        this.fill(minX, ground - 1, minZ, maxX, ground - 1, maxZ, PLATE);
        this.fill(minX, ground, minZ, maxX, ground + 1, maxZ, AIR);
    }

    private void placeLab(int ground)
    {
        final int floor = ground - LAB_DEPTH - 1;
        this.placeRoom(8, floor, 8, 18, ground - 4, 18, GRAY, PANEL);
        this.fill(CENTER, floor + 1, 9, CENTER, ground - 4, 9, PANEL);
        this.fill(CENTER, ground - 3, 9, CENTER, ground - 2, 9, ROCK);
        this.fill(CENTER - 1, ground - 3, 10, CENTER - 1, ground - 2, 10, PANEL);
        this.fill(CENTER + 1, ground - 3, 10, CENTER + 1, ground - 2, 10, PANEL);
        this.placeLadder(CENTER, floor + 1, ground - 1, 10, EnumFacing.SOUTH);

        for (int x = 10; x <= 16; x += 6)
        {
            this.place(x, floor + 1, 14, PLATE);
            this.fill(x, floor + 2, 14, x, floor + 3, 14, GLASS);
            this.place(x, floor + 1, 11, PLATE);
            this.fill(x, floor + 2, 11, x, floor + 3, 11, GLASS);
        }

        this.place(10, floor + 1, 14, LIGHT);
        this.fill(12, floor + 1, 14, 14, floor + 1, 14, WHITE);
        this.placeMachine(CENTER, floor + 1, 14, CIRCUIT_FABRICATOR, EnumFacing.SOUTH);
        this.placeDeadPlant(12, floor + 2, 14);
        this.placeSeat(CENTER, floor + 1, 15, EnumFacing.NORTH);
        this.fill(9, floor + 1, 16, 9, floor + 3, 17, Blocks.BOOKSHELF.getDefaultState());
        this.fill(17, floor + 1, 17, 17, floor + 2, 17, GCBlocks.fluidTank.getDefaultState());
        this.placeChest(11, floor + 1, 17, EnumFacing.NORTH, LootHandlerGC.TABLE_MOON_BASE);
        this.placeChest(15, floor + 1, 17, EnumFacing.NORTH, LootHandlerGC.TABLE_MOON_BASE);
        this.placeTorch(9, floor + 2, 13, EnumFacing.EAST);
        this.placeTorch(17, floor + 2, 13, EnumFacing.WEST);
    }

    private void placeAntenna(int ground)
    {
        final int top = ground + DOME_RADIUS + 1;
        this.fill(CENTER, top, CENTER, CENTER, top + 4, CENTER, BARS);
        this.place(CENTER, top + 5, CENTER, concrete(EnumDyeColor.RED));
    }
}
