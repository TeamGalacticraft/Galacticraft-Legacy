/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen;

import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockPlanks;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.template.TemplateManager;

public class StructureComponentVillagePathGen extends StructureComponentVillageRoadPiece
{

    private int averageGroundLevel;

    public StructureComponentVillagePathGen()
    {
    }

    public StructureComponentVillagePathGen(StructureComponentVillageStartPiece par1ComponentVillageStartPiece, int par2, Random par3Random, StructureBoundingBox par4StructureBoundingBox, EnumFacing par5)
    {
        super(par1ComponentVillageStartPiece, par2);
        this.setCoordBaseMode(par5);
        this.boundingBox = par4StructureBoundingBox;
        this.averageGroundLevel = Math.max(par4StructureBoundingBox.getXSize(), par4StructureBoundingBox.getZSize());
    }

    @Override
    protected void writeStructureToNBT(NBTTagCompound nbt)
    {
        super.writeStructureToNBT(nbt);

        nbt.setInteger("AvgGroundLevel", this.averageGroundLevel);
    }

    @Override
    protected void readStructureFromNBT(NBTTagCompound nbt, TemplateManager manager)
    {
        super.readStructureFromNBT(nbt, manager);

        this.averageGroundLevel = nbt.getInteger("AvgGroundLevel");
    }

    @Override
    public void buildComponent(StructureComponent par1StructureComponent, List<StructureComponent> par2List, Random par3Random)
    {
        boolean var4 = false;
        int var5;
        StructureComponent var6;

        for (var5 = par3Random.nextInt(5); var5 < this.averageGroundLevel - 8; var5 += 2 + par3Random.nextInt(5))
        {
            var6 = this.getNextComponentNN((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, 0, var5);

            if (var6 != null)
            {
                var5 += Math.max(var6.getBoundingBox().getXSize(), var6.getBoundingBox().getZSize());
                var4 = true;
            }
        }

        for (var5 = par3Random.nextInt(5); var5 < this.averageGroundLevel - 8; var5 += 2 + par3Random.nextInt(5))
        {
            var6 = this.getNextComponentPP((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, 0, var5);

            if (var6 != null)
            {
                var5 += Math.max(var6.getBoundingBox().getXSize(), var6.getBoundingBox().getZSize());
                var4 = true;
            }
        }

        if (var4 && par3Random.nextInt(3) > 0)
        {
            switch (this.getCoordBaseMode().getHorizontalIndex())
            {
                case 0:
                    StructureVillagePiecesMoon.getNextStructureComponentVillagePath((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, this.boundingBox.minX - 1,
                        this.boundingBox.minY, this.boundingBox.maxZ - 2, EnumFacing.byHorizontalIndex(1), this.getComponentType());
                    break;
                case 1:
                    StructureVillagePiecesMoon.getNextStructureComponentVillagePath((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, this.boundingBox.minX,
                        this.boundingBox.minY, this.boundingBox.minZ - 1, EnumFacing.byHorizontalIndex(2), this.getComponentType());
                    break;
                case 2:
                    StructureVillagePiecesMoon.getNextStructureComponentVillagePath((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, this.boundingBox.minX - 1,
                        this.boundingBox.minY, this.boundingBox.minZ, EnumFacing.byHorizontalIndex(1), this.getComponentType());
                    break;
                case 3:
                    StructureVillagePiecesMoon.getNextStructureComponentVillagePath((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, this.boundingBox.maxX - 2,
                        this.boundingBox.minY, this.boundingBox.minZ - 1, EnumFacing.byHorizontalIndex(2), this.getComponentType());
            }
        }

        if (var4 && par3Random.nextInt(3) > 0)
        {
            switch (this.getCoordBaseMode().getHorizontalIndex())
            {
                case 0:
                    StructureVillagePiecesMoon.getNextStructureComponentVillagePath((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, this.boundingBox.maxX + 1,
                        this.boundingBox.minY, this.boundingBox.maxZ - 2, EnumFacing.byHorizontalIndex(3), this.getComponentType());
                    break;
                case 1:
                    StructureVillagePiecesMoon.getNextStructureComponentVillagePath((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, this.boundingBox.minX,
                        this.boundingBox.minY, this.boundingBox.maxZ + 1, EnumFacing.byHorizontalIndex(0), this.getComponentType());
                    break;
                case 2:
                    StructureVillagePiecesMoon.getNextStructureComponentVillagePath((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, this.boundingBox.maxX + 1,
                        this.boundingBox.minY, this.boundingBox.minZ, EnumFacing.byHorizontalIndex(3), this.getComponentType());
                    break;
                case 3:
                    StructureVillagePiecesMoon.getNextStructureComponentVillagePath((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, this.boundingBox.maxX - 2,
                        this.boundingBox.minY, this.boundingBox.maxZ + 1, EnumFacing.byHorizontalIndex(0), this.getComponentType());
            }
        }
    }

    public static StructureBoundingBox func_74933_a(StructureComponentVillageStartPiece par0ComponentVillageStartPiece, List<StructureComponent> par1List, Random par2Random, int par3, int par4, int par5, EnumFacing par6)
    {
        for (int var7 = 7 * MathHelper.getInt(par2Random, 3, 5); var7 >= 7; var7 -= 7)
        {
            final StructureBoundingBox var8 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, 0, 0, 0, 3, 3, var7, par6);

            if (StructureComponent.findIntersecting(par1List, var8) == null)
            {
                return var8;
            }
        }

        return null;
    }

    @Override
    public boolean addComponentParts(World world, Random rand, StructureBoundingBox chunkBox)
    {
        final ChunkProviderMoon terrain = ChunkProviderMoon.get(world);

        for (int x = Math.max(this.boundingBox.minX, chunkBox.minX); x <= Math.min(this.boundingBox.maxX, chunkBox.maxX); x++)
        {
            for (int z = Math.max(this.boundingBox.minZ, chunkBox.minZ); z <= Math.min(this.boundingBox.maxZ, chunkBox.maxZ); z++)
            {
                final int surface = world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z)).getY();
                this.placePath(world, x, z, surface, terrain == null ? surface : terrain.getSmoothedGroundLevel(x, z));
            }
        }

        return true;
    }

    private void placePath(World world, int x, int z, int surface, int level)
    {
        for (int y = surface; y < level - 1; y++)
        {
            world.setBlockState(new BlockPos(x, y, z), ChunkProviderMoon.BLOCK_LOWER, 2);
        }

        world.setBlockState(new BlockPos(x, level - 1, z), Blocks.PLANKS.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks.EnumType.SPRUCE), 2);

        for (int y = level; y < Math.max(surface, level + 3); y++)
        {
            world.setBlockToAir(new BlockPos(x, y, z));
        }
    }
}
