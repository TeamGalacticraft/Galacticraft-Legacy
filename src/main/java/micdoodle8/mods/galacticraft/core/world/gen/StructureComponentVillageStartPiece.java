/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.biome.BiomeProvider;
import net.minecraft.world.gen.structure.template.TemplateManager;

import lombok.Getter;

public class StructureComponentVillageStartPiece extends StructureComponentVillageWell
{

    @Getter
    public BiomeProvider biomeProvider;
    public int terrainType;
    public StructureVillagePieceWeightMoon structVillagePieceWeight;
    public List<StructureVillagePieceWeightMoon> structureVillageWeightedPieceList;
    public List<Object> pendingHouses = new ArrayList<>();
    public List<Object> pendingRoads = new ArrayList<>();

    public StructureComponentVillageStartPiece()
    {
    }

    public StructureComponentVillageStartPiece(BiomeProvider biomeProvider, Random par3Random, int par4, int par5, List<StructureVillagePieceWeightMoon> par6ArrayList, int par7)
    {
        super(null, 0, par3Random, par4, par5);
        this.biomeProvider = biomeProvider;
        this.structureVillageWeightedPieceList = par6ArrayList;
        this.terrainType = par7;
        this.startPiece = this;
    }

    @Override
    protected void writeStructureToNBT(NBTTagCompound nbt)
    {
        super.writeStructureToNBT(nbt);

        nbt.setInteger("TerrainType", this.terrainType);
    }

    @Override
    protected void readStructureFromNBT(NBTTagCompound nbt, TemplateManager manager)
    {
        super.readStructureFromNBT(nbt, manager);

        this.terrainType = nbt.getInteger("TerrainType");
    }

}
