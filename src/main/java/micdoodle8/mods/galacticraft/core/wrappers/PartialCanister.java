/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.wrappers;

import net.minecraft.item.Item;

import lombok.Getter;

/**
 * Used to register canisters with partially filled textures
 */
@Getter
public class PartialCanister
{

    private final Item item;
    private final String modID;
    private final String baseName;
    private final int textureCount;

    public PartialCanister(Item item, String modID, String baseName, int textureCount)
    {
        this.item = item;
        this.modID = modID;
        this.baseName = baseName;
        this.textureCount = textureCount;
    }

}
