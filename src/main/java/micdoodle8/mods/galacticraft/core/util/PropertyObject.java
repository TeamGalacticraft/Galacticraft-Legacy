/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import java.util.Objects;

import com.google.common.base.Function;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;

import net.minecraftforge.common.property.IUnlistedProperty;

/**
 * This class was originally created by <williewillus> as
 * part of the Botania mod API. Original source:
 * <a href="https://raw.githubusercontent.com/williewillus/Botania/MC18/src/main/java/vazkii/botania/api/state/PropertyObject.java">...</a>
 * <p>
 * Use in Galacticraft is permitted under the Botania License:
 * <a href="http://botaniamod.net/license.php">...</a>
 */
public class PropertyObject<T> implements IUnlistedProperty<T>
{
    private final String name;
    private final Class<T> clazz;
    private final Predicate<T> validator;
    private final Function<T, String> stringFunction;

    public PropertyObject(String name, Class<T> clazz, Predicate<T> validator, Function<T, String> stringFunction)
    {
        this.name = name;
        this.clazz = clazz;
        this.validator = validator;
        this.stringFunction = stringFunction;
    }

    public PropertyObject(String name, Class<T> clazz)
    {
        this(name, clazz, Predicates.alwaysTrue(), Objects::toString);
    }

    @Override
    public String getName()
    {
        return this.name;
    }

    @Override
    public boolean isValid(T value)
    {
        return this.validator.apply(value);
    }

    @Override
    public Class<T> getType()
    {
        return this.clazz;
    }

    @Override
    public String valueToString(T value)
    {
        return this.stringFunction.apply(value);
    }
}
