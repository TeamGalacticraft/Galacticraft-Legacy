/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelMeteorChunk extends ModelBase
{

    private final ModelRenderer[] boxes = new ModelRenderer[6];

    public ModelMeteorChunk()
    {
        this.textureWidth = 16;
        this.textureHeight = 16;

        this.boxes[0] = new ModelRenderer(this, 0, 0);
        this.boxes[0].addBox(0F, 0F, 0F, 1, 8, 6);
        this.boxes[0].setRotationPoint(4F, 0.0F, -5F);
        this.boxes[0].setTextureSize(16, 16);
        this.setRotation(this.boxes[0], -0F, -0F, -0F);
        this.boxes[0].mirror = false;
        this.boxes[1] = new ModelRenderer(this, 0, 0);
        this.boxes[1].addBox(0F, 0F, 0F, 5, 8, 1);
        this.boxes[1].setRotationPoint(-3F, 1.0F, -7F);
        this.boxes[1].setTextureSize(16, 16);
        this.setRotation(this.boxes[1], -0F, -0F, -0F);
        this.boxes[1].mirror = false;
        this.boxes[2] = new ModelRenderer(this, 0, 0);
        this.boxes[2].addBox(0F, 0F, 0F, 1, 8, 6);
        this.boxes[2].setRotationPoint(-6F, -1.0F, -5F);
        this.boxes[2].setTextureSize(16, 16);
        this.setRotation(this.boxes[2], -0F, -0F, -0F);
        this.boxes[2].mirror = false;
        this.boxes[3] = new ModelRenderer(this, 0, 0);
        this.boxes[3].addBox(0F, 0F, 0F, 6, 1, 5);
        this.boxes[3].setRotationPoint(-3F, -3.0F, -4F);
        this.boxes[3].setTextureSize(16, 16);
        this.setRotation(this.boxes[3], -0F, -0F, -0F);
        this.boxes[3].mirror = false;
        this.boxes[4] = new ModelRenderer(this, 0, 0);
        this.boxes[4].addBox(0F, 0F, 0F, 5, 8, 1);
        this.boxes[4].setRotationPoint(-3F, 0.0F, 3F);
        this.boxes[4].setTextureSize(16, 16);
        this.setRotation(this.boxes[4], -0F, -0F, -0F);
        this.boxes[4].mirror = false;
        this.boxes[5] = new ModelRenderer(this, 0, 0);
        this.boxes[5].addBox(0F, 0F, 0F, 9, 12, 9);
        this.boxes[5].setRotationPoint(-5F, -2.0F, -6F);
        this.boxes[5].setTextureSize(16, 16);
        this.setRotation(this.boxes[5], -0F, -0F, -0F);
        this.boxes[5].mirror = false;
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5)
    {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5, entity);

        for (ModelRenderer mr : this.boxes)
        {
            mr.render(f5);
        }
    }

    private void setRotation(ModelRenderer model, float x, float y, float z)
    {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }
}
