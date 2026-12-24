/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.entity;

/**
 * Implement into entities that are living, but can breathe without oxygen
 */
public interface IEntityBreathable
{

    /**
     * Whether this entity can currently breathe without oxygen in its vicinity
     */
    boolean canBreath();
}
