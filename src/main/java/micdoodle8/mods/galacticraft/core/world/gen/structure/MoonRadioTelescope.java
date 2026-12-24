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
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class MoonRadioTelescope extends MoonStructure
{

    private static final int CENTER_X = 14;
    private static final int CENTER_Z = 14;
    private static final int DISH_RADIUS = 11;
    private static final int DISH_DEPTH = 7;
    private static final int RECEIVER_HEIGHT = 6;
    private static final int TOWER_HEIGHT = 10;

    private static final IBlockState WHITE = concrete(EnumDyeColor.WHITE);
    private static final IBlockState SILVER = concrete(EnumDyeColor.SILVER);
    private static final IBlockState RED = concrete(EnumDyeColor.RED);
    private static final IBlockState GRAY = concrete(EnumDyeColor.GRAY);

    public MoonRadioTelescope(World world, Random rand, BlockPos corner)
    {
        super(world, rand, corner, 10);
    }

    @Override
    protected void build(int ground)
    {
        this.levelGround(CENTER_X, CENTER_Z, 13, 19, ground);
        this.placeDish(ground);
        this.placeTower(1, 14, ground);
        this.placeTower(24, 5, ground);
        this.placeTower(24, 23, ground);
        this.placeReceiver(ground);
        this.placeBridge(ground);
        this.placeControlRoom(ground);
    }

    private void placeDish(int ground)
    {
        final double damageX = CENTER_X + 5;
        final double damageZ = CENTER_Z + 3;

        for (int x = 0; x < SIZE; x++)
        {
            for (int z = 0; z < SIZE; z++)
            {
                final int dx = x - CENTER_X;
                final int dz = z - CENTER_Z;
                final double distance = getDistance(dx, dz);

                if (distance <= DISH_RADIUS)
                {
                    final int surface = ground - (int) Math.round(DISH_DEPTH * (1 - distance * distance / (DISH_RADIUS * DISH_RADIUS)));
                    final boolean broken = getDistance(x - damageX, z - damageZ) < 2.2D || this.rand.nextInt(45) == 0;
                    this.setGround(x, z, broken ? surface - 1 : surface, broken ? DIRT : this.getDishBlock(dx, dz, distance));
                } else if (distance <= DISH_RADIUS + 1.2D)
                {
                    this.setGround(x, z, ground + 1, PANEL);
                }
            }
        }
    }

    private IBlockState getDishBlock(int dx, int dz, double distance)
    {
        final boolean rib = dx == 0 || dz == 0 || Math.abs(dx) == Math.abs(dz);
        final boolean ring = Math.abs(distance - 4) < 0.5D || Math.abs(distance - 8) < 0.5D;
        return rib || ring ? SILVER : WHITE;
    }

    private void placeTower(int x, int z, int ground)
    {
        for (int y = ground - 1; y < ground + TOWER_HEIGHT; y++)
        {
            final IBlockState leg = (y - ground) / 3 % 2 == 0 ? RED : WHITE;
            this.place(x, y, z, leg);
            this.place(x + 1, y, z, BARS);
            this.place(x, y, z + 1, BARS);
        }

        this.fill(x, ground + TOWER_HEIGHT, z, x + 1, ground + TOWER_HEIGHT, z + 1, PANEL);
        this.placeTorch(x, ground + TOWER_HEIGHT + 1, z, EnumFacing.UP);
        this.placeCable(x, z, ground);
    }

    private void placeCable(int x, int z, int ground)
    {
        final int dx = CENTER_X - x;
        final int dz = CENTER_Z - z;
        final int steps = Math.max(Math.abs(dx), Math.abs(dz)) * 2;

        int lastZ = z;

        for (int i = 2; i < steps; i++)
        {
            final double progress = i / (double) steps;
            final int cableX = (int) Math.round(x + dx * progress);
            final int cableZ = (int) Math.round(z + dz * progress);
            final int cableY = (int) Math.round(ground + TOWER_HEIGHT + (RECEIVER_HEIGHT + 4 - TOWER_HEIGHT) * progress - Math.sin(progress * Math.PI) * 1.5D);
            // Bars only connect to their direct neighbours
            this.place(cableX, cableY, lastZ, BARS);
            this.place(cableX, cableY, cableZ, BARS);
            lastZ = cableZ;
        }
    }

    private void placeReceiver(int ground)
    {
        final int floor = ground + RECEIVER_HEIGHT;
        this.placeModule(CENTER_X - 2, CENTER_Z - 2, CENTER_X + 2, CENTER_Z + 2, floor + 1, 4, WHITE, RED);
        this.fill(CENTER_X, floor + 6, CENTER_Z, CENTER_X, floor + 9, CENTER_Z, BARS);
        this.fill(CENTER_X - 1, floor + 2, CENTER_Z - 2, CENTER_X + 1, floor + 2, CENTER_Z - 2, GLASS);
        this.fill(CENTER_X - 1, floor + 2, CENTER_Z + 2, CENTER_X + 1, floor + 2, CENTER_Z + 2, GLASS);
        this.fill(CENTER_X - 2, floor + 1, CENTER_Z, CENTER_X - 2, floor + 2, CENTER_Z, AIR);
        this.fill(CENTER_X - 1, floor - 1, CENTER_Z - 1, CENTER_X + 1, floor - 1, CENTER_Z + 1, GRAY);
        this.fill(CENTER_X, floor - 4, CENTER_Z, CENTER_X, floor - 2, CENTER_Z, BARS);
        this.place(CENTER_X, floor - 5, CENTER_Z, LIGHT);
        this.placeChest(CENTER_X + 1, floor + 1, CENTER_Z, EnumFacing.WEST, LootHandlerGC.TABLE_MOON_RADIO_TELESCOPE);
        this.placeMachine(CENTER_X, floor + 1, CENTER_Z + 1, GCBlocks.machineTiered.getDefaultState(), EnumFacing.NORTH);
        this.placeTorch(CENTER_X, floor + 3, CENTER_Z - 1, EnumFacing.SOUTH);
    }

    private void placeBridge(int ground)
    {
        final int floor = ground + RECEIVER_HEIGHT;

        for (int x = 2; x < CENTER_X - 2; x++)
        {
            if (x < 4 || this.rand.nextInt(7) != 0)
            {
                this.place(x, floor, CENTER_Z, GRATING);
            }
        }

        this.fill(0, ground, CENTER_Z, 0, floor, CENTER_Z, AIR);
        this.fill(2, floor + 1, CENTER_Z, 2, floor + 3, CENTER_Z, AIR);
        this.fill(1, ground, CENTER_Z - 1, 1, floor, CENTER_Z - 1, AIR);
        this.placeLadder(1, ground, floor, CENTER_Z - 1, EnumFacing.NORTH);
        this.place(2, floor, CENTER_Z - 1, GRATING);
    }

    private void placeControlRoom(int ground)
    {
        this.placeModule(0, 0, 6, 6, ground, 4, WHITE, RED);
        this.fill(6, ground, 3, 6, ground + 1, 3, AIR);
        this.fill(2, ground + 1, 6, 4, ground + 2, 6, GLASS);
        this.fill(2, ground, 5, 4, ground, 5, TABLE);
        this.placeDeadPlant(4, ground + 1, 5);
        this.place(1, ground, 5, Blocks.CRAFTING_TABLE.getDefaultState());
        this.placeFurnace(5, ground, 5, EnumFacing.NORTH);
        this.fill(3, ground, 2, 3, ground, 3, carpet(EnumDyeColor.RED));
        this.placeSeat(3, ground, 4, EnumFacing.SOUTH);
        this.fill(1, ground, 1, 1, ground + 2, 2, Blocks.BOOKSHELF.getDefaultState());
        this.placeChest(3, ground, 1, EnumFacing.SOUTH, LootHandlerGC.TABLE_MOON_SUPPLIES);
        this.placeArcLamp(3, ground + 3, 3, EnumFacing.UP);
        this.placeMachine(5, ground, 1, GCBlocks.machineTiered.getDefaultState(), EnumFacing.SOUTH);
        this.placeSolarPanel(3, ground + 5, 3);
    }
}
