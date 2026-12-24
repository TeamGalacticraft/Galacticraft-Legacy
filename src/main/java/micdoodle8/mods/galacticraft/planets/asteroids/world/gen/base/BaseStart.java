/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.world.gen.base;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;

public class BaseStart extends BaseDeck
{
    public List<StructureComponent> attachedComponents = new ArrayList<>();
    public List<StructureBoundingBox> componentBounds = new ArrayList<>();

    public BaseStart()
    {
    }

    public BaseStart(BaseConfiguration configuration, Random rand, int blockPosX, int blockPosZ, EnumFacing direction)
    {
        super(configuration, rand, blockPosX, configuration.getYPosition(), blockPosZ, 1, direction);
    }

    @Override
    public void buildComponent(StructureComponent componentIn, List<StructureComponent> listIn, Random rand)
    {
        this.attachedComponents.clear();
        this.componentBounds.clear();
        this.componentBounds.add(this.boundingBox);
        listIn.clear();
        listIn.add(this);
        List<Piece> rooms = this.getRooms(0);
        for (Piece next : rooms)
        {
            listIn.add(next);
            this.attachedComponents.add(next);
            this.componentBounds.add(next.getBoundingBox());
        }

        // TODO applyAsteroidDamage();

        super.buildComponent(componentIn, listIn, rand);
    }
}
