/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.galaxies;

import lombok.Getter;

@Getter
public class Star extends CelestialBody
{
    protected SolarSystem parentSolarSystem;

    public Star(String planetName)
    {
        super(CelestialType.STAR, planetName);
    }

    public Star setParentSolarSystem(SolarSystem galaxy)
    {
        this.parentSolarSystem = galaxy;
        return this;
    }
}
