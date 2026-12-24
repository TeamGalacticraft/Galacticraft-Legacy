/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.world.gen.dungeon;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;

public class DungeonStartVenus extends EntranceCraterVenus
{
    public List<StructureComponent> attachedComponents = new ArrayList<>();
    public List<StructureBoundingBox> componentBounds = new ArrayList<>();

    public DungeonStartVenus()
    {
    }

    public DungeonStartVenus(World world, DungeonConfigurationVenus configuration, Random rand, int blockPosX, int blockPosZ)
    {
        super(configuration, rand, blockPosX, blockPosZ);
    }

    @Override
    public void buildComponent(StructureComponent componentIn, List<StructureComponent> listIn, Random rand)
    {
        boolean validAttempt = false;
        final int maxAttempts = 10;
        int attempts = 0;
        while (!validAttempt && attempts < maxAttempts)
        {
            this.attachedComponents.clear();
            this.componentBounds.clear();
            this.componentBounds.add(this.boundingBox);
            listIn.clear();
            listIn.add(this);
            PieceVenus next = this.getNextPiece(this, rand);
            while (next != null)
            {
                listIn.add(next);
                this.attachedComponents.add(next);
                this.componentBounds.add(next.getBoundingBox());

                next = next.getNextPiece(this, rand);
            }
            if (this.attachedComponents.size() >= 3 && this.attachedComponents.get(this.attachedComponents.size() - 1) instanceof RoomTreasureVenus
                && this.attachedComponents.get(this.attachedComponents.size() - 3) instanceof RoomBossVenus)
            {
                validAttempt = true;
            }
            attempts++;
        }

        GalacticraftPlanets.logger.debug("Dungeon generation took " + attempts + " attempt(s)");

        if (!validAttempt)
        {
            int xPos = this.boundingBox.minX + (this.boundingBox.maxX - this.boundingBox.minX) / 2;
            int zPos = this.boundingBox.minZ + (this.boundingBox.maxZ - this.boundingBox.minZ) / 2;
            System.err.println("Could not find valid venus dungeon layout! This is a bug, please report it, including your world seed (/seed) and dungeon location (" + xPos + ", " + zPos + ")");
        }
    }

    public boolean checkIntersection(int blockX, int blockZ, int sizeX, int sizeZ)
    {
        return this.checkIntersection(new StructureBoundingBox(blockX, blockZ, blockX + sizeX, blockZ + sizeZ));
    }

    public boolean checkIntersection(StructureBoundingBox bounds)
    {
        for (int i = 0; i < this.componentBounds.size() - 1; ++i)
        {
            StructureBoundingBox boundingBox = this.componentBounds.get(i);
            if (boundingBox.intersectsWith(bounds))
            {
                return true;
            }
        }

        return false;
    }
}
