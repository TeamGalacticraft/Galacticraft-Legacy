/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.container;

import net.minecraft.inventory.Container;
import net.minecraft.util.math.BlockPos;

import lombok.Getter;

@Getter
public abstract class GuiPositionedContainer extends GuiContainerGC
{
    private final int x;
    private final int y;
    private final int z;

    public GuiPositionedContainer(Container container, BlockPos pos)
    {
        super(container);
        this.x = pos.getX();
        this.y = pos.getY();
        this.z = pos.getZ();
    }
}
