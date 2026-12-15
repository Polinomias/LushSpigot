package net.minecraft.server;

import dev.azurite.spigot.generator.layer.GenLayerSpawnBiome;
import dev.azurite.spigot.generator.layer.GenLayerSpawnRiver;
import net.minecraft.server.CustomWorldSettingsFinal.CustomWorldSettings;
import net.minecraft.server.GenLayerSpecial.EnumGenLayerSpecial;

public abstract class GenLayer {
    private long c;
    protected GenLayer a;
    private long d;
    protected long b;

    public static GenLayer[] a(long var0, WorldType var2, String var3, World world) {
        GenLayer var30 = getGenLayer(world);
        int var6 = 4;
        int var7 = var6;

        if (var2 == WorldType.CUSTOMIZED && !var3.isEmpty()) {
            CustomWorldSettingsFinal var31 = CustomWorldSettings.a(var3).b();
            var6 = var31.G;
            var7 = var31.H;
        }

        if (var2 == WorldType.LARGE_BIOMES) {
            var6 = 6;
        }

        GenLayer var8 = GenLayerZoom.b(1000L, var30, 0);
        GenLayerCleaner var32 = new GenLayerCleaner(100L, var8);
        GenLayerBiome var9 = new GenLayerBiome(200L, var30, var2, var3, world);
        GenLayer var37 = GenLayerZoom.b(1000L, var9, 2);
        GenLayerDesert var38 = new GenLayerDesert(1000L, var37);
        GenLayer var10 = GenLayerZoom.b(1000L, var32, 2);
        GenLayerRegionHills var39 = new GenLayerRegionHills(1000L, var38, var10, world);
        GenLayer var33 = GenLayerZoom.b(1000L, var32, 2);
        var33 = GenLayerZoom.b(1000L, var33, var7);
        GenLayerRiverMix var42 = getGenLayerRiverMix(var33, var39, var6, world);
        GenLayerZoomVoronoi var12 = new GenLayerZoomVoronoi(10L, var42);
        (var42).a(var0);
        (var12).a(var0);
        return new GenLayer[]{var42, var12, var42};
    }

    private static GenLayerRiverMix getGenLayerRiverMix(GenLayer var33, GenLayerRegionHills var39, int var6, World world) {
        GenLayer var35 = new GenLayerRiver(1L, var33);

        if (world.generatorConfig.spawnBiomeRadius.getValue() > 0 && !world.generatorConfig.spawnBiomeRivers.getValue()) {
            var35 = new GenLayerSpawnRiver(1L, var33, world);
        }

        GenLayerSmooth var36 = new GenLayerSmooth(1000L, var35);
        GenLayer var40 = getGenLayer(var39, var6, world);
        GenLayerSmooth var41 = new GenLayerSmooth(1000L, var40);
        return new GenLayerRiverMix(100L, var41, var36);
    }

    private static GenLayer getGenLayer(GenLayerRegionHills var39, int var6, World world) {
        GenLayer var40 = new GenLayerPlains(1001L, var39);

        if (world.generatorConfig.spawnBiomeRadius.getValue() > 0) {
            var40 = new GenLayerSpawnBiome(var40, var6, world);
        }

        for (int var11 = 0; var11 < var6; ++var11) {
            var40 = new GenLayerZoom((1000 + var11), var40);
            if (var11 == 0) {
                var40 = new GenLayerIsland(3L, var40);
            }

            if (var11 == 1 || var6 == 1) {
                var40 = new GenLayerMushroomShore(1000L, var40);
            }
        }
        return var40;
    }

    private static GenLayer getGenLayer(World world) {
        GenLayerSpecial var22 = getGenLayerSpecial(world);
        var22 = new GenLayerSpecial(2L, var22, EnumGenLayerSpecial.HEAT_ICE);
        var22 = new GenLayerSpecial(3L, var22, EnumGenLayerSpecial.SPECIAL);
        GenLayerZoom var25 = new GenLayerZoom(2002L, var22);
        var25 = new GenLayerZoom(2003L, var25);
        GenLayerIsland var27 = new GenLayerIsland(4L, var25);
        GenLayerMushroomIsland var28 = new GenLayerMushroomIsland(5L, var27, world);
        GenLayerDeepOcean var29 = new GenLayerDeepOcean(4L, var28);
        return GenLayerZoom.b(1000L, var29, 0);
    }

