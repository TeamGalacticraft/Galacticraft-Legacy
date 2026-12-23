/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.event;

import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.loot.LootTableList;

import micdoodle8.mods.galacticraft.core.Constants;

public class LootHandlerGC
{

    public static ResourceLocation TABLE_CRASHED_PROBE;
    public static ResourceLocation TABLE_MOON_LANDING_SITE;
    public static ResourceLocation TABLE_MOON_CRASHED_SATELLITE;
    public static ResourceLocation TABLE_MOON_OUTPOST;

    public static void registerAll()
    {
        TABLE_CRASHED_PROBE = register("crashed_probe");
        TABLE_MOON_LANDING_SITE = register("moon_landing_site");
        TABLE_MOON_CRASHED_SATELLITE = register("moon_crashed_satellite");
        TABLE_MOON_OUTPOST = register("moon_outpost");
    }

    private static ResourceLocation register(String table)
    {
        return LootTableList.register(new ResourceLocation(Constants.MOD_ID_CORE, table));
    }
}
