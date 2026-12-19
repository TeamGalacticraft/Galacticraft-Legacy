/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.jei.refinery;

import javax.annotation.Nonnull;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IIngredientType;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.item.ItemStack;

public class RefineryRecipeWrapper implements IRecipeWrapper
{
    @Nonnull private final ItemStack input;
    @Nonnull private final ItemStack output;
	private final IIngredientType<ItemStack> stackIngredient;

    public RefineryRecipeWrapper(IIngredientType<ItemStack> stackIngredient, @Nonnull ItemStack input, @Nonnull ItemStack output)
    {
		this.stackIngredient = stackIngredient;
		this.input = input;
		this.output = output;
    }

    @Override
    public void getIngredients(IIngredients ingredients)
    {
        ingredients.setInput(this.stackIngredient, this.input);
        ingredients.setOutput(this.stackIngredient, this.output);
    }
}
