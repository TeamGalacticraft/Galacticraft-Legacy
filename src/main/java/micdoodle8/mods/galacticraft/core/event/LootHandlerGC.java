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
    public static ResourceLocation TABLE_MOON_SUPPLIES;
    public static ResourceLocation TABLE_MOON_CRASHED_FREIGHTER;
    public static ResourceLocation TABLE_MOON_BASE;
    public static ResourceLocation TABLE_MOON_RADIO_TELESCOPE;

    public static void registerAll()
    {
        TABLE_CRASHED_PROBE = register("crashed_probe");
        TABLE_MOON_SUPPLIES = register("moon_supplies");
        TABLE_MOON_CRASHED_FREIGHTER = register("moon_crashed_freighter");
        TABLE_MOON_BASE = register("moon_base");
        TABLE_MOON_RADIO_TELESCOPE = register("moon_radio_telescope");
    }

    private static ResourceLocation register(String table)
    {
        return LootTableList.register(new ResourceLocation(Constants.MOD_ID_CORE, table));
    }
}
