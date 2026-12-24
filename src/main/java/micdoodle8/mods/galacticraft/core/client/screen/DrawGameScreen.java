/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.screen;

import lombok.Getter;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.client.IScreenManager;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.MapUtil;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.WorldProvider;

public class DrawGameScreen implements IScreenManager
{
    private float tickDrawn = -1F;
    public boolean initialise = true;
    public boolean initialiseLast;
    private boolean readyToInitialise;
    private int tileCount;
    private int callCount;
    private int tickMapDone = -1;

    @Getter
    private final float scaleX;
    @Getter
    private final float scaleZ;

    public TileEntity driver;
    public Class<?> telemetryLastClass;
    public String telemetryLastName;
    public Entity telemetryLastEntity;
    public Render<?> telemetryLastRender;
    public static DynamicTexture reusableMap; // This will be set up in
                                              // MapUtil.resetClientBody()
    public int[] localMap;
    public boolean mapDone;
    public boolean mapFirstTick;

    public DrawGameScreen(float scaleXparam, float scaleZparam, TileEntity te)
    {
        this.scaleX = scaleXparam;
        this.scaleZ = scaleZparam;
        this.driver = te;
        this.mapFirstTick = true;
    }

    public boolean check(float scaleXparam, float scaleZparam)
    {
        if (this.mapDone)
        {
            return this.scaleX == scaleXparam && this.scaleZ == scaleZparam;
        }

        return false;
    }

    private void makeMap()
    {
        if (this.mapDone || reusableMap == null || GCCoreUtil.getDimensionID(this.driver.getWorld()) != 0)
        {
            return;
        }
        this.localMap = new int[MapUtil.SIZE_STD2 * MapUtil.SIZE_STD2];
        boolean result = MapUtil.getMap(this.localMap, this.driver.getWorld(), this.driver.getPos());
        if (result)
        {
            TextureUtil.uploadTexture(reusableMap.getGlTextureId(), this.localMap, MapUtil.SIZE_STD2, MapUtil.SIZE_STD2);
            this.mapDone = true;
        }
    }

    public void drawScreen(int type, float ticks, boolean cornerBlock)
    {
        if (type >= GalacticraftRegistry.getMaxScreenTypes())
        {
            GalacticraftCore.logger.error("Wrong gamescreen type detected - this is a bug." + type);
            return;
        }

        if (cornerBlock)
        {
            if ((this.mapFirstTick || (int) ticks % 99 == 0) && !this.mapDone)
            {
                if (this.tickMapDone != (int) ticks)
                {
                    this.tickMapDone = (int) ticks;
                    this.makeMap();
                    this.mapFirstTick = false;
                }
            }
            this.doDraw(type, ticks);
            this.initialise = true;
            this.initialiseLast = false;
            return;
        }

        // Performance code: if type > 1 then we only want
        // to draw the screen once per tick, for multi-screens

        // Spend the first tick just initializing the counter
        if (this.initialise)
        {
            if (!this.initialiseLast)
            {
                this.tickDrawn = ticks;
                this.readyToInitialise = false;
                this.initialiseLast = true;
                return;
            }

            if (!this.readyToInitialise)
            {
                if (ticks == this.tickDrawn)
                {
                    return;
                }
            }

            if (!this.readyToInitialise)
            {
                this.readyToInitialise = true;
                this.tickDrawn = ticks;
                this.tileCount = 1;
                return;
            } else if (ticks == this.tickDrawn)
            {
                this.tileCount++;
                return;
            } else
            {
                // Start normal operations
                this.initialise = false;
                this.initialiseLast = false;
                this.readyToInitialise = false;
            }
        }

        if (++this.callCount < this.tileCount)
        {
            // Normal situation, everything OK
            if (this.callCount == 1 || this.tickDrawn == ticks)
            {
                this.tickDrawn = ticks;
                return;
            } else
            // The callCount last tick was less than the tileCount, reinitialize
            {
                this.initialise = true;
                // but draw this tick [probably a tileEntity moved out of the
                // frustum]
            }
        }

        if (this.callCount == this.tileCount)
        {
            this.callCount = 0;
            // Again if this is not the tickDrawn then something is wrong, reinitialize
            if (this.tileCount > 1 && ticks != this.tickDrawn)
            {
                this.initialise = true;
            }
        }

        this.tickDrawn = ticks;

        this.doDraw(type, ticks);
    }

    private void doDraw(int type, float ticks)
    {
        float lightMapSaveX = OpenGlHelper.lastBrightnessX;
        float lightMapSaveY = OpenGlHelper.lastBrightnessY;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);

        if (type > 0)
        {
            GlStateManager.disableLighting();
        }

        GalacticraftRegistry.getGameScreen(type).render(type, ticks, this.scaleX, this.scaleZ, this);

        if (type > 0)
        {
            GlStateManager.enableLighting();
        }

        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightMapSaveX, lightMapSaveY);
    }

    @Override
    public WorldProvider getWorldProvider()
    {
        if (this.driver != null)
        {
            return this.driver.getWorld().provider;
        }

        return null;
    }
}
