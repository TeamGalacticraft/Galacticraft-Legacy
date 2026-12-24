/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.recipe;

import javax.annotation.Nonnull;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.JsonUtils;

import net.minecraftforge.common.crafting.IIngredientFactory;
import net.minecraftforge.common.crafting.JsonContext;

import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;
import micdoodle8.mods.galacticraft.planets.venus.VenusItems;

import com.google.gson.JsonObject;

@SuppressWarnings("unused")
public class IngredientAdvancedMetal implements IIngredientFactory
{

    @Nonnull
    @Override
    public Ingredient parse(JsonContext context, JsonObject json)
    {
        String metal = JsonUtils.getString(json, "metal");

        switch (metal)
        {
            case "meteoric_iron_ingot":
                return Ingredient.fromStacks(new ItemStack(GCItems.itemBasicMoon, 1, 0));
            case "meteoric_iron_plate":
                return Ingredient.fromStacks(new ItemStack(GCItems.itemBasicMoon, 1, 1));
            case "desh_ingot":
                return Ingredient.fromStacks(new ItemStack(MarsItems.marsItemBasic, 1, 2));
            case "desh_plate":
                return Ingredient.fromStacks(new ItemStack(MarsItems.marsItemBasic, 1, 5));
            case "titanium_ingot":
                return Ingredient.fromStacks(new ItemStack(AsteroidsItems.basicItem, 1, 0));
            case "titanium_plate":
                return Ingredient.fromStacks(new ItemStack(AsteroidsItems.basicItem, 1, 6));
            case "lead_ingot":
                return Ingredient.fromStacks(new ItemStack(VenusItems.basicItem, 1, 1));
        }
        return Ingredient.fromItem(GCItems.infiniteBatery);
    }
}
