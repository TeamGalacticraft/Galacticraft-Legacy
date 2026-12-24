/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import javax.annotation.Nullable;

import net.minecraft.block.BlockFalling;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraft.world.gen.IChunkGenerator;

import net.minecraftforge.event.ForgeEventFactory;

import micdoodle8.mods.galacticraft.api.prefab.world.gen.BiomeAdaptive;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.MapGenBaseMeta;
import micdoodle8.mods.galacticraft.api.world.ChunkProviderBase;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockBasicMoon;
import micdoodle8.mods.galacticraft.core.perlin.generator.GradientNoise;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.world.gen.dungeon.DungeonConfiguration;
import micdoodle8.mods.galacticraft.core.world.gen.dungeon.MapGenDungeon;
import micdoodle8.mods.galacticraft.core.world.gen.dungeon.RoomBoss;
import micdoodle8.mods.galacticraft.core.world.gen.dungeon.RoomTreasure;

public class ChunkProviderMoon extends ChunkProviderBase
{

    public static final IBlockState BLOCK_TOP = GCBlocks.blockMoon.getDefaultState().withProperty(BlockBasicMoon.BASIC_TYPE_MOON, BlockBasicMoon.EnumBlockBasicMoon.MOON_TURF);
    public static final IBlockState BLOCK_FILL = GCBlocks.blockMoon.getDefaultState().withProperty(BlockBasicMoon.BASIC_TYPE_MOON, BlockBasicMoon.EnumBlockBasicMoon.MOON_DIRT);
    public static final IBlockState BLOCK_LOWER = GCBlocks.blockMoon.getDefaultState().withProperty(BlockBasicMoon.BASIC_TYPE_MOON, BlockBasicMoon.EnumBlockBasicMoon.MOON_STONE);

    private final Random rand;

    private final GradientNoise noiseGen1;
    private final GradientNoise noiseGen2;
    private final GradientNoise noiseGen3;
    private final GradientNoise noiseGen4;

    private final World world;
    private final MapGenVillageMoon villageGenerator = new MapGenVillageMoon();

    private final MapGenDungeon dungeonGeneratorMoon =
        new MapGenDungeon(new DungeonConfiguration(GCBlocks.blockMoon.getDefaultState().withProperty(BlockBasicMoon.BASIC_TYPE_MOON, BlockBasicMoon.EnumBlockBasicMoon.MOON_DUNGEON_BRICK), 25, 8, 16,
            5, 6, RoomBoss.class, RoomTreasure.class));

    private final MapGenBaseMeta caveGenerator = new MapGenCavesMoon();
    private final WorldGenMoonStructures structureGenerator = new WorldGenMoonStructures();

    private static final int CRATER_PROB = 300;
    // noiseGen4 has a single octave of gradient noise, which cannot exceed sqrt(2)
    private static final double MAX_CRATER_NOISE = 1.5D;

    // DO NOT CHANGE
    private static final int MID_HEIGHT = 63;
    private static final int CHUNK_SIZE_X = 16;
    private static final int CHUNK_SIZE_Y = 128;
    private static final int CHUNK_SIZE_Z = 16;

    private static final int SMOOTHING_RADIUS = 8;
    private static final int MAX_CACHED_CHUNKS = 512;

