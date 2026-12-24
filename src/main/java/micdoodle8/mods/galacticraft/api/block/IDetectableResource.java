/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.block;

import net.minecraft.block.state.IBlockState;

/**
 * Implement this interface to let Sensor Goggles see your block.
 */
public interface IDetectableResource
{

    /**
     * @return boolean of block states that are considered valueable.
     */
    boolean isValueable(IBlockState blockState);
}
