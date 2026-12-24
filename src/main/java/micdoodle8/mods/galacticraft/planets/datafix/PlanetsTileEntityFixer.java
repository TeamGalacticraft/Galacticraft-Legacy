/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.datafix;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.datafix.types.TileFixer;

public class PlanetsTileEntityFixer extends TileFixer
{

    public PlanetsTileEntityFixer()
    {
        super(Constants.MOD_ID_PLANETS);
        this.putFixEntry("GC Beam Reflector");
        this.putFixEntry("GC Beam Receiver");
        this.putFixEntry("GC Short Range Telepad");
        this.putFixEntry("GC Fake Short Range Telepad");
        this.putFixEntry("GC Astro Miner Base Builder");
        this.putFixEntry("GC Astro Miner Base");
        this.putFixEntry("GC Venus Spout");
        this.putFixEntry("GC Venus Dungeon Spawner");
        this.putFixEntry("GC Tier 3 Treasure Chest");
        this.putFixEntry("GC Geothermal Generator");
        this.putFixEntry("GC Crashed Probe");
        this.putFixEntry("GC Solar Array Module");
        this.putFixEntry("GC Solar Array Controller");
        this.putFixEntry("GC Laser Turret");
        this.putFixEntry("GC Slimeling Egg");
        this.putFixEntry("GC Tier 2 Treasure Chest");
        this.putFixEntry("GC Planet Terraformer");
        this.putFixEntry("GC Cryogenic Chamber");
        this.putFixEntry("GC Gas Liquefier");
        this.putFixEntry("GC Methane Synthesizer");
        this.putFixEntry("GC Water Electrolyzer");
        this.putFixEntry("GC Mars Dungeon Spawner");
        this.putFixEntry("GC Launch Controller");
    }
}
