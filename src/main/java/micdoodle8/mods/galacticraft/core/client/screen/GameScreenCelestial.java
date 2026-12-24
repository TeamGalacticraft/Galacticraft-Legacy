/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.screen;

import java.nio.DoubleBuffer;
import micdoodle8.mods.galacticraft.api.client.IGameScreen;
import micdoodle8.mods.galacticraft.api.client.IScreenManager;
import micdoodle8.mods.galacticraft.api.event.client.CelestialBodyRenderEvent;
import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.galaxies.Moon;
import micdoodle8.mods.galacticraft.api.galaxies.Planet;
import micdoodle8.mods.galacticraft.api.galaxies.Satellite;
import micdoodle8.mods.galacticraft.api.galaxies.SolarSystem;
import micdoodle8.mods.galacticraft.api.galaxies.Star;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.client.render.RenderPlanet;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldProvider;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.FMLClientHandler;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Vector3f;

public class GameScreenCelestial implements IGameScreen
{

    private TextureManager renderEngine;

    private float frameA;
    private float frameBx;
    private float frameBy;
    private float centreX;
    private float centreY;
    private float scale;

    private final int lineSegments = 90;
    private final float cos = MathHelper.cos(Constants.twoPI / this.lineSegments);
    private final float sin = MathHelper.sin(Constants.twoPI / this.lineSegments);

    private DoubleBuffer planes;

    public GameScreenCelestial()
    {
        if (GCCoreUtil.getEffectiveSide().isClient())
        {
            this.renderEngine = FMLClientHandler.instance().getClient().renderEngine;
            this.planes = BufferUtils.createDoubleBuffer(4 * Double.SIZE);
        }
    }

    @Override
    public void setFrameSize(float frameSize)
    {
        this.frameA = frameSize;
    }

    @Override
    public void render(int type, float ticks, float scaleX, float scaleY, IScreenManager scr)
    {
        this.centreX = scaleX / 2;
        this.centreY = scaleY / 2;
        this.frameBx = scaleX - this.frameA;
        this.frameBy = scaleY - this.frameA;
        this.scale = Math.max(scaleX, scaleY) - 0.2F;

        this.drawBlackBackground(0.0F);

        this.planeEquation(this.frameA, this.frameA, 0, this.frameA, this.frameBy, 0, this.frameA, this.frameBy, 1);
        GL11.glClipPlane(GL11.GL_CLIP_PLANE0, this.planes);
        GL11.glEnable(GL11.GL_CLIP_PLANE0);
        this.planeEquation(this.frameBx, this.frameBy, 0, this.frameBx, this.frameA, 0, this.frameBx, this.frameA, 1);
        GL11.glClipPlane(GL11.GL_CLIP_PLANE1, this.planes);
        GL11.glEnable(GL11.GL_CLIP_PLANE1);
        this.planeEquation(this.frameA, this.frameBy, 0, this.frameBx, this.frameBy, 0, this.frameBx, this.frameBy, 1);
        GL11.glClipPlane(GL11.GL_CLIP_PLANE2, this.planes);
        GL11.glEnable(GL11.GL_CLIP_PLANE2);
        this.planeEquation(this.frameBx, this.frameA, 0, this.frameA, this.frameA, 0, this.frameA, this.frameA, 1);
        GL11.glClipPlane(GL11.GL_CLIP_PLANE3, this.planes);
        GL11.glEnable(GL11.GL_CLIP_PLANE3);

        switch (type)
        {
            case 2:
                WorldProvider wp = scr.getWorldProvider();
                CelestialBody body = null;
                if (wp instanceof IGalacticraftWorldProvider)
                {
                    body = ((IGalacticraftWorldProvider) wp).getCelestialBody();
                }
                if (body == null)
                {
                    body = GalacticraftCore.planetOverworld;
                }
                this.drawCelestialBodies(body, ticks);
                break;
            case 3:
                this.drawCelestialBodiesZ(GalacticraftCore.planetOverworld, ticks);
                break;
            case 4:
                this.drawPlanetsTest(ticks);
                break;
        }

        GL11.glDisable(GL11.GL_CLIP_PLANE3);
        GL11.glDisable(GL11.GL_CLIP_PLANE2);
        GL11.glDisable(GL11.GL_CLIP_PLANE1);
        GL11.glDisable(GL11.GL_CLIP_PLANE0);
    }

