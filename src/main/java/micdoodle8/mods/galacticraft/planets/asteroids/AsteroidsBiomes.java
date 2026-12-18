package micdoodle8.mods.galacticraft.planets.asteroids;

import micdoodle8.mods.galacticraft.api.world.BiomeData;
import micdoodle8.mods.galacticraft.planets.asteroids.world.gen.BiomeAsteroids;
import net.minecraft.world.biome.Biome;

public class AsteroidsBiomes
{
	public static final Biome asteroid = new BiomeAsteroids(BiomeData.builder().biomeName("Asteroids").build());
}
