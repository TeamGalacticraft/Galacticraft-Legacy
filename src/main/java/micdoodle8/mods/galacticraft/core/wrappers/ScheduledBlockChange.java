/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.wrappers;

import lombok.Getter;
import lombok.Setter;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;

public class ScheduledBlockChange
{

    @Getter
    @Setter
    private BlockPos changePosition;
    private IBlockState change;
    @Setter
    @Getter
    private int changeUpdateFlag;

    public ScheduledBlockChange(BlockVec3 changePosition, IBlockState change)
    {
        this(changePosition.toBlockPos(), change, 3);
    }

    public ScheduledBlockChange(BlockPos pos, IBlockState change, int changeUpdateFlag)
    {
        this.changePosition = pos;
        this.change = change;
        this.changeUpdateFlag = changeUpdateFlag;
    }

    public IBlockState getChangeState()
    {
        return this.change;
    }

    public void setChangeState(IBlockState change)
    {
        this.change = change;
    }

}