    private static GenLayerSpecial getGenLayerSpecial(World world) {
        LayerIsland var4 = new LayerIsland(1L, world);
        GenLayerZoomFuzzy var13 = new GenLayerZoomFuzzy(2000L, var4);
        GenLayerIsland var14 = new GenLayerIsland(1L, var13);
        GenLayerZoom var15 = new GenLayerZoom(2001L, var14);
        GenLayerIsland var16 = new GenLayerIsland(2L, var15);
        var16 = new GenLayerIsland(50L, var16);
        var16 = new GenLayerIsland(70L, var16);
        GenLayerIcePlains var19 = new GenLayerIcePlains(2L, var16);
        GenLayerTopSoil var20 = new GenLayerTopSoil(2L, var19);
        GenLayerIsland var21 = new GenLayerIsland(3L, var20);
        return new GenLayerSpecial(2L, var21, EnumGenLayerSpecial.COOL_WARM);
    }

    public GenLayer(long var1) {
        this.b = var1;
        this.b *= this.b * 6364136223846793005L + 1442695040888963407L;
        this.b += var1;
        this.b *= this.b * 6364136223846793005L + 1442695040888963407L;
        this.b += var1;
        this.b *= this.b * 6364136223846793005L + 1442695040888963407L;
        this.b += var1;
    }

    public void a(long var1) {
        this.c = var1;
        if (this.a != null) {
            this.a.a(var1);
        }

        this.c *= this.c * 6364136223846793005L + 1442695040888963407L;
        this.c += this.b;
        this.c *= this.c * 6364136223846793005L + 1442695040888963407L;
        this.c += this.b;
        this.c *= this.c * 6364136223846793005L + 1442695040888963407L;
        this.c += this.b;
    }

    public void a(long var1, long var3) {
        this.d = this.c;
        this.d *= this.d * 6364136223846793005L + 1442695040888963407L;
        this.d += var1;
        this.d *= this.d * 6364136223846793005L + 1442695040888963407L;
        this.d += var3;
        this.d *= this.d * 6364136223846793005L + 1442695040888963407L;
        this.d += var1;
        this.d *= this.d * 6364136223846793005L + 1442695040888963407L;
        this.d += var3;
    }

    protected int a(int var1) {
        int var2 = (int) ((this.d >> 24) % (long) var1);
        if (var2 < 0) {
            var2 += var1;
        }

        this.d *= this.d * 6364136223846793005L + 1442695040888963407L;
        this.d += this.c;
        return var2;
    }

    public abstract int[] a(int var1, int var2, int var3, int var4);

    protected static boolean a(int var0, int var1) {
        if (var0 == var1) {
            return true;
        } else if (var0 != BiomeBase.MESA_PLATEAU_F.id && var0 != BiomeBase.MESA_PLATEAU.id) {
            final BiomeBase var2 = BiomeBase.getBiome(var0);
            final BiomeBase var3 = BiomeBase.getBiome(var1);
            try {
                return var2 != null && var3 != null && var2.a(var3);
            } catch (Throwable var7) {
                CrashReport var5 = CrashReport.a(var7, "Comparing biomes");
                CrashReportSystemDetails var6 = var5.a("Biomes being compared");
                var6.a("Biome A ID", var0);
                var6.a("Biome B ID", var1);
                var6.a("Biome A", () -> String.valueOf(var2));
                var6.a("Biome B", () -> String.valueOf(var3));
                throw new ReportedException(var5);
            }
        } else {
            return var1 == BiomeBase.MESA_PLATEAU_F.id || var1 == BiomeBase.MESA_PLATEAU.id;
        }
    }

    protected static boolean b(int var0) {
        return var0 == BiomeBase.OCEAN.id || var0 == BiomeBase.DEEP_OCEAN.id || var0 == BiomeBase.FROZEN_OCEAN.id;
    }

    protected int a(int... var1) {
        return var1[this.a(var1.length)];
    }

    protected int b(int var1, int var2, int var3, int var4) {
        if (var2 == var3 && var3 == var4) {
            return var2;
        } else if (var1 == var2 && var1 == var3) {
            return var1;
        } else if (var1 == var2 && var1 == var4) {
            return var1;
        } else if (var1 == var3 && var1 == var4) {
            return var1;
        } else if (var1 == var2 && var3 != var4) {
            return var1;
        } else if (var1 == var3 && var2 != var4) {
            return var1;
        } else if (var1 == var4 && var2 != var3) {
            return var1;
        } else if (var2 == var3 && var1 != var4) {
            return var2;
        } else if (var2 == var4 && var1 != var3) {
            return var2;
        } else {
            return var3 == var4 && var1 != var2 ? var3 : this.a(new int[]{var1, var2, var3, var4});
        }
    }
}