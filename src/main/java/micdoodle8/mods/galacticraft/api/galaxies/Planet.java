/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.galaxies;

import net.minecraft.world.biome.Biome.SpawnListEntry;

import lombok.Getter;

@Getter
public class Planet extends CelestialBody
{
    protected SolarSystem parentSolarSystem;

    public Planet(String planetName)
    {
        super(CelestialType.PLANET, planetName);
    }

    public Planet setParentSolarSystem(SolarSystem galaxy)
    {
        this.parentSolarSystem = galaxy;
        return this;
    }
    
    public static void addMobToSpawn(String planetName, SpawnListEntry mobData)
    {
        GalaxyRegistry.getPlanetOrMoonFromTranslationkey("planet." + planetName).addMobInfo(mobData);
    }
}