    private final Map<Long, int[]> groundLevels = new LinkedHashMap<Long, int[]>()
    {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, int[]> eldest)
        {
            return this.size() > MAX_CACHED_CHUNKS;
        }
    };

    @FunctionalInterface
    private interface CraterConsumer
    {
        void accept(int craterX, int craterZ, int size);
    }

    public ChunkProviderMoon(World worldIn, long seed, boolean mapFeaturesEnabled)
    {
        this.world = worldIn;
        this.rand = new Random(seed);
        this.noiseGen1 = new GradientNoise(this.rand.nextLong(), 4, 0.25D);
        this.noiseGen2 = new GradientNoise(this.rand.nextLong(), 4, 0.25D);
        this.noiseGen3 = new GradientNoise(this.rand.nextLong(), 1, 0.25D);
        this.noiseGen4 = new GradientNoise(this.rand.nextLong(), 1, 0.25D);
        this.noiseGen1.setFrequencyAll(0.012500000186264515D);
        this.noiseGen2.setFrequencyAll(0.014999999664723873D);
        this.noiseGen3.setFrequencyAll(0.0D);
        this.noiseGen4.setFrequencyAll(0.019999999552965164D);
    }

    @Nullable
    public static ChunkProviderMoon get(World world)
    {
        if (world.getChunkProvider() instanceof ChunkProviderServer)
        {
            final IChunkGenerator generator = ((ChunkProviderServer) world.getChunkProvider()).chunkGenerator;
            return generator instanceof ChunkProviderMoon ? (ChunkProviderMoon) generator : null;
        }

        return null;
    }

    /** The first y level above the terrain, without caves and structures. Does not load the chunk. */
    public int getGroundLevel(int x, int z)
    {
        final int chunkX = x >> 4;
        final int chunkZ = z >> 4;
        final int[] levels = this.groundLevels.computeIfAbsent(ChunkPos.asLong(chunkX, chunkZ), key -> this.calculateGroundLevels(chunkX, chunkZ));
        return levels[(x & 15) << 4 | z & 15];
    }

    public int getSmoothedGroundLevel(int x, int z)
    {
        int sum = 0;

        for (int dx = -SMOOTHING_RADIUS; dx <= SMOOTHING_RADIUS; dx++)
        {
            for (int dz = -SMOOTHING_RADIUS; dz <= SMOOTHING_RADIUS; dz++)
            {
                sum += this.getGroundLevel(x + dx, z + dz);
            }
        }

        final int size = SMOOTHING_RADIUS * 2 + 1;
        return Math.round(sum / (float) (size * size));
    }

    private int[] calculateGroundLevels(int chunkX, int chunkZ)
    {
        final int[] levels = new int[256];
        final double blend = this.getTerrainBlend(chunkX, chunkZ);

        for (int x = 0; x < 16; x++)
        {
            for (int z = 0; z < 16; z++)
            {
                levels[x << 4 | z] = (int) Math.ceil(MID_HEIGHT + this.getTerrainDeviation(x + chunkX * 16, z + chunkZ * 16, blend));
            }
        }

        this.forEachCrater(chunkX, chunkZ, (craterX, craterZ, size) ->
        {
            for (int x = 0; x < 16; x++)
            {
                for (int z = 0; z < 16; z++)
                {
                    levels[x << 4 | z] -= getCraterDepth(craterX - (chunkX * 16 + x), craterZ - (chunkZ * 16 + z), size);
                }
            }
        });
        return levels;
    }

    private double getTerrainBlend(int chunkX, int chunkZ)
    {
        // Frequency 0, so this is the same everywhere
        return (this.noiseGen3.evalNoise(chunkX * 16, chunkZ * 16) - 0.1) * 4;
    }

    private double getTerrainDeviation(int x, int z, double blend)
    {
        final double d = this.noiseGen1.evalNoise(x, z) * 8;
        final double d2 = this.noiseGen2.evalNoise(x, z) * 24;

        if (blend < 0.0D)
        {
            return d;
        }

        return blend > 1.0D ? d2 : d + (d2 - d) * blend;
    }

    private static int getCraterDepth(double xDev, double zDev, int size)
    {
        if (xDev * xDev + zDev * zDev >= size * size)
        {
            return 0;
        }

        xDev /= size;
        zDev /= size;
        final double distance = xDev * xDev + zDev * zDev;
        final double depth = 5 - distance * distance * 6;
        return depth < 0 ? 0 : (int) depth + 1;
    }

    public void setBlocksInChunk(int chunkX, int chunkZ, ChunkPrimer primer)
    {
        final double blend = this.getTerrainBlend(chunkX, chunkZ);

        for (int x = 0; x < ChunkProviderMoon.CHUNK_SIZE_X; x++)
        {
            for (int z = 0; z < ChunkProviderMoon.CHUNK_SIZE_Z; z++)
            {
                final double yDev = this.getTerrainDeviation(x + chunkX * 16, z + chunkZ * 16, blend);

                for (int y = 0; y < ChunkProviderMoon.CHUNK_SIZE_Y && y < ChunkProviderMoon.MID_HEIGHT + yDev; y++)
                {
                    primer.setBlockState(x, y, z, BLOCK_LOWER);
                }
            }
        }
    }

    public void replaceBlocksForBiome(int x, int z, ChunkPrimer primer, Biome[] biomes)
    {
        final int var5 = 20;
        for (int i = 0; i < 16; ++i)
        {
            for (int j = 0; j < 16; ++j)
            {
                final int var12 = (int) (this.noiseGen4.evalNoise(i + x * 16, j + z * 16) / 3.0D + 3.0D + this.rand.nextDouble() * 0.25D);
                int var13 = -1;
                IBlockState state0 = BLOCK_TOP;
                IBlockState state1 = BLOCK_FILL;

                for (int var16 = 127; var16 >= 0; --var16)
                {
                    if (var16 <= this.rand.nextInt(5))
                    {
                        primer.setBlockState(i, var16, j, Blocks.BEDROCK.getDefaultState());
                    } else
                    {
                        IBlockState var18 = primer.getBlockState(i, var16, j);
                        if (Blocks.AIR == var18.getBlock())
                        {
                            var13 = -1;
                        } else if (var18 == BLOCK_LOWER)
                        {
                            if (var13 == -1)
                            {
                                if (var12 <= 0)
                                {
                                    state0 = Blocks.AIR.getDefaultState();
                                    state1 = BLOCK_LOWER;
                                } else if (var16 >= var5 - -16 && var16 <= var5 + 1)
                                {
                                    state0 = BLOCK_FILL;
                                }

                                var13 = var12;

                                if (var16 >= var5 - 1)
                                {
                                    primer.setBlockState(i, var16, j, state0);
                                } else if (var16 < var5 - 1 && var16 >= var5 - 2)
                                {
                                    primer.setBlockState(i, var16, j, state1);
                                }
                            } else if (var13 > 0)
                            {
                                --var13;
                                primer.setBlockState(i, var16, j, state1);
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public Chunk generateChunk(int x, int z)
    {
        this.rand.setSeed(x * 341873128712L + z * 132897987541L);
        ChunkPrimer chunkprimer = new ChunkPrimer();
        this.setBlocksInChunk(x, z, chunkprimer);
        this.createCraters(x, z, chunkprimer);
        this.replaceBlocksForBiome(x, z, chunkprimer, null);

        this.caveGenerator.generate(this.world, x, z, chunkprimer);

        this.dungeonGeneratorMoon.generate(this.world, x, z, chunkprimer);
        if (!ConfigManagerCore.disableMoonVillageGen)
        {
            this.villageGenerator.generate(this.world, x, z, chunkprimer);
        }

        Chunk chunk = ChunkPrimerConverter.createChunk(this.world, chunkprimer, x, z, ChunkProviderMoon.CHUNK_SIZE_Y);
        byte[] abyte = chunk.getBiomeArray();
        final byte b = (byte) Biome.getIdForBiome(BiomeAdaptive.biomeDefault);
        for (int i = 0; i < abyte.length; ++i)
        {
            abyte[i] = b;
        }

        chunk.generateSkylightMap();
        return chunk;
    }

    private void createCraters(int chunkX, int chunkZ, ChunkPrimer primer)
    {
        this.forEachCrater(chunkX, chunkZ, (craterX, craterZ, size) -> this.makeCrater(craterX, craterZ, chunkX * 16, chunkZ * 16, size, primer));
    }

    private void forEachCrater(int chunkX, int chunkZ, CraterConsumer consumer)
    {
        for (int cx = chunkX - 2; cx <= chunkX + 2; cx++)
        {
            for (int cz = chunkZ - 2; cz <= chunkZ + 2; cz++)
            {
                for (int x = 0; x < ChunkProviderMoon.CHUNK_SIZE_X; x++)
                {
                    for (int z = 0; z < ChunkProviderMoon.CHUNK_SIZE_Z; z++)
                    {
                        // getNoise is slow, so rule out nearly all points first
                        final double point = Math.abs(this.randFromPoint(cx * 16 + x, (cz * 16 + z) * 1000));
                        if (point < MAX_CRATER_NOISE / ChunkProviderMoon.CRATER_PROB
                            && point < this.noiseGen4.evalNoise(cx * ChunkProviderMoon.CHUNK_SIZE_X + x, cz * ChunkProviderMoon.CHUNK_SIZE_Z + z) / ChunkProviderMoon.CRATER_PROB)
                        {
                            final Random random = new Random(cx * 16 + x + (cz * 16 + z) * 5000);
                            final EnumCraterSize cSize = EnumCraterSize.sizeArray[random.nextInt(EnumCraterSize.sizeArray.length)];
                            final int size = random.nextInt(cSize.MAX_SIZE - cSize.MIN_SIZE) + cSize.MIN_SIZE;
                            consumer.accept(cx * 16 + x, cz * 16 + z, size);
                        }
                    }
                }
            }
        }
    }

    private void makeCrater(int craterX, int craterZ, int chunkX, int chunkZ, int size, ChunkPrimer primer)
    {
        for (int x = 0; x < ChunkProviderMoon.CHUNK_SIZE_X; x++)
        {
            for (int z = 0; z < ChunkProviderMoon.CHUNK_SIZE_Z; z++)
            {
                int depth = getCraterDepth(craterX - (chunkX + x), craterZ - (chunkZ + z), size);

                for (int y = 127; y > 0 && depth > 0; y--)
                {
                    if (Blocks.AIR != primer.getBlockState(x, y, z).getBlock())
                    {
                        primer.setBlockState(x, y, z, Blocks.AIR.getDefaultState());
                        depth--;
                    }
                }
            }
        }
    }

    private double randFromPoint(int x, int z)
    {
        int n;
        n = x + z * 57;
        n = n << 13 ^ n;
        return 1.0 - (n * (n * n * 15731 + 789221) + 1376312589 & 0x7fffffff) / 1073741824.0;
    }

    @Override
    public void populate(int x, int z)
    {
        BlockFalling.fallInstantly = true;
        int i = x * 16;
        int j = z * 16;
        BlockPos blockpos = new BlockPos(i, 0, j);
        Biome biomegenbase = this.world.getBiome(blockpos.add(16, 0, 16));
        this.rand.setSeed(this.world.getSeed());
        long k = this.rand.nextLong() / 2L * 2L + 1L;
        long l = this.rand.nextLong() / 2L * 2L + 1L;
        this.rand.setSeed(x * k + z * l ^ this.world.getSeed());
        boolean flag = false;
        ForgeEventFactory.onChunkPopulate(true, this, this.world, this.rand, x, z, flag);
        if (!ConfigManagerCore.disableMoonVillageGen)
        {
            flag = this.villageGenerator.generateStructure(this.world, this.rand, new ChunkPos(x, z));
        }

        this.dungeonGeneratorMoon.generateStructure(this.world, this.rand, new ChunkPos(x, z));

        biomegenbase.decorate(this.world, this.rand, new BlockPos(i, 0, j));
        if (!ConfigManagerCore.disableMoonStructureGen && !flag)
        {
            this.structureGenerator.generate(this.world, x, z);
        }
        ForgeEventFactory.onChunkPopulate(false, this, this.world, this.rand, x, z, flag);
        BlockFalling.fallInstantly = false;
    }

    @Override
    public List<Biome.SpawnListEntry> getPossibleCreatures(EnumCreatureType creatureType, BlockPos pos)
    {
        Biome biomegenbase = this.world.getBiome(pos);
        return biomegenbase.getSpawnableList(creatureType);
    }

    @Override
    public void recreateStructures(Chunk chunk, int x, int z)
    {
        if (!ConfigManagerCore.disableMoonVillageGen)
        {
            this.villageGenerator.generate(this.world, x, z, null);
        }

        this.dungeonGeneratorMoon.generate(this.world, x, z, null);
    }
}
