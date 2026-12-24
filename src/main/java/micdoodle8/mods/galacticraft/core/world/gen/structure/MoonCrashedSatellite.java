/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen.structure;

import java.util.Random;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockBasic;
import micdoodle8.mods.galacticraft.core.event.LootHandlerGC;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class MoonCrashedSatellite extends MoonStructure
{

    private static final int CENTER = 13;
    private static final int CRATER_RADIUS = 9;
    private static final double CRATER_DEPTH = 3.4D;
    private static final double TILT = Math.toRadians(25);
    private static final double BODY_LENGTH = 6.0D;
    private static final double BODY_RADIUS = 3.5D;

    private static final IBlockState FOIL = metal(BlockBasic.EnumBlockBasic.DECO_BLOCK_COPPER);
    private static final IBlockState METAL = metal(BlockBasic.EnumBlockBasic.DECO_BLOCK_ALUMINUM);
    private static final IBlockState DARK_METAL = metal(BlockBasic.EnumBlockBasic.DECO_BLOCK_METEOR_IRON);

    public MoonCrashedSatellite(World world, Random rand, BlockPos corner)
    {
        super(world, rand, corner, 8);
    }

    @Override
    protected boolean canBuild(int ground)
    {
        return this.isUndisturbed(6, ground - 8, 9, 20, ground - 3, 17);
    }

    @Override
    protected void build(int ground)
    {
        final int centerY = ground - 1;
        this.levelGround(CENTER, CENTER, 11, 18, ground);
        this.digCrater(ground);
        this.placeSatellite(centerY);
        this.placeWing(ground + 1);
        this.placeTornOffWing();
        this.placeTornOffDish();
        this.placeBreach(centerY);
        this.placeInstrumentDeck(centerY);
        this.placeFuelDeck(centerY);
    }

    private void digCrater(int ground)
    {
        for (int x = 0; x < SIZE; x++)
        {
            for (int z = 0; z < SIZE; z++)
            {
                final double distance = getDistance(x - CENTER - 1, z - CENTER);

                if (distance <= CRATER_RADIUS)
                {
                    final int depth = (int) Math.round(CRATER_DEPTH * (1 - distance * distance / (CRATER_RADIUS * CRATER_RADIUS)));
                    this.setGround(x, z, ground - depth, this.rand.nextInt(5) == 0 ? ROCK : DIRT);
                } else if (distance <= CRATER_RADIUS + 2)
                {
                    this.setGround(x, z, ground + (this.rand.nextInt(3) == 0 ? 0 : 1), DIRT);
                }
            }
        }
    }

    private void placeSatellite(int centerY)
    {
        for (int dx = -8; dx <= 8; dx++)
        {
            for (int dy = -7; dy <= 7; dy++)
            {
                // Along the body, the nose points into the ground
                final double along = dx * Math.cos(TILT) - dy * Math.sin(TILT);
                final double up = dx * Math.sin(TILT) + dy * Math.cos(TILT);

                for (int dz = -4; dz <= 4; dz++)
                {
                    final IBlockState state = this.getSatelliteBlock(along, up, dz);

                    if (state != null)
                    {
                        this.place(CENTER + dx, centerY + dy, CENTER + dz, state);
                    }
                }
            }
        }
    }

    private IBlockState getSatelliteBlock(double along, double up, int side)
    {
        final double radius = getDistance(up, side);

        if (Math.abs(along) <= BODY_LENGTH && radius <= BODY_RADIUS)
        {
            if (radius <= BODY_RADIUS - 1 && Math.abs(along) <= BODY_LENGTH - 1)
            {
                return AIR;
            }

            return Math.abs(along) > BODY_LENGTH - 1 ? PANEL : Math.abs(along) < 0.6D ? METAL : FOIL;
        }

        return null;
    }

    private void placeTornOffDish()
    {
        final int x = 6;
        final int z = 21;
        // Only the upper edge sticks out of the ground
        final int centerY = this.getGround(x, z) - 3;
        this.placeDishRing(x, centerY, z, 0.0D, 2.3D, METAL);
        this.placeDishRing(x - 1, centerY, z, 1.8D, 3.3D, METAL);
        this.placeDishRing(x - 2, centerY, z, 2.9D, 4.3D, DARK_METAL);
    }

    private void placeDishRing(int x, int centerY, int centerZ, double innerRadius, double outerRadius, IBlockState state)
    {
        for (int dy = -4; dy <= 4; dy++)
        {
            for (int dz = -4; dz <= 4; dz++)
            {
                final double radius = getDistance(dy, dz);

                if (radius >= innerRadius && radius <= outerRadius)
                {
                    this.place(x, centerY + dy, centerZ + dz, state);
                }
            }
        }
    }

    private void placeWing(int y)
    {
        this.fill(CENTER, y, 1, CENTER, y, CENTER - 3, PANEL);

        for (int z = 2; z <= 8; z += 3)
        {
            this.placeSolarPanel(CENTER, y, z);
        }
    }

    private void placeTornOffWing()
    {
        this.placeFallenSolarPanel(17, 25);
        this.placeFallenSolarPanel(20, 24);
        this.placeFallenSolarPanel(24, 21);
    }

    private void placeFallenSolarPanel(int x, int z)
    {
        final int y = this.getGround(x, z);

        for (int dx = -1; dx <= 1; dx++)
        {
            for (int dz = -1; dz <= 1; dz++)
            {
                this.setGround(x + dx, z + dz, y, DIRT);
            }
        }

        // The panel is two blocks above its base, so that it lies on the ground
        this.placeSolarPanel(x, y - 2, z);
    }

    private void placeBreach(int centerY)
    {
        final int floor = centerY - 2;
        this.fill(CENTER - 1, floor, CENTER + 1, CENTER, floor + 2, CENTER + 4, AIR);
        this.fill(CENTER - 1, floor - 1, CENTER - 1, CENTER, floor - 1, CENTER + 3, PLATE);
        // The meteor which hit the satellite
        this.placeMeteor(CENTER, floor, CENTER - 1);
    }

    private void placeInstrumentDeck(int centerY)
    {
        this.fill(CENTER - 3, centerY - 2, CENTER - 1, CENTER - 2, centerY - 2, CENTER + 1, PLATE);
        this.fill(CENTER - 5, centerY - 1, CENTER - 1, CENTER - 4, centerY - 1, CENTER + 1, PLATE);
        this.placeStairs(CENTER - 1, centerY - 2, CENTER, GCBlocks.tinStairs1, EnumFacing.WEST, BlockStairs.EnumHalf.BOTTOM);
        this.placeStairs(CENTER - 3, centerY - 1, CENTER, GCBlocks.tinStairs1, EnumFacing.WEST, BlockStairs.EnumHalf.BOTTOM);

        this.fill(CENTER - 3, centerY, CENTER - 2, CENTER - 2, centerY, CENTER - 2, FOIL);
        this.placeMachine(CENTER - 3, centerY - 1, CENTER - 1, GCBlocks.machineTiered.getDefaultState(), EnumFacing.SOUTH);
        this.placeMachine(CENTER - 2, centerY - 1, CENTER - 1, GCBlocks.machineBase.getDefaultState(), EnumFacing.SOUTH);
        this.placeMachine(CENTER - 2, centerY - 1, CENTER + 1, GCBlocks.machineBase.getDefaultState(), EnumFacing.NORTH);
        this.placeMachine(CENTER - 3, centerY - 1, CENTER + 1, GCBlocks.refinery.getDefaultState(), EnumFacing.NORTH);
        this.placeMachine(CENTER - 4, centerY, CENTER - 1, GCBlocks.machineTiered.getDefaultState(), EnumFacing.SOUTH);
        this.placeMachine(CENTER - 4, centerY, CENTER + 1, GCBlocks.machineTiered.getDefaultState(), EnumFacing.NORTH);
        this.fill(CENTER - 5, centerY, CENTER - 1, CENTER - 5, centerY + 1, CENTER - 1, DARK_METAL);
        this.fill(CENTER - 5, centerY, CENTER + 1, CENTER - 5, centerY + 1, CENTER + 1, DARK_METAL);
        this.placeChest(CENTER - 5, centerY, CENTER, EnumFacing.EAST, LootHandlerGC.TABLE_MOON_EXTRACTION_SITE);
        this.placeArcLamp(CENTER - 2, centerY + 3, CENTER, EnumFacing.UP);
        this.placeTorch(CENTER - 4, centerY + 2, CENTER - 2, EnumFacing.SOUTH);
        this.placeTorch(CENTER - 4, centerY + 2, CENTER + 2, EnumFacing.NORTH);
    }

    private void placeFuelDeck(int centerY)
    {
        final int floor = centerY - 3;
        this.fill(CENTER + 1, floor - 1, CENTER - 1, CENTER + 4, floor - 1, CENTER + 1, PLATE);
        this.placeStairs(CENTER + 1, floor, CENTER, GCBlocks.tinStairs1, EnumFacing.WEST, BlockStairs.EnumHalf.BOTTOM);

        for (int x = CENTER + 2; x <= CENTER + 3; x++)
        {
            this.placeFuelTank(x, floor, CENTER - 1, 6 + this.rand.nextInt(8));
            this.place(x, floor + 1, CENTER - 1, GCBlocks.fluidTank.getDefaultState());
        }

        this.placeMachine(CENTER + 2, floor, CENTER + 1, GCBlocks.machineTiered.getDefaultState(), EnumFacing.NORTH);
        this.placeMachine(CENTER + 3, floor, CENTER + 1, GCBlocks.machineBase.getDefaultState(), EnumFacing.NORTH);
        this.placeChest(CENTER + 4, floor, CENTER, EnumFacing.WEST, LootHandlerGC.TABLE_MOON_SUPPLIES);
        this.placeTorch(CENTER + 1, centerY - 1, CENTER - 2, EnumFacing.SOUTH);
        this.placeTorch(CENTER + 1, centerY - 1, CENTER + 2, EnumFacing.NORTH);
    }
}
