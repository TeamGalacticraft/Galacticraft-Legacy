/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.miccore;

import java.util.ArrayList;
import java.util.List;
import micdoodle8.mods.galacticraft.core.util.MapUtil;

public class IntCache
{
    private static int intCacheSize = 256;
    private static final List<int[]> freeSmallArrays = new ArrayList<>();
    private static final List<int[]> inUseSmallArrays = new ArrayList<>();
    private static final List<int[]> freeLargeArrays = new ArrayList<>();
    private static final List<int[]> inUseLargeArrays = new ArrayList<>();
    private static int intCacheSize2 = 256;
    private static final List<int[]> freeSmallArrays2 = new ArrayList<>();
    private static final List<int[]> inUseSmallArrays2 = new ArrayList<>();
    private static final List<int[]> freeLargeArrays2 = new ArrayList<>();
    private static final List<int[]> inUseLargeArrays2 = new ArrayList<>();

    public static int[] getIntCache(int p_76445_0_)
    {
        if (MapUtil.backgroundMapping(Thread.currentThread()))
        {
            return getIntCacheGC(p_76445_0_);
        }
        return getIntCacheVanilla(p_76445_0_);
    }

    public static int[] func_76445_a(int p_76445_0_)
    {
        if (MapUtil.backgroundMapping(Thread.currentThread()))
        {
            return getIntCacheGC(p_76445_0_);
        }
        return getIntCacheVanilla(p_76445_0_);
    }

    // Obfuscated method name for use by vanilla, because this won't be
    // processed by the deobfuscators
    public static int[] a(int p_76445_0_)
    {
        if (MapUtil.backgroundMapping(Thread.currentThread()))
        {
            return getIntCacheGC(p_76445_0_);
        }
        return getIntCacheVanilla(p_76445_0_);
    }

    // Vanilla method needs to be synchronized
    public static synchronized int[] getIntCacheVanilla(int p_76445_0_)
    {
        if (p_76445_0_ <= 256)
        {
            if (freeSmallArrays.isEmpty())
            {
                int[] aint4 = new int[256];
                inUseSmallArrays.add(aint4);
                return aint4;
            } else
            {
                int[] aint3 = freeSmallArrays.remove(freeSmallArrays.size() - 1);
                inUseSmallArrays.add(aint3);
                return aint3;
            }
        } else if (p_76445_0_ > intCacheSize)
        {
            intCacheSize = p_76445_0_;
            freeLargeArrays.clear();
            inUseLargeArrays.clear();
            int[] aint2 = new int[intCacheSize];
            inUseLargeArrays.add(aint2);
            return aint2;
        } else if (freeLargeArrays.isEmpty())
        {
            int[] aint1 = new int[intCacheSize];
            inUseLargeArrays.add(aint1);
            return aint1;
        } else
        {
            int[] aint = freeLargeArrays.remove(freeLargeArrays.size() - 1);
            inUseLargeArrays.add(aint);
            return aint;
        }
    }

    // GC version does not need to be synchonised because we've already tested
    // that it is called from
    // our own background mapping thread, and those are tightly controlled so
    // only one can be running
    public static int[] getIntCacheGC(int size)
    {
        if (size <= 256)
        {
            if (freeSmallArrays2.isEmpty())
            {
                int[] aint4 = new int[256];
                inUseSmallArrays2.add(aint4);
                return aint4;
            } else
            {
                int[] aint3 = freeSmallArrays2.remove(freeSmallArrays2.size() - 1);
                inUseSmallArrays2.add(aint3);
                return aint3;
            }
        } else if (size > intCacheSize2)
        {
            intCacheSize2 = size;
            freeLargeArrays2.clear();
            inUseLargeArrays2.clear();
            int[] aint2 = new int[intCacheSize2];
            inUseLargeArrays2.add(aint2);
            return aint2;
        } else if (freeLargeArrays2.isEmpty())
        {
            int[] aint1 = new int[intCacheSize2];
            inUseLargeArrays2.add(aint1);
            return aint1;
        } else
        {
            int[] aint = freeLargeArrays2.remove(freeLargeArrays2.size() - 1);
            inUseLargeArrays2.add(aint);
            return aint;
        }
    }

    public static void resetIntCache()
    {
        if (MapUtil.backgroundMapping(Thread.currentThread()))
        {
            resetIntCacheGC();
            return;
        }
        resetIntCacheVanilla();
    }

    public static void func_76446_a()
    {
        if (MapUtil.backgroundMapping(Thread.currentThread()))
        {
            resetIntCacheGC();
            return;
        }
        resetIntCacheVanilla();
    }

    // Obfuscated method name for use by vanilla, because this won't be
    // processed by the deobfuscators
    public static void a()
    {
        if (MapUtil.backgroundMapping(Thread.currentThread()))
        {
            resetIntCacheGC();
            return;
        }
        resetIntCacheVanilla();
    }

    // Vanilla method needs to be synchronized
    public static synchronized void resetIntCacheVanilla()
    {
        if (!freeLargeArrays.isEmpty())
        {
            freeLargeArrays.remove(freeLargeArrays.size() - 1);
        }

        if (!freeSmallArrays.isEmpty())
        {
            freeSmallArrays.remove(freeSmallArrays.size() - 1);
        }

        freeLargeArrays.addAll(inUseLargeArrays);
        freeSmallArrays.addAll(inUseSmallArrays);
        inUseLargeArrays.clear();
        inUseSmallArrays.clear();
    }

    // GC version does not need to be synchonised because we've already tested
    // that it is called from
    // our own background mapping thread, and those are tightly controlled so
    // only one can be running
    public static void resetIntCacheGC()
    {
        if (!freeLargeArrays2.isEmpty())
        {
            freeLargeArrays2.remove(freeLargeArrays2.size() - 1);
        }

        if (!freeSmallArrays2.isEmpty())
        {
            freeSmallArrays2.remove(freeSmallArrays2.size() - 1);
        }

        freeLargeArrays2.addAll(inUseLargeArrays2);
        freeSmallArrays2.addAll(inUseSmallArrays2);
        inUseLargeArrays2.clear();
        inUseSmallArrays2.clear();
    }

    public static String getCacheSizes()
    {
        return getCacheSizesVanilla();
    }

    public static String func_85144_b()
    {
        return getCacheSizesVanilla();
    }

    // Obfuscated method name for use by vanilla, because this won't be
    // processed by the deobfuscators
    public static String b()
    {
        return getCacheSizesVanilla();
    }

    // No GC version of this, because we don't call it - note that vanilla
    // CrashReport calls this
    public static synchronized String getCacheSizesVanilla()
    {
        return "cache: " + freeLargeArrays.size() + ", tcache: " + freeSmallArrays.size() + ", allocated: " + inUseLargeArrays.size() + ", tallocated: " + inUseSmallArrays.size();
    }
}
