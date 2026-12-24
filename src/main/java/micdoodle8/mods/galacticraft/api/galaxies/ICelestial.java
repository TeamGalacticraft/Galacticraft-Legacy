/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.galaxies;

public interface ICelestial
{

    String getName();

    CelestialType getCelestialType();

    void setOwnerId(String ownerId);
}
