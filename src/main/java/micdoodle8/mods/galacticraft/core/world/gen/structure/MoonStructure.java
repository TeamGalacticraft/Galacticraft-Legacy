/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen.structure;

import java.util.Random;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GCFluids;
import micdoodle8.mods.galacticraft.core.blocks.BlockBasic;
import micdoodle8.mods.galacticraft.core.blocks.BlockBasicMoon;
import micdoodle8.mods.galacticraft.core.blocks.BlockBrightLamp;
import micdoodle8.mods.galacticraft.core.blocks.BlockGlowstoneTorch;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachineBase;
import micdoodle8.mods.galacticraft.core.blocks.BlockScreen;
import micdoodle8.mods.galacticraft.core.entities.EntityBuggy;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFallenMeteor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFluidTank;
import micdoodle8.mods.galacticraft.core.tile.TileEntitySolar;
import micdoodle8.mods.galacticraft.core.world.gen.ChunkProviderMoon;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockCarpet;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockColored;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockStoneSlab;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBed;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityFlowerPot;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

/** Uses local coordinates from 0 to SIZE - 1, which are turned in a random direction. */
public abstract class MoonStructure
{

    protected static final int SIZE = 28;

    protected static final IBlockState AIR = Blocks.AIR.getDefaultState();
    protected static final IBlockState ROCK = ChunkProviderMoon.BLOCK_LOWER;
    protected static final IBlockState DIRT = ChunkProviderMoon.BLOCK_FILL;
    protected static final IBlockState PLATE = GCBlocks.basicBlock.getDefaultState().withProperty(BlockBasic.BASIC_TYPE, BlockBasic.EnumBlockBasic.ALUMINUM_DECORATION_BLOCK_0);
    protected static final IBlockState PANEL = GCBlocks.basicBlock.getDefaultState().withProperty(BlockBasic.BASIC_TYPE, BlockBasic.EnumBlockBasic.ALUMINUM_DECORATION_BLOCK_1);
    protected static final IBlockState GRATING = GCBlocks.grating.getDefaultState();
    protected static final IBlockState BARS = Blocks.IRON_BARS.getDefaultState();
    protected static final IBlockState GLASS = Blocks.GLASS.getDefaultState();
    protected static final IBlockState TABLE = Blocks.STONE_SLAB.getDefaultState().withProperty(BlockStoneSlab.VARIANT, BlockStoneSlab.EnumType.QUARTZ).withProperty(BlockSlab.HALF, BlockSlab.EnumBlockHalf.TOP);
    protected static final IBlockState LIGHT = Blocks.SEA_LANTERN.getDefaultState();

    protected final Random rand;
    private final World world;
    private final BlockPos corner;
    private final int turns;
    private final int maxHeightDifference;

    protected MoonStructure(World world, Random rand, BlockPos corner, int maxHeightDifference)
    {
        this.world = world;
        this.rand = rand;
        this.corner = corner;
        this.turns = rand.nextInt(4);
        this.maxHeightDifference = maxHeightDifference;
    }

    public final boolean generate()
    {
        int min = 255;
        int max = 0;
        int sum = 0;

        for (int x = 0; x < SIZE; x++)
        {
            for (int z = 0; z < SIZE; z++)
            {
                final int ground = this.getGround(x, z);

                if (!isNaturalMoonBlock(this.world.getBlockState(this.getPos(x, ground - 1, z))))
                {
                    return false;
                }

                min = Math.min(min, ground);
                max = Math.max(max, ground);
                sum += ground;
            }
        }

        final int ground = Math.round(sum / (float) (SIZE * SIZE));

        if (max - min > this.maxHeightDifference || !this.canBuild(ground))
        {
            return false;
        }

        this.build(ground);
        return true;
    }

    protected boolean canBuild(int ground)
    {
        return true;
    }

    protected abstract void build(int ground);

