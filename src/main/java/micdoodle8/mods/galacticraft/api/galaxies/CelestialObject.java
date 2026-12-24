/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.galaxies;

import java.util.function.Predicate;

//import lombok.Setter;
import net.minecraft.util.text.translation.I18n;

import lombok.Getter;
import lombok.Setter;

public abstract class CelestialObject implements ICelestial
{

    protected final String bodyName;
    @Setter
    private CelestialType type;
    @Getter
    @Setter
    public String ownerId;

    public CelestialObject(CelestialType type, String bodyName)
    {
        this(bodyName);
        this.type = type;
    }

    public CelestialObject(String bodyName)
    {
        this.bodyName = bodyName;
    }

    @Override
    public String getName()
    {
        return this.bodyName;
    }

    public String getTranslationKey()
    {
        return this.getCelestialType().toString() + "." + this.bodyName;
    }

    @Override
    public CelestialType getCelestialType()
    {
        return this.type;
    }

    public String getTranslatedName()
    {
        return I18n.translateToLocal(this.getTranslationKey());
    }

    public boolean isEqualTo(CelestialType celestialType, String name)
    {
        return this.type.equals(celestialType) && this.bodyName.equalsIgnoreCase(name);
    }

    public static Predicate<CelestialObject> filter(String modId)
    {
        return celestialObject -> celestialObject.getOwnerId().equals(modId);
    }
}
