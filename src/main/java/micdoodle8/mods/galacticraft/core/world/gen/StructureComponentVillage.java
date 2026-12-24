/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen;

import java.util.List;
import java.util.Random;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockGlowstoneTorch;
import micdoodle8.mods.galacticraft.core.entities.EntityAlienVillager;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.template.TemplateManager;

public abstract class StructureComponentVillage extends StructureComponent
{

    static
    {
        try
        {
            MapGenVillageMoon.initiateStructures();
        } catch (Throwable e)
        {

        }
    }

    private static final int MAX_HEIGHT_DIFFERENCE = 3;

    private int villagersSpawned;
    protected StructureComponentVillageStartPiece startPiece;

    public StructureComponentVillage()
    {
    }

    protected StructureComponentVillage(StructureComponentVillageStartPiece par1ComponentVillageStartPiece, int par2)
    {
        super(par2);
        this.startPiece = par1ComponentVillageStartPiece;
    }

    @Override
    protected void writeStructureToNBT(NBTTagCompound nbttagcompound)
    {
        nbttagcompound.setInteger("VCount", this.villagersSpawned);
    }

    @Override
    protected void readStructureFromNBT(NBTTagCompound nbt, TemplateManager manager)
    {
        this.villagersSpawned = nbt.getInteger("VCount");
    }

    protected StructureComponent getNextComponentNN(StructureComponentVillageStartPiece par1ComponentVillageStartPiece, List<StructureComponent> par2List, Random par3Random, int par4, int par5)
    {
        switch (this.getCoordBaseMode().getHorizontalIndex())
        {
            case 0:
                return StructureVillagePiecesMoon.getNextStructureComponent(par1ComponentVillageStartPiece, par2List, par3Random, this.boundingBox.minX - 1, this.boundingBox.minY + par4,
                    this.boundingBox.minZ + par5, EnumFacing.byHorizontalIndex(1), this.getComponentType());
            case 1:
                return StructureVillagePiecesMoon.getNextStructureComponent(par1ComponentVillageStartPiece, par2List, par3Random, this.boundingBox.minX + par5, this.boundingBox.minY + par4,
                    this.boundingBox.minZ - 1, EnumFacing.byHorizontalIndex(2), this.getComponentType());
            case 2:
                return StructureVillagePiecesMoon.getNextStructureComponent(par1ComponentVillageStartPiece, par2List, par3Random, this.boundingBox.minX - 1, this.boundingBox.minY + par4,
                    this.boundingBox.minZ + par5, EnumFacing.byHorizontalIndex(1), this.getComponentType());
            case 3:
                return StructureVillagePiecesMoon.getNextStructureComponent(par1ComponentVillageStartPiece, par2List, par3Random, this.boundingBox.minX + par5, this.boundingBox.minY + par4,
                    this.boundingBox.minZ - 1, EnumFacing.byHorizontalIndex(2), this.getComponentType());
            default:
                return null;
        }
    }

    protected StructureComponent getNextComponentPP(StructureComponentVillageStartPiece par1ComponentVillageStartPiece, List<StructureComponent> par2List, Random par3Random, int par4, int par5)
    {
        switch (this.getCoordBaseMode().getHorizontalIndex())
        {
            case 0:
                return StructureVillagePiecesMoon.getNextStructureComponent(par1ComponentVillageStartPiece, par2List, par3Random, this.boundingBox.maxX + 1, this.boundingBox.minY + par4,
                    this.boundingBox.minZ + par5, EnumFacing.byHorizontalIndex(3), this.getComponentType());
            case 1:
                return StructureVillagePiecesMoon.getNextStructureComponent(par1ComponentVillageStartPiece, par2List, par3Random, this.boundingBox.minX + par5, this.boundingBox.minY + par4,
                    this.boundingBox.maxZ + 1, EnumFacing.byHorizontalIndex(0), this.getComponentType());
            case 2:
                return StructureVillagePiecesMoon.getNextStructureComponent(par1ComponentVillageStartPiece, par2List, par3Random, this.boundingBox.maxX + 1, this.boundingBox.minY + par4,
                    this.boundingBox.minZ + par5, EnumFacing.byHorizontalIndex(3), this.getComponentType());
            case 3:
                return StructureVillagePiecesMoon.getNextStructureComponent(par1ComponentVillageStartPiece, par2List, par3Random, this.boundingBox.minX + par5, this.boundingBox.minY + par4,
                    this.boundingBox.maxZ + 1, EnumFacing.byHorizontalIndex(0), this.getComponentType());
            default:
                return null;
        }
    }

    protected int getGroundLevel(World world, StructureBoundingBox chunkBox, int x, int z)
    {
        final ChunkProviderMoon terrain = ChunkProviderMoon.get(world);
        return terrain == null ? this.getAverageGroundLevel(world, chunkBox) : terrain.getSmoothedGroundLevel(x, z);
    }

