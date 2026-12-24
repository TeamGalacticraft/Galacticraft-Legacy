/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.jei.ingotcompressor;

import java.awt.Color;
import java.util.List;
import javax.annotation.Nonnull;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IIngredientType;
import mezz.jei.api.recipe.IRecipeWrapper;
import mezz.jei.api.recipe.IStackHelper;
import micdoodle8.mods.galacticraft.api.recipe.ShapelessOreRecipeGC;
import micdoodle8.mods.galacticraft.core.client.jei.GalacticraftJEI;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;

public class IngotCompressorShapelessRecipeWrapper implements IRecipeWrapper
{
    @Nonnull private final ShapelessOreRecipeGC recipe;
    private final IStackHelper stackHelper;
	private final IIngredientType<ItemStack> stackIngredient;

    public IngotCompressorShapelessRecipeWrapper(IStackHelper stackhelper, @Nonnull ShapelessOreRecipeGC recipe, IIngredientType<ItemStack> stackIngredient)
    {
        this.recipe = recipe;
        this.stackHelper = stackhelper;
		this.stackIngredient = stackIngredient;
    }

    @Override
    public void getIngredients(IIngredients ingredients)
    {
        List<List<ItemStack>> inputs = this.stackHelper.expandRecipeItemStackInputs(this.recipe.getInput());
        ingredients.setInputLists(this.stackIngredient, inputs);
        ingredients.setOutput(this.stackIngredient, this.recipe.getRecipeOutput());
    }

    @Override
    public void drawInfo(Minecraft mc, int recipeWidth, int recipeHeight, int mouseX, int mouseY)
    {
        if (GalacticraftJEI.HIDDEN_WRAPPERS.contains(this))
        {
            FontRenderer fontRendererObj = mc.fontRenderer;
            String experienceString = "Asteroids Challenge";
            GCCoreUtil.drawStringCentered(experienceString, 69, 8, Color.gray.getRGB(), fontRendererObj);
            experienceString = "game mode only!";
            GCCoreUtil.drawStringCentered(experienceString, 69, 20, Color.gray.getRGB(), fontRendererObj);
            return;
        }
        FurnaceRecipes furnaceRecipes = FurnaceRecipes.instance();
        float experience = furnaceRecipes.getSmeltingExperience(this.recipe.getRecipeOutput());

        if (experience > 0)
        {
            String experienceString = GCCoreUtil.translateWithFormat("gui.jei.category.smelting.experience", experience);
            FontRenderer fontRendererObj = mc.fontRenderer;
            int stringWidth = fontRendererObj.getStringWidth(experienceString);
            fontRendererObj.drawString(experienceString, recipeWidth - stringWidth, 8, Color.gray.getRGB());
        }
    }

    public boolean matches(@Nonnull ShapelessOreRecipeGC test)
    {
        return this.recipe == test;
    }
}
