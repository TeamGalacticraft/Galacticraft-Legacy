/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.jei.refinery;

import java.util.ArrayList;
import java.util.List;

import mezz.jei.api.recipe.IIngredientType;
import micdoodle8.mods.galacticraft.core.GCItems;
import net.minecraft.item.ItemStack;

public class RefineryRecipeMaker
{

    public static List<RefineryRecipeWrapper> getRecipesList(IIngredientType<ItemStack> stackIngredient)
    {
        List<RefineryRecipeWrapper> recipes = new ArrayList<>();

        recipes.add(new RefineryRecipeWrapper(stackIngredient, new ItemStack(GCItems.oilCanister, 1, 1), new ItemStack(GCItems.fuelCanister, 1, 1)));
        recipes.add(new RefineryRecipeWrapper(stackIngredient, new ItemStack(GCItems.bucketOil), new ItemStack(GCItems.fuelCanister, 1, 1)));
        recipes.add(new RefineryRecipeWrapper(stackIngredient, new ItemStack(GCItems.oilCanister, 1, 1), new ItemStack(GCItems.bucketFuel)));
        recipes.add(new RefineryRecipeWrapper(stackIngredient, new ItemStack(GCItems.bucketOil), new ItemStack(GCItems.bucketFuel)));

        return recipes;
    }
}
