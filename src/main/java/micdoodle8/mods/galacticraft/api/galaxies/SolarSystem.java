/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.galaxies;

import lombok.Getter;
import micdoodle8.mods.galacticraft.annotations.ReplaceWith;
import micdoodle8.mods.galacticraft.api.vector.Vector3;

public class SolarSystem extends CelestialObject
{

    @Getter
    protected Vector3 mapPosition;
    @Getter
    protected Star mainStar;
    protected String unlocalizedGalaxyName;

    public SolarSystem(String solarSystem, String parentGalaxy)
    {
        super(CelestialType.SOLARSYSTEM, solarSystem);
        this.unlocalizedGalaxyName = parentGalaxy;
    }

    @Override
    public void setOwnerId(String ownerId)
    {
        super.setOwnerId(ownerId);
    }

    public SolarSystem setMapPosition(Vector3 mapPosition)
    {
        mapPosition.scale(500D);
        this.mapPosition = mapPosition;
        return this;
    }

    public SolarSystem setMainStar(Star star)
    {
        this.mainStar = star;
        return this;
    }

    public String getTranslatedParentGalaxyName()
    {
        return super.getTranslatedName();
    }

    public String getParentGalaxyTranslationKey()
    {
        return "galaxy." + this.unlocalizedGalaxyName;
    }

    // DEPRECATED METHODS

    @Deprecated
    @ReplaceWith("getTranslationKey()")
    public String getUnlocalizedName()
    {
        return this.getTranslationKey();
    }

    @Deprecated
    @ReplaceWith("getTranslatedName()")
    public String getLocalizedName()
    {
        return this.getTranslatedName();
    }

    @Deprecated
    @ReplaceWith("getTranslatedParentGalaxyName()")
    public String getLocalizedParentGalaxyName()
    {
        return this.getTranslatedParentGalaxyName();
    }

    @Deprecated
    @ReplaceWith("getParentGalaxyTranslationKey()")
    public String getUnlocalizedParentGalaxyName()
    {
        return "galaxy." + this.unlocalizedGalaxyName;
    }
}
