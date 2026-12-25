/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.entities.layer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderItem;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import micdoodle8.mods.galacticraft.core.client.model.ModelEvolvedSkeletonBoss;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderEvolvedSkeletonBoss;
import micdoodle8.mods.galacticraft.core.entities.EntitySkeletonBoss;

@SideOnly(Side.CLIENT)
public class LayerHeldItemEvolvedSkeletonBoss implements LayerRenderer<EntitySkeletonBoss>
{

    private static final ModelResourceLocation[] DRAWN = {
        new ModelResourceLocation("item/bow_pulling_0", "inventory"),
        new ModelResourceLocation("item/bow_pulling_1", "inventory"),
        new ModelResourceLocation("item/bow_pulling_2", "inventory")};

    private final RenderEvolvedSkeletonBoss renderer;
    private final ItemStack bow = new ItemStack(Items.BOW);

    public LayerHeldItemEvolvedSkeletonBoss(RenderEvolvedSkeletonBoss renderer)
    {
        this.renderer = renderer;
    }

    @Override
    public void doRenderLayer(EntitySkeletonBoss entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale)
    {
        ModelEvolvedSkeletonBoss model = (ModelEvolvedSkeletonBoss) this.renderer.getMainModel();
        this.renderBow(entity, model, ageInTicks, scale, false);
        this.renderBow(entity, model, ageInTicks, scale, true);
    }

    private void renderBow(EntitySkeletonBoss entity, ModelEvolvedSkeletonBoss model, float age, float scale, boolean leftHand)
    {
        GlStateManager.pushMatrix();

        if (ModelEvolvedSkeletonBoss.holstered(entity, age))
        {
            model.postRenderHip(scale);
            GlStateManager.translate(leftHand ? 0.5F : -0.5F, 0.1F, 0.0F);
            GlStateManager.rotate(90.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.scale(0.8F, 0.8F, 0.8F);
            Minecraft.getMinecraft().getRenderItem().renderItem(this.bow, TransformType.NONE);
        } else if (entity.deathTicks < 180)
        {
            model.postRenderBow(scale, leftHand);
            GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.translate(0.0F, 0.125F, 0.0F);
            this.renderInHand(entity, ModelEvolvedSkeletonBoss.bowStage(entity, age, leftHand), leftHand);
        }

        GlStateManager.popMatrix();
    }

    @Override
    public boolean shouldCombineTextures()
    {
        return false;
    }

    private void renderInHand(EntitySkeletonBoss entity, int stage, boolean leftHand)
    {
        TransformType type = leftHand ? TransformType.THIRD_PERSON_LEFT_HAND : TransformType.THIRD_PERSON_RIGHT_HAND;
        Minecraft mc = Minecraft.getMinecraft();
        RenderItem items = mc.getRenderItem();

        if (stage < 0)
        {
            items.renderItem(this.bow, entity, type, leftHand);
            return;
        }

        mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableRescaleNormal();
        IBakedModel drawn = items.getItemModelMesher().getModelManager().getModel(DRAWN[stage]);
        items.renderItem(this.bow, ForgeHooksClient.handleCameraTransforms(drawn, type, leftHand));
        GlStateManager.disableRescaleNormal();
    }
}
