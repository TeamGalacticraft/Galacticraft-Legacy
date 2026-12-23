/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.BiomeAdaptive;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraft.world.gen.structure.StructureStart;

public class MapGenVillageMoon extends MapGenStructure
{

    public static List<Biome> villageSpawnBiomes = Arrays.asList(new Biome[]
    {BiomeAdaptive.biomeDefault});
    private static final int SEED_SALT = 10387312;
    private final int terrainType;
    private static boolean initialized;

    static
    {
        try
        {
            MapGenVillageMoon.initiateStructures();
        } catch (Throwable e)
        {

        }
    }

    public static void initiateStructures() throws Throwable
    {
        if (!MapGenVillageMoon.initialized)
        {
            MapGenStructureIO.registerStructure(StructureVillageStartMoon.class, "MoonVillage");
            MapGenStructureIO.registerStructureComponent(StructureComponentVillageField.class, "MoonField1");
            MapGenStructureIO.registerStructureComponent(StructureComponentVillageField2.class, "MoonField2");
            MapGenStructureIO.registerStructureComponent(StructureComponentVillageHouse.class, "MoonHouse");
            MapGenStructureIO.registerStructureComponent(StructureComponentVillageRoadPiece.class, "MoonRoadPiece");
            MapGenStructureIO.registerStructureComponent(StructureComponentVillagePathGen.class, "MoonPath");
            MapGenStructureIO.registerStructureComponent(StructureComponentVillageTorch.class, "MoonTorch");
            MapGenStructureIO.registerStructureComponent(StructureComponentVillageStartPiece.class, "MoonWell");
            MapGenStructureIO.registerStructureComponent(StructureComponentVillageWoodHut.class, "MoonWoodHut");
        }

        MapGenVillageMoon.initialized = true;
    }

    public MapGenVillageMoon()
    {
        this.terrainType = 0;
    }

    @Override
    protected boolean canSpawnStructureAtCoords(int i, int j)
    {
        final int spacing = ConfigManagerCore.moonVillageSpacing;
        final int separation = ConfigManagerCore.moonVillageSeparation;
        final int regionX = Math.floorDiv(i, spacing);
        final int regionZ = Math.floorDiv(j, spacing);

        // Seed with the region, not with the chunk: every chunk of a region has
        // to agree on the one position where its village goes.
        // findNearestStructurePosBySpacing() relies on this as well.
        final Random regionRand = this.world.setRandomSeed(regionX, regionZ, SEED_SALT);
        final int villageX = regionX * spacing + regionRand.nextInt(spacing - separation);
        final int villageZ = regionZ * spacing + regionRand.nextInt(spacing - separation);

        return i == villageX && j == villageZ;
    }

    @Override
    public BlockPos getNearestStructurePos(World worldIn, BlockPos pos, boolean p_180706_3_)
    {
        this.world = worldIn;
        return findNearestStructurePosBySpacing(worldIn, this, pos, ConfigManagerCore.moonVillageSpacing, ConfigManagerCore.moonVillageSeparation, SEED_SALT, false, 100, p_180706_3_);
    }

    @Override
    protected StructureStart getStructureStart(int par1, int par2)
    {
        GalacticraftCore.logger.debug("Generating Moon Village at x" + par1 * 16 + " z" + par2 * 16);
        return new StructureVillageStartMoon(this.world, this.rand, par1, par2, this.terrainType);
    }

    @Override
    public String getStructureName()
    {
        return "MoonVillage";
    }
}
