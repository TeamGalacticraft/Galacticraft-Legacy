/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.client.render.entity;

import micdoodle8.mods.galacticraft.core.client.gui.overlay.OverlaySensorGlasses;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.mars.client.model.ModelSlimeling;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntitySlimeling;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderSlimeling extends RenderLiving<EntitySlimeling>
{

    private static final ResourceLocation landerTexture = new ResourceLocation(GalacticraftPlanets.ASSET_PREFIX, "textures/model/slimeling/green.png");
    private boolean texSwitch;

    public RenderSlimeling(RenderManager renderManager)
    {
        super(renderManager, new ModelSlimeling(16), 0.5F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntitySlimeling par1EntityArrow)
    {
        return this.texSwitch ? OverlaySensorGlasses.altTexture : RenderSlimeling.landerTexture;
    }

    @Override
    protected void preRenderCallback(EntitySlimeling slimeling, float par2)
    {
        super.preRenderCallback(slimeling, par2);

        GlStateManager.rotate(180.0F, 0F, 1F, 0F);

        GlStateManager.color(slimeling.getColorRed(), slimeling.getColorGreen(), slimeling.getColorBlue());
        GlStateManager.scale(slimeling.getScale(), slimeling.getScale(), slimeling.getScale());
        GlStateManager.translate(0.0F, 1.10F, 0.0F);
        if (this.texSwitch)
        {
            OverlaySensorGlasses.preRenderMobs();
        }
    }

    @Override
    public void doRender(EntitySlimeling entity, double par2, double par4, double par6, float par8, float par9)
    {
        super.doRender(entity, par2, par4, par6, par8, par9);
        if (OverlaySensorGlasses.overrideMobTexture())
        {
            this.texSwitch = true;
            super.doRender(entity, par2, par4, par6, par8, par9);
            this.texSwitch = false;
            OverlaySensorGlasses.postRenderMobs();
        }
    }

    @Override
    protected void renderLayers(EntitySlimeling slimeling, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale)
    {
        super.renderLayers(slimeling, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch, scale);

        // After rendering the slimeling, reset the color tint to none
        GlStateManager.color(1F, 1F, 1F);
    }
}
