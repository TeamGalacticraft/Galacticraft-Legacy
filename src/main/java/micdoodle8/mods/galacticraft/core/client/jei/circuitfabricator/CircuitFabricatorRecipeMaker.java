/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.jei.circuitfabricator;

import java.util.ArrayList;
import java.util.List;

import mezz.jei.api.ingredients.IIngredientRegistry;
import micdoodle8.mods.galacticraft.api.recipe.CircuitFabricatorRecipes;

public class CircuitFabricatorRecipeMaker
{
    public static List<CircuitFabricatorRecipeWrapper> getRecipesList(IIngredientRegistry ingredientRegistry)
    {
        List<CircuitFabricatorRecipeWrapper> recipes = new ArrayList<>();

        int count = 0;
        for (List<Object> entry : CircuitFabricatorRecipes.getRecipes())
        {
            CircuitFabricatorRecipeWrapper wrapper = new CircuitFabricatorRecipeWrapper(entry, CircuitFabricatorRecipes.getOutput(count), ingredientRegistry);
            recipes.add(wrapper);
            count++;
        }

        return recipes;
    }
}
