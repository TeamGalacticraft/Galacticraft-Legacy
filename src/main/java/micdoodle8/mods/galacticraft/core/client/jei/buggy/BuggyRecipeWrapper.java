/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.jei.buggy;

import com.google.common.collect.Lists;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IIngredientType;
import mezz.jei.api.recipe.IRecipeWrapper;
import micdoodle8.mods.galacticraft.api.recipe.INasaWorkbenchRecipe;
import net.minecraft.item.ItemStack;

public class BuggyRecipeWrapper implements IRecipeWrapper
{
	private final INasaWorkbenchRecipe recipe;
	private final IIngredientType<ItemStack> stackIngredient;

	public BuggyRecipeWrapper(INasaWorkbenchRecipe recipe, IIngredientType<ItemStack> stackIngredient)
	{
		this.recipe = recipe;
		this.stackIngredient = stackIngredient;
	}

	@Override
	public void getIngredients(IIngredients ingredients)
	{
		ingredients.setInputs(this.stackIngredient, Lists.newArrayList(this.recipe.getRecipeInput().values()));
		ingredients.setOutput(this.stackIngredient, this.recipe.getRecipeOutput());
	}
}
