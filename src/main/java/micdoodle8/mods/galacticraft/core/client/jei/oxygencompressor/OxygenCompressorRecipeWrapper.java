/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.jei.oxygencompressor;

import javax.annotation.Nonnull;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IIngredientType;
import mezz.jei.api.recipe.wrapper.ICraftingRecipeWrapper;
import net.minecraft.item.ItemStack;

public class OxygenCompressorRecipeWrapper implements ICraftingRecipeWrapper
{
    @Nonnull private final ItemStack output;
	private final IIngredientType<ItemStack> stackIngredient;

    public OxygenCompressorRecipeWrapper(@Nonnull ItemStack output, IIngredientType<ItemStack> stackIngredient)
    {
        this.output = output;
		this.stackIngredient = stackIngredient;
    }

    @Override
    public void getIngredients(IIngredients ingredients)
    {
        ingredients.setOutput(this.stackIngredient, this.output);
    }
}
