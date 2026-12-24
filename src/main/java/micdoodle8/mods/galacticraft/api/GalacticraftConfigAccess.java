/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api;

import java.lang.reflect.Field;

public class GalacticraftConfigAccess
{

    private static Field quickMode;
    private static Field hardMode;
    private static Field adventureMode;
    private static Field adventureRecipes;
    private static Field adventureMobDropsAndSpawning;
    private static Field adventureSpawnHandling;
    private static Field adventureAsteroidPopulation;

    public static boolean getQuickMode()
    {
        if (quickMode == null)
            setup();

        try
        {
            return quickMode.getBoolean(null);
        } catch (Exception e)
        {
        }
        return false;
    }

    public static boolean getHardMode()
    {
        if (quickMode == null)
            setup();

        try
        {
            return hardMode.getBoolean(null);
        } catch (Exception e)
        {
        }
        return false;
    }

    public static boolean getChallengeMode()
    {
        if (quickMode == null)
            setup();

        try
        {
            return adventureMode.getBoolean(null);
        } catch (Exception e)
        {
        }
        return false;
    }

    public static boolean getChallengeRecipes()
    {
        if (quickMode == null)
            setup();

        try
        {
            return adventureRecipes.getBoolean(null);
        } catch (Exception e)
        {
        }
        return false;
    }

    public static boolean getChallengeMobDropsAndSpawning()
    {
        if (quickMode == null)
            setup();

        try
        {
            return adventureMobDropsAndSpawning.getBoolean(null);
        } catch (Exception e)
        {
        }
        return false;
    }

    public static boolean getChallengeSpawnHandling()
    {
        if (quickMode == null)
            setup();

        try
        {
            return adventureSpawnHandling.getBoolean(null);
        } catch (Exception e)
        {
        }
        return false;
    }

    public static boolean getChallengeAsteroidPopulation()
    {
        if (quickMode == null)
            setup();

        try
        {
            return adventureAsteroidPopulation.getBoolean(null);
        } catch (Exception e)
        {
        }
        return false;
    }

    private static void setup()
    {
        try
        {
            Class<?> gcConfig = Class.forName("micdoodle8.mods.galacticraft.core.util.ConfigManagerCore");
            quickMode = gcConfig.getField("quickMode");
            hardMode = gcConfig.getField("hardMode");
            adventureMode = gcConfig.getField("challengeMode");
            adventureRecipes = gcConfig.getField("challengeRecipes");
            adventureMobDropsAndSpawning = gcConfig.getField("challengeMobDropsAndSpawning");
            adventureSpawnHandling = gcConfig.getField("challengeSpawnHandling");
            adventureAsteroidPopulation = gcConfig.getField("challengeAsteroidPopulation");
        } catch (Exception e)
        {
            e.printStackTrace();
        }
    }
}