    protected int getFrontGroundLevel(World world, StructureBoundingBox chunkBox)
    {
        final BlockPos front = this.getFrontPos();
        return this.getGroundLevel(world, chunkBox, front.getX(), front.getZ());
    }

    private BlockPos getFrontPos()
    {
        final int width = this.getCoordBaseMode().getAxis() == EnumFacing.Axis.Z ? this.boundingBox.getXSize() : this.boundingBox.getZSize();
        return new BlockPos(this.getXWithOffset(width / 2, 0), 0, this.getZWithOffset(width / 2, 0));
    }

    boolean fitsTerrain(ChunkProviderMoon terrain)
    {
        final BlockPos front = this.getFrontPos();
        final int level = terrain.getSmoothedGroundLevel(front.getX(), front.getZ());

        for (int x = this.boundingBox.minX; x <= this.boundingBox.maxX; x++)
        {
            for (int z = this.boundingBox.minZ; z <= this.boundingBox.maxZ; z++)
            {
                if (Math.abs(terrain.getGroundLevel(x, z) - level) > MAX_HEIGHT_DIFFERENCE)
                {
                    return false;
                }
            }
        }

        return true;
    }

    protected void placeTorch(World world, StructureBoundingBox chunkBox, int x, int y, int z, int supportX, int supportZ, IBlockState support)
    {
        final BlockPos pos = new BlockPos(this.getXWithOffset(x, z), this.getYWithOffset(y), this.getZWithOffset(x, z));

        if (chunkBox.isVecInside(pos))
        {
            final BlockPos supportPos = new BlockPos(this.getXWithOffset(supportX, supportZ), pos.getY(), this.getZWithOffset(supportX, supportZ));
            final EnumFacing facing = EnumFacing.getFacingFromVector(pos.getX() - supportPos.getX(), 0, pos.getZ() - supportPos.getZ());
            // The support can be in a chunk which is decorated later, and the torch would drop without it
            world.setBlockState(supportPos, support, 2);
            world.setBlockState(pos, GCBlocks.glowstoneTorch.getDefaultState().withProperty(BlockGlowstoneTorch.FACING, facing), 2);
        }
    }

    protected void placeDoorstep(World world, StructureBoundingBox chunkBox)
    {
        for (int x = 7; x <= 9; x++)
        {
            this.fillWithAir(world, chunkBox, x, 1, 0, x, 3, 0);
            this.setBlockState(world, Blocks.PLANKS.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks.EnumType.SPRUCE), x, 0, 0, chunkBox);
            this.replaceAirAndLiquidDownwards(world, ChunkProviderMoon.BLOCK_LOWER, x, -1, 0, chunkBox);
        }
    }

    protected int getAverageGroundLevel(World world, StructureBoundingBox boundingBox)
    {
        int i = 0;
        int j = 0;
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int k = this.boundingBox.minZ; k <= this.boundingBox.maxZ; ++k)
        {
            for (int l = this.boundingBox.minX; l <= this.boundingBox.maxX; ++l)
            {
                mutableBlockPos.setPos(l, 64, k);

                if (boundingBox.isVecInside(mutableBlockPos))
                {
                    i += world.getTopSolidOrLiquidBlock(mutableBlockPos).getY();
                    ++j;
                }
            }
        }

        if (j == 0)
        {
            return -1;
        } else
        {
            return i / j;
        }
    }

    protected static boolean canVillageGoDeeper(StructureBoundingBox par0StructureBoundingBox)
    {
        return par0StructureBoundingBox != null && par0StructureBoundingBox.minY > 10;
    }

    protected void spawnVillagers(World par1World, StructureBoundingBox par2StructureBoundingBox, int par3, int par4, int par5, int par6)
    {
        if (this.villagersSpawned < par6)
        {
            for (int var7 = this.villagersSpawned; var7 < par6; ++var7)
            {
                int var8 = this.getXWithOffset(par3 + var7, par5);
                final int var9 = this.getYWithOffset(par4);
                int var10 = this.getZWithOffset(par3 + var7, par5);

                var8 += par1World.rand.nextInt(3) - 1;
                var10 += par1World.rand.nextInt(3) - 1;

                if (!par2StructureBoundingBox.isVecInside(new BlockPos(var8, var9, var10)))
                {
                    break;
                }

                ++this.villagersSpawned;
                final EntityAlienVillager var11 = new EntityAlienVillager(par1World);
                var11.setLocationAndAngles(var8 + 0.5D, var9, var10 + 0.5D, 0.0F, 0.0F);
                par1World.spawnEntity(var11);
            }
        }
    }
}