    protected final BlockPos getPos(int x, int y, int z)
    {
        final int last = SIZE - 1;

        switch (this.turns)
        {
            case 1:
                return this.corner.add(last - z, y, x);
            case 2:
                return this.corner.add(last - x, y, last - z);
            case 3:
                return this.corner.add(z, y, last - x);
            default:
                return this.corner.add(x, y, z);
        }
    }

    private EnumFacing turn(EnumFacing facing)
    {
        return facing.getAxis() == EnumFacing.Axis.Y ? facing : EnumFacing.byHorizontalIndex(facing.getHorizontalIndex() + this.turns);
    }

    /** The first y level above the ground */
    protected final int getGround(int x, int z)
    {
        return this.world.getHeight(this.getPos(x, 0, z)).getY();
    }

    protected final boolean isUndisturbed(int minX, int minY, int minZ, int maxX, int maxY, int maxZ)
    {
        for (int x = minX; x <= maxX; x++)
        {
            for (int y = minY; y <= maxY; y++)
            {
                for (int z = minZ; z <= maxZ; z++)
                {
                    final IBlockState state = this.world.getBlockState(this.getPos(x, y, z));

                    if (y < 6 || state.getBlock() != Blocks.AIR && !isNaturalMoonBlock(state))
                    {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    private static boolean isNaturalMoonBlock(IBlockState state)
    {
        return state.getBlock() == GCBlocks.blockMoon && state.getValue(BlockBasicMoon.BASIC_TYPE_MOON) != BlockBasicMoon.EnumBlockBasicMoon.MOON_DUNGEON_BRICK;
    }

    protected final void place(int x, int y, int z, IBlockState state)
    {
        if (x >= 0 && z >= 0 && x < SIZE && z < SIZE)
        {
            // 16: no observer updates
            this.world.setBlockState(this.getPos(x, y, z), state, 2 | 16);
        }
    }

    protected final void fill(int minX, int minY, int minZ, int maxX, int maxY, int maxZ, IBlockState state)
    {
        for (int x = minX; x <= maxX; x++)
        {
            for (int y = minY; y <= maxY; y++)
            {
                for (int z = minZ; z <= maxZ; z++)
                {
                    this.place(x, y, z, state);
                }
            }
        }
    }

    protected final void placeRoom(int minX, int minY, int minZ, int maxX, int maxY, int maxZ, IBlockState floor, IBlockState walls)
    {
        this.fill(minX, minY, minZ, maxX, maxY, maxZ, walls);
        this.fill(minX, minY, minZ, maxX, minY, maxZ, floor);
        this.fill(minX + 1, minY + 1, minZ + 1, maxX - 1, maxY - 1, maxZ - 1, AIR);
    }

    protected final void placeModule(int minX, int minZ, int maxX, int maxZ, int ground, int height, IBlockState walls, IBlockState stripe)
    {
        final int roof = ground + height;
        this.placeRoom(minX, ground - 1, minZ, maxX, roof, maxZ, PLATE, walls);
        this.fill(minX, roof, minZ, maxX, roof, maxZ, AIR);
        this.fill(minX + 1, roof, minZ + 1, maxX - 1, roof, maxZ - 1, PANEL);
        this.fill(minX + 2, roof, minZ + 2, maxX - 2, roof, maxZ - 2, walls);

        for (int x = minX; x <= maxX; x++)
        {
            for (int z = minZ; z <= maxZ; z++)
            {
                final boolean edgeX = x == minX || x == maxX;
                final boolean edgeZ = z == minZ || z == maxZ;

                if (edgeX && edgeZ)
                {
                    this.fill(x, ground, z, x, roof - 1, z, AIR);
                    this.fill(x, ground, z, x, roof - 2, z, PANEL);
                } else if (edgeX || edgeZ)
                {
                    this.place(x, ground, z, PANEL);
                    this.place(x, roof - 1, z, stripe);
                }
            }
        }
    }

    protected final void setGround(int x, int z, int ground, IBlockState top)
    {
        final int current = this.getGround(x, z);

        for (int y = current - 1; y >= ground; y--)
        {
            this.place(x, y, z, AIR);
        }

        for (int y = current; y < ground - 1; y++)
        {
            this.place(x, y, z, ROCK);
        }

        this.place(x, ground - 1, z, top);
    }

    protected final void levelGround(int centerX, int centerZ, int innerRadius, int outerRadius, int ground)
    {
        for (int x = 0; x < SIZE; x++)
        {
            for (int z = 0; z < SIZE; z++)
            {
                final double distance = getDistance(x - centerX, z - centerZ);

                if (distance <= outerRadius)
                {
                    final double blend = MathHelper.clamp((distance - innerRadius) / (outerRadius - innerRadius), 0.0D, 1.0D);
                    this.setGround(x, z, (int) Math.round(ground + (this.getGround(x, z) - ground) * blend), ChunkProviderMoon.BLOCK_TOP);
                }
            }
        }
    }

    protected static double getDistance(double x, double z)
    {
        return Math.sqrt(x * x + z * z);
    }

    /** @param facing the side which opens, it needs free space in front */
    protected final void placeChest(int x, int y, int z, EnumFacing facing, ResourceLocation lootTable)
    {
        this.place(x, y, z, Blocks.CHEST.getDefaultState().withProperty(BlockChest.FACING, this.turn(facing)));
        final TileEntity chest = this.world.getTileEntity(this.getPos(x, y, z));

        if (chest instanceof TileEntityChest)
        {
            ((TileEntityChest) chest).setLootTable(lootTable, this.rand.nextLong());
        }
    }

    /** @param support the side with the block that holds the lamp, it drops without one */
    protected final void placeArcLamp(int x, int y, int z, EnumFacing support)
    {
        this.place(x, y, z, GCBlocks.brightLamp.getDefaultState().withProperty(BlockBrightLamp.FACING, this.turn(support)));
    }

    protected final void placeTorch(int x, int y, int z, EnumFacing awayFromWall)
    {
        this.place(x, y, z, GCBlocks.glowstoneTorch.getDefaultState().withProperty(BlockGlowstoneTorch.FACING, this.turn(awayFromWall)));
    }

    /** @param front the side with the controls, like when a player places the block */
    protected final void placeMachine(int x, int y, int z, IBlockState machine, EnumFacing front)
    {
        this.place(x, y, z, machine.withProperty(BlockMachineBase.FACING, this.turn(front)));
    }

    protected final void placeLadder(int x, int minY, int maxY, int z, EnumFacing awayFromWall)
    {
        this.fill(x, minY, z, x, maxY, z, Blocks.LADDER.getDefaultState().withProperty(BlockLadder.FACING, this.turn(awayFromWall)));
    }

    /** @param front the direction in which someone on the seat looks */
    protected final void placeSeat(int x, int y, int z, EnumFacing front)
    {
        this.placeStairs(x, y, z, Blocks.QUARTZ_STAIRS, front.getOpposite(), BlockStairs.EnumHalf.BOTTOM);
    }

    protected final void placeFuelTank(int x, int y, int z, int buckets)
    {
        this.place(x, y, z, GCBlocks.fluidTank.getDefaultState());
        final TileEntity tank = this.world.getTileEntity(this.getPos(x, y, z));

        if (tank instanceof TileEntityFluidTank)
        {
            ((TileEntityFluidTank) tank).fluidTank.fill(new FluidStack(GCFluids.fluidFuel, buckets * Fluid.BUCKET_VOLUME), true);
        }
    }

    protected final void placeScreen(int x, int y, int z, EnumFacing front)
    {
        this.place(x, y, z, GCBlocks.screen.getDefaultState().withProperty(BlockScreen.FACING, this.turn(front)));
    }

    protected final void placeMeteor(int x, int y, int z)
    {
        this.place(x, y, z, GCBlocks.fallenMeteor.getDefaultState());
        final TileEntity meteor = this.world.getTileEntity(this.getPos(x, y, z));

        if (meteor instanceof TileEntityFallenMeteor)
        {
            ((TileEntityFallenMeteor) meteor).setHeatLevel(0);
        }
    }

    protected final void placeFurnace(int x, int y, int z, EnumFacing front)
    {
        this.place(x, y, z, Blocks.FURNACE.getDefaultState().withProperty(BlockHorizontal.FACING, this.turn(front)));
    }

    /** @param head the direction from the foot to the head of the bed */
    protected final void placeBed(int x, int y, int z, EnumFacing head, EnumDyeColor color)
    {
        final IBlockState bed = Blocks.BED.getDefaultState().withProperty(BlockHorizontal.FACING, this.turn(head));
        this.place(x, y, z, bed.withProperty(BlockBed.PART, BlockBed.EnumPartType.FOOT));
        this.place(x + head.getXOffset(), y, z + head.getZOffset(), bed.withProperty(BlockBed.PART, BlockBed.EnumPartType.HEAD));
        this.setBedColor(x, y, z, color);
        this.setBedColor(x + head.getXOffset(), y, z + head.getZOffset(), color);
    }

    private void setBedColor(int x, int y, int z, EnumDyeColor color)
    {
        final TileEntity bed = this.world.getTileEntity(this.getPos(x, y, z));

        if (bed instanceof TileEntityBed)
        {
            ((TileEntityBed) bed).setColor(color);
        }
    }

    protected final void placeDeadPlant(int x, int y, int z)
    {
        this.place(x, y, z, Blocks.FLOWER_POT.getDefaultState());
        final TileEntity pot = this.world.getTileEntity(this.getPos(x, y, z));

        if (pot instanceof TileEntityFlowerPot)
        {
            ((TileEntityFlowerPot) pot).setItemStack(new ItemStack(Blocks.DEADBUSH));
        }
    }

    protected final void placeBuggy(int x, int y, int z, EnumFacing front)
    {
        final BlockPos pos = this.getPos(x, y, z);
        final EntityBuggy buggy = new EntityBuggy(this.world, pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 1);
        buggy.rotationYaw = this.turn(front).getHorizontalAngle();
        buggy.prevRotationYaw = buggy.rotationYaw;
        this.world.spawnEntity(buggy);
    }

    protected final void placeStairs(int x, int y, int z, Block stairs, EnumFacing highSide, BlockStairs.EnumHalf half)
    {
        this.place(x, y, z, stairs.getDefaultState().withProperty(BlockStairs.FACING, this.turn(highSide)).withProperty(BlockStairs.HALF, half));
    }

    protected final void placeSolarPanel(int x, int y, int z)
    {
        this.place(x, y, z, GCBlocks.solarPanel.getDefaultState());
        final BlockPos pos = this.getPos(x, y, z);
        final TileEntity panel = this.world.getTileEntity(pos);

        if (panel instanceof TileEntitySolar)
        {
            ((TileEntitySolar) panel).onCreate(this.world, pos);
        }
    }

    protected final void placeSolarPanelOnGround(int x, int ground, int z)
    {
        for (int dx = -1; dx <= 1; dx++)
        {
            for (int dz = -1; dz <= 1; dz++)
            {
                this.setGround(x + dx, z + dz, ground, ChunkProviderMoon.BLOCK_TOP);
            }
        }

        this.placeSolarPanel(x, ground, z);
    }

    protected final World getWorld()
    {
        return this.world;
    }

    protected static IBlockState metal(BlockBasic.EnumBlockBasic type)
    {
        return GCBlocks.basicBlock.getDefaultState().withProperty(BlockBasic.BASIC_TYPE, type);
    }

    protected static IBlockState moonOre(BlockBasicMoon.EnumBlockBasicMoon ore)
    {
        return GCBlocks.blockMoon.getDefaultState().withProperty(BlockBasicMoon.BASIC_TYPE_MOON, ore);
    }

    protected static IBlockState carpet(EnumDyeColor color)
    {
        return Blocks.CARPET.getDefaultState().withProperty(BlockCarpet.COLOR, color);
    }

    protected static IBlockState concrete(EnumDyeColor color)
    {
        return Blocks.CONCRETE.getDefaultState().withProperty(BlockColored.COLOR, color);
    }
}
