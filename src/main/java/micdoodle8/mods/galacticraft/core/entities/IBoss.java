/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities;

import net.minecraft.entity.Entity;

import micdoodle8.mods.galacticraft.core.tile.TileEntityDungeonSpawner;

public interface IBoss<E extends Entity>
{
    void onBossSpawned(TileEntityDungeonSpawner<E> spawner);
}
