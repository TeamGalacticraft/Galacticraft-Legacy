/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.jei;

import java.util.Arrays;
import java.util.List;
import javax.annotation.Nonnull;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IIngredientType;
import mezz.jei.api.recipe.wrapper.IShapedCraftingRecipeWrapper;
import micdoodle8.mods.galacticraft.core.recipe.ShapedRecipeNBT;
import net.minecraft.item.ItemStack;

public class NBTSensitiveShapedRecipeWrapper implements IShapedCraftingRecipeWrapper
{
    @Nonnull private final ShapedRecipeNBT recipe;
	private final IIngredientType<ItemStack> stackIngredient;

    public NBTSensitiveShapedRecipeWrapper(@Nonnull ShapedRecipeNBT recipe, IIngredientType<ItemStack> stackIngredient)
    {
        this.recipe = recipe;
		this.stackIngredient = stackIngredient;
    }

    @Override
    public void getIngredients(IIngredients ingredients)
	{
		List<ItemStack> recipeItems = Arrays.asList(this.recipe.recipeItems);
		ItemStack recipeOutput = this.recipe.getRecipeOutput();
		ingredients.setInputs(this.stackIngredient, recipeItems);

		if (recipeOutput != null)
		{
			ingredients.setOutput(this.stackIngredient, recipeOutput);
		}
	}

    @Override
    public int getWidth()
    {
        return 3;
    }

    @Override
    public int getHeight()
    {
        return 3;
    }
}
