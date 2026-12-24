/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.client.render.entity;

import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.mars.client.model.ModelCreeperBoss;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityCreeperBoss;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class RenderCreeperBoss extends RenderLiving<EntityCreeperBoss>
{

    private static final ResourceLocation creeperTexture = new ResourceLocation(GalacticraftPlanets.ASSET_PREFIX, "textures/model/creeper.png");

    public RenderCreeperBoss(RenderManager renderManager)
    {
        super(renderManager, new ModelCreeperBoss(), 1.0F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityCreeperBoss entity)
    {
        return RenderCreeperBoss.creeperTexture;
    }

    @Override
    protected void preRenderCallback(EntityCreeperBoss par1EntityLiving, float par2)
    {
        GlStateManager.scale(4.0F, 4.0F, 4.0F);
        GlStateManager.rotate((float) (Math.pow(par1EntityLiving.deathTicks, 2) / 5.0F + (Math.pow(par1EntityLiving.deathTicks, 2) / 5.0F - Math.pow(par1EntityLiving.deathTicks - 1, 2) / 5.0F) * par2), 0.0F,
            1.0F, 0.0F);
    }

    @Override
    protected int getColorMultiplier(EntityCreeperBoss par1EntityLivingBase, float par2, float par3)
    {
        return super.getColorMultiplier(par1EntityLivingBase, par2, par3);
    }
}
