/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.jei.circuitfabricator;

import java.util.List;

import mezz.jei.api.ingredients.IIngredientRegistry;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.item.ItemStack;

import javax.annotation.Nonnull;

public class CircuitFabricatorRecipeWrapper implements IRecipeWrapper
{
	private final List<Object> input;
	private final ItemStack output;
	private final IIngredientRegistry ingredientRegistry;

	public CircuitFabricatorRecipeWrapper(@Nonnull List<Object> objects, @Nonnull ItemStack output, IIngredientRegistry ingredientRegistry)
	{
		this.input = objects;
		this.output = output;
		this.ingredientRegistry = ingredientRegistry;
	}

	@Override
	public void getIngredients(IIngredients ingredients)
	{
		ingredients.setInputs(this.ingredientRegistry.getIngredientType(ItemStack.class), this.input);
		ingredients.setOutput(this.ingredientRegistry.getIngredientType(ItemStack.class), this.output);
	}

	@SuppressWarnings("unchecked")
	@Override
	public boolean equals(Object o)
	{
		if (o instanceof CircuitFabricatorRecipeWrapper)
		{
			CircuitFabricatorRecipeWrapper match = (CircuitFabricatorRecipeWrapper) o;
			if (!ItemStack.areItemStacksEqual(match.output, this.output))
			{
				return false;
			}
			for (int i = 0; i < this.input.size(); i++)
			{
				Object a = this.input.get(i);
				Object b = match.input.get(i);
				if (a == null && b == null)
				{
					continue;
				}

				if (a instanceof ItemStack)
				{
					if (!(b instanceof ItemStack))
					{
						return false;
					}
					if (!ItemStack.areItemStacksEqual((ItemStack) a, (ItemStack) b))
					{
						return false;
					}
				}
				else if (a instanceof List<?>)
				{
					if (!(b instanceof List<?>))
					{
						return false;
					}
					List<ItemStack> aa = ((List<ItemStack>) a);
					List<ItemStack> bb = ((List<ItemStack>) b);
					if (aa.size() != bb.size())
					{
						return false;
					}
					for (int j = 0; j < aa.size(); j++)
					{
						ItemStack c = aa.get(j);
						ItemStack d = bb.get(j);
						if (!ItemStack.areItemStacksEqual(c, d))
						{
							return false;
						}
					}
				}
			}
			return true;
		}
		return false;
	}
}