    private void drawBlackBackground(float greyLevel)
    {
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableTexture2D();
        final Tessellator tess = Tessellator.getInstance();
        BufferBuilder worldRenderer = tess.getBuffer();
        GlStateManager.color(greyLevel, greyLevel, greyLevel, 1.0F);
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);

        worldRenderer.pos(this.frameA, this.frameBy, 0.005F).endVertex();
        worldRenderer.pos(this.frameBx, this.frameBy, 0.005F).endVertex();
        worldRenderer.pos(this.frameBx, this.frameA, 0.005F).endVertex();
        worldRenderer.pos(this.frameA, this.frameA, 0.005F).endVertex();
        tess.draw();

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableTexture2D();
    }

    private void drawCelestialBodies(CelestialBody body, float ticks)
    {
        Star star;
        SolarSystem solarSystem = null;
        if (body instanceof Planet)
        {
            solarSystem = ((Planet) body).getParentSolarSystem();
        } else if (body instanceof Moon)
        {
            solarSystem = ((Moon) body).getParentPlanet().getParentSolarSystem();
        } else if (body instanceof Satellite)
        {
            solarSystem = ((Satellite) body).getParentPlanet().getParentSolarSystem();
        }

        if (solarSystem == null)
        {
            solarSystem = GalacticraftCore.solarSystemSol;
        }
        star = solarSystem.getMainStar();

        if (star != null && star.getBodyIcon() != null)
        {
            this.drawCelestialBody(star, 0F, 0F, 6F);
        }

        String mainSolarSystem = solarSystem.getTranslationKey();
        for (Planet planet : GalaxyRegistry.getRegisteredPlanets().values())
        {
            if (planet.getParentSolarSystem() != null && planet.getBodyIcon() != null)
            {
                if (planet.getParentSolarSystem().getTranslationKey().equalsIgnoreCase(mainSolarSystem))
                {
                    Vector3f pos = this.getCelestialBodyPosition(planet, ticks);
                    this.drawCircle(planet);
                    this.drawCelestialBody(planet, pos.x, pos.y, planet.getRelativeDistanceFromCenter().unScaledDistance < 1.5F ? 2F : 2.8F);
                }
            }
        }
    }

    private void drawCelestialBodiesZ(CelestialBody planet, float ticks)
    {
        this.drawCelestialBody(planet, 0F, 0F, 11F);

        for (Moon moon : GalaxyRegistry.getRegisteredMoons().values())
        {
            if (moon.getParentPlanet() == planet && moon.getBodyIcon() != null)
            {
                Vector3f pos = this.getCelestialBodyPosition(moon, ticks);
                this.drawCircle(moon);
                this.drawCelestialBody(moon, pos.x, pos.y, 4F);
            }
        }

        for (Satellite satellite : GalaxyRegistry.getRegisteredSatellites().values())
        {
            if (satellite.getParentPlanet() == planet)
            {
                Vector3f pos = this.getCelestialBodyPosition(satellite, ticks);
                this.drawCircle(satellite);
                this.drawCelestialBody(satellite, pos.x, pos.y, 3F);
            }
        }
    }

    private void drawTexturedRectCBody(float x, float y, float width, float height)
    {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder worldRenderer = tessellator.getBuffer();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(x, y + height, 0F).tex(0D, 1.0).endVertex();
        worldRenderer.pos(x + width, y + height, 0F).tex(1.0, 1.0).endVertex();
        worldRenderer.pos(x + width, y, 0F).tex(1.0, 0D).endVertex();
        worldRenderer.pos(x, y, 0F).tex(0D, 0D).endVertex();
        tessellator.draw();
    }

    private void drawCelestialBody(CelestialBody planet, float xPos, float yPos, float relSize)
    {
        if (xPos + this.centreX > this.frameBx || xPos + this.centreX < this.frameA)
        {
            return;
        }
        if (yPos + this.centreY > this.frameBy || yPos + this.centreY < this.frameA)
        {
            return;
        }

        GlStateManager.pushMatrix();
        GlStateManager.translate(xPos + this.centreX, yPos + this.centreY, 0F);

        float alpha = 1.0F;

        CelestialBodyRenderEvent.Pre preEvent = new CelestialBodyRenderEvent.Pre(planet, planet.getBodyIcon(), 12);
        MinecraftForge.EVENT_BUS.post(preEvent);

        GlStateManager.color(1, 1, 1, alpha);
        if (preEvent.celestialBodyTexture != null)
        {
            this.renderEngine.bindTexture(preEvent.celestialBodyTexture);
        }

        if (!preEvent.isCanceled())
        {
            float size = relSize / 70 * this.scale;
            this.drawTexturedRectCBody(-size / 2, -size / 2, size, size);
        }

        CelestialBodyRenderEvent.Post postEvent = new CelestialBodyRenderEvent.Post(planet);
        MinecraftForge.EVENT_BUS.post(postEvent);

        GlStateManager.popMatrix();
    }

    private void drawCircle(CelestialBody cBody)
    {
        GlStateManager.pushMatrix();
        GlStateManager.translate(this.centreX, this.centreY, 0.002F);
        GlStateManager.disableTexture2D();

        float sd = 0.002514F * this.scale;
        float x = this.getScale(cBody);
        float y = 0;
        float grey = 0.1F + 0.65F * Math.max(0F, 0.5F - x);
        x = x * this.scale / sd;

        GlStateManager.color(grey, grey, grey, 1.0F);
        GlStateManager.glLineWidth(0.002F);

        GlStateManager.scale(sd, sd, sd);
        CelestialBodyRenderEvent.CelestialRingRenderEvent.Pre preEvent = new CelestialBodyRenderEvent.CelestialRingRenderEvent.Pre(cBody, new Vector3f(0.0F, 0.0F, 0.0F));
        MinecraftForge.EVENT_BUS.post(preEvent);

        if (!preEvent.isCanceled())
        {
            GlStateManager.glBegin(GL11.GL_LINE_LOOP);

            float temp;
            for (int i = 0; i < this.lineSegments; i++)
            {
                GL11.glVertex2f(x, y);

                temp = x;
                x = this.cos * x - this.sin * y;
                y = this.sin * temp + this.cos * y;
            }

            GlStateManager.glEnd();
        }

        CelestialBodyRenderEvent.CelestialRingRenderEvent.Post postEvent = new CelestialBodyRenderEvent.CelestialRingRenderEvent.Post(cBody);
        MinecraftForge.EVENT_BUS.post(postEvent);

        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    private Vector3f getCelestialBodyPosition(CelestialBody cBody, float ticks)
    {
        float timeScale = cBody instanceof Planet ? 200.0F : 2.0F;
        float distanceFromCenter = this.getScale(cBody) * this.scale;
        return new Vector3f((float) Math.sin(ticks / (timeScale * cBody.getRelativeOrbitTime()) + cBody.getPhaseShift()) * distanceFromCenter,
            (float) Math.cos(ticks / (timeScale * cBody.getRelativeOrbitTime()) + cBody.getPhaseShift()) * distanceFromCenter, 0);
    }

    private float getScale(CelestialBody celestialBody)
    {
        float distance = celestialBody.getRelativeDistanceFromCenter().unScaledDistance;
        if (distance >= 1.375F)
        {
            if (distance >= 1.5F)
            {
                distance *= 1.15F;
            } else
            {
                distance += 0.075F;
            }
        }
        return 1 / 140.0F * distance * (celestialBody instanceof Planet ? 25.0F : 3.5F);
    }

    private void planeEquation(float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3)
    {
        double[] result = new double[4];
        result[0] = y1 * (z2 - z3) + y2 * (z3 - z1) + y3 * (z1 - z2);
        result[1] = z1 * (x2 - x3) + z2 * (x3 - x1) + z3 * (x1 - x2);
        result[2] = x1 * (y2 - y3) + x2 * (y3 - y1) + x3 * (y1 - y2);
        result[3] = -(x1 * (y2 * z3 - y3 * z2) + x2 * (y3 * z1 - y1 * z3) + x3 * (y1 * z2 - y2 * z1));
        this.planes.put(result, 0, 4);
        this.planes.position(0);
    }

    private void drawPlanetsTest(float ticks)
    {
        GlStateManager.pushMatrix();
        GlStateManager.translate(this.centreX, this.centreY, 0F);

        int id = (int) (ticks / 600F) % 5;
        RenderPlanet.renderID(id, this.scale, ticks);
        GlStateManager.popMatrix();
    }
}
