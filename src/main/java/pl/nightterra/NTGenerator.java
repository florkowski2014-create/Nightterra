package pl.nightterra;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.TreeType;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Levelled;
import org.bukkit.block.data.Snowable;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class NTGenerator extends ChunkGenerator {
    private static final Map<Long, Terrain> TERRAINS = new ConcurrentHashMap<>();
    private static final int SEA = Terrain.SEA;

    public static Terrain terrain(long seed) { return TERRAINS.computeIfAbsent(seed, Terrain::new); }

    private enum Surf { GRASS, SNOWGRASS, PODZOL, SAVANNA, SAND, BADLANDS, BEACH, SHORE, PEAKSNOW, ROCK }

    private static final Map<Biome, Surf> SURF = new HashMap<>();
    static {
        SURF.put(Biome.SNOWY_PLAINS, Surf.SNOWGRASS); SURF.put(Biome.SNOWY_TAIGA, Surf.SNOWGRASS);
        SURF.put(Biome.GROVE, Surf.SNOWGRASS); SURF.put(Biome.OLD_GROWTH_PINE_TAIGA, Surf.PODZOL);
        SURF.put(Biome.SAVANNA, Surf.SAVANNA); SURF.put(Biome.DESERT, Surf.SAND); SURF.put(Biome.BADLANDS, Surf.BADLANDS);
        SURF.put(Biome.BEACH, Surf.BEACH); SURF.put(Biome.SNOWY_BEACH, Surf.BEACH); SURF.put(Biome.STONY_SHORE, Surf.SHORE);
        SURF.put(Biome.FROZEN_PEAKS, Surf.PEAKSNOW); SURF.put(Biome.JAGGED_PEAKS, Surf.PEAKSNOW);
        SURF.put(Biome.SNOWY_SLOPES, Surf.PEAKSNOW); SURF.put(Biome.STONY_PEAKS, Surf.ROCK);
    }
    private static final Material[] STRATA = {Material.STONE, Material.ANDESITE, Material.STONE, Material.TUFF,
            Material.STONE, Material.CALCITE, Material.STONE};
    private static final Material[] BAND = {Material.TERRACOTTA, Material.ORANGE_TERRACOTTA, Material.TERRACOTTA,
            Material.YELLOW_TERRACOTTA, Material.WHITE_TERRACOTTA, Material.RED_TERRACOTTA, Material.BROWN_TERRACOTTA, Material.TERRACOTTA};
    private static final BlockData GRASS_SNOWY, FALLING_WATER;
    static {
        Snowable s = (Snowable) Material.GRASS_BLOCK.createBlockData();
        s.setSnowy(true);
        GRASS_SNOWY = s;
        Levelled l = (Levelled) Material.WATER.createBlockData();
        l.setLevel(8);
        FALLING_WATER = l;
    }

    @Override public boolean shouldGenerateMobs() { return true; }

    @Override
    public BiomeProvider getDefaultBiomeProvider(WorldInfo wi) {
        return new BiomeProvider() {
            @Override public Biome getBiome(WorldInfo w, int x, int y, int z) { return terrain(w.getSeed()).biome(x, z); }
            @Override public List<Biome> getBiomes(WorldInfo w) { return Terrain.USED; }
        };
    }

    @Override
    public List<BlockPopulator> getDefaultPopulators(World world) {
        return List.of(new Ores(), new Structs(), new Veg());
    }

    @Override
    public Location getFixedSpawnLocation(World world, Random random) {
        Terrain t = terrain(world.getSeed());
        for (int r = 0; r < 4000; r += 24)
            for (int a = 0; a < 12; a++) {
                int x = (int) (Math.cos(a * Math.PI / 6) * r), z = (int) (Math.sin(a * Math.PI / 6) * r);
                Terrain.Col c = t.sample(x, z);
                Biome b = t.biome(c);
                if (c.h() > SEA + 2 && b != Biome.BEACH && b != Biome.RIVER && b != Biome.SWAMP)
                    return new Location(world, x + 0.5, Math.floor(c.h()) + 1, z + 0.5);
            }
        return new Location(world, 0, 100, 0);
    }

    // ------------------------------------------------------------------ terrain
    @Override
    public void generateNoise(WorldInfo wi, Random rnd, int cx, int cz, ChunkData cd) {
        Terrain t = terrain(wi.getSeed());
        int bx = cx << 4, bz = cz << 4, minY = cd.getMinHeight(), maxY = cd.getMaxHeight();
        Terrain.Col[][] col = new Terrain.Col[18][18];
        for (int i = 0; i < 18; i++) for (int j = 0; j < 18; j++) col[i][j] = t.sample(bx + i - 1, bz + j - 1);
        List<Terrain.Island> isl = t.islandsForChunk(cx, cz);
        for (int lx = 0; lx < 16; lx++)
            for (int lz = 0; lz < 16; lz++) {
                int x = bx + lx, z = bz + lz;
                Terrain.Col s = col[lx + 1][lz + 1];
                int h = (int) Math.floor(s.h());
                int slope = 0;
                for (int[] d : new int[][]{{0, 1}, {2, 1}, {1, 0}, {1, 2}})
                    slope = Math.max(slope, Math.abs(h - (int) Math.floor(col[lx + d[0]][lz + d[1]].h())));
                column(t, cd, rnd, lx, lz, x, z, h, slope, t.biome(s), minY, maxY);
                if (!isl.isEmpty()) island(t, cd, isl, lx, lz, x, z, minY, maxY);
            }
    }

    private static Material rock(int y) {
        if (y < -8) return Material.DEEPSLATE;
        if (y < 0) return ((y * 31) & 7) < -y ? Material.DEEPSLATE : Material.STONE;
        return Material.STONE;
    }

    private static Material strata(int x, int y, int z) {
        if (y < 0) return rock(y);
        return STRATA[Math.floorMod((y + (x >> 5) * 3 + (z >> 5) * 5) / 3, STRATA.length)];
    }

    private static Material mat(Biome b, int x, int y, int z, int h, int slope) {
        int d = h - y;
        Surf sf = SURF.getOrDefault(b, Surf.GRASS);
        if (h < SEA) {
            if (d < 3) return h > SEA - 22 ? Material.SAND : Material.GRAVEL;
            return rock(y);
        }
        if (slope >= 4 && d < 5 && h > SEA + 3 && sf != Surf.SAND && sf != Surf.BADLANDS) return strata(x, y, z);
        switch (sf) {
            case SNOWGRASS: case GRASS:
                return d == 0 ? Material.GRASS_BLOCK : d < 4 ? Material.DIRT : rock(y);
            case PODZOL: return d == 0 ? Material.PODZOL : d < 4 ? Material.DIRT : rock(y);
            case SAVANNA:
                return d == 0 ? (((x * 7 + z * 13) % 5 == 0) ? Material.COARSE_DIRT : Material.GRASS_BLOCK)
                        : d < 4 ? Material.DIRT : rock(y);
            case SAND: return d < 5 ? Material.SAND : d < 12 ? Material.SANDSTONE : rock(y);
            case BADLANDS:
                return d == 0 ? Material.RED_SAND : d < 30 ? BAND[Math.floorMod(y / 2, BAND.length)] : rock(y);
            case BEACH: return d < 4 ? Material.SAND : rock(y);
            case SHORE: return d < 3 ? (((x + z) & 3) == 0 ? Material.GRAVEL : Material.STONE) : rock(y);
            case PEAKSNOW: return d < 3 && slope < 5 ? Material.SNOW_BLOCK : strata(x, y, z);
            default: return d < 6 ? strata(x, y, z) : rock(y);
        }
    }

    private void column(Terrain t, ChunkData cd, Random rnd, int lx, int lz, int x, int z, int h, int slope,
                        Biome b, int minY, int maxY) {
        cd.setBlock(lx, minY, lz, Material.BEDROCK);
        for (int y = minY + 1; y <= h && y < maxY; y++) {
            if (y < minY + 5 && rnd.nextInt(y - minY + 1) == 0) { cd.setBlock(lx, y, lz, Material.BEDROCK); continue; }
            if (y > minY + 5 && t.carve(x, y, z, h)) { cd.setBlock(lx, y, lz, y < -54 ? Material.LAVA : Material.AIR); continue; }
            if (y == h && SURF.get(b) == Surf.SNOWGRASS && h >= SEA) cd.setBlock(lx, y, lz, GRASS_SNOWY);
            else cd.setBlock(lx, y, lz, mat(b, x, y, z, h, slope));
        }
        for (int y = h + 1; y <= SEA && y < maxY; y++) cd.setBlock(lx, y, lz, Material.WATER);
        if (h < SEA && (b == Biome.FROZEN_OCEAN || b == Biome.FROZEN_RIVER)) cd.setBlock(lx, SEA, lz, Material.ICE);
        if (h >= SEA && h + 1 < maxY && SURF.get(b) == Surf.SNOWGRASS) cd.setBlock(lx, h + 1, lz, Material.SNOW);
    }

    private void island(Terrain t, ChunkData cd, List<Terrain.Island> list, int lx, int lz, int x, int z, int minY, int maxY) {
        int[] r = Terrain.range(t, list, x, z);
        if (r != null)
            for (int y = Math.max(r[0], minY); y <= r[1] && y < maxY; y++) {
                int d = r[1] - y, hsh = (x * 31 + y * 17 + z * 13) & 15;
                Material m = d == 0 ? Material.GRASS_BLOCK : d < 4 ? Material.DIRT
                        : hsh == 0 ? Material.ANDESITE : hsh == 1 ? Material.TUFF : Material.STONE;
                cd.setBlock(lx, y, lz, m);
            }
        for (Terrain.Island is : list) {
            if (!is.fall) continue;
            if (x == is.srcX && z == is.srcZ && is.srcY < maxY) cd.setBlock(lx, is.srcY, lz, Material.WATER);
            else if (x == is.fallX && z == is.fallZ)
                for (int y = Math.min(is.srcY, maxY - 1); y >= Math.max(is.fallBottom, minY); y--) cd.setBlock(lx, y, lz, FALLING_WATER);
        }
    }

    // ------------------------------------------------------------------ ores
    private record Ore(Material stone, Material deep, int size, int tries, int minY, int maxY, int minSurf) {}

    private static final class Ores extends BlockPopulator {
        static final Ore[] ORES = {
                new Ore(Material.COAL_ORE, Material.DEEPSLATE_COAL_ORE, 12, 20, 0, 190, 0),
                new Ore(Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE, 8, 16, -60, 72, 0),
                new Ore(Material.COPPER_ORE, Material.DEEPSLATE_COPPER_ORE, 8, 12, -16, 112, 0),
                new Ore(Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE, 7, 4, -64, 32, 0),
                new Ore(Material.REDSTONE_ORE, Material.DEEPSLATE_REDSTONE_ORE, 7, 8, -64, 16, 0),
                new Ore(Material.LAPIS_ORE, Material.DEEPSLATE_LAPIS_ORE, 6, 3, -64, 40, 0),
                new Ore(Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE, 5, 5, -64, 16, 0),
                new Ore(Material.EMERALD_ORE, Material.DEEPSLATE_EMERALD_ORE, 2, 6, 70, 200, 130)};

        @Override
        public void populate(WorldInfo wi, Random rnd, int cx, int cz, LimitedRegion r) {
            Terrain t = terrain(wi.getSeed());
            int surf = t.height((cx << 4) + 8, (cz << 4) + 8);
            for (Ore o : ORES) {
                if (surf < o.minSurf) continue;
                for (int i = 0; i < o.tries; i++) {
                    int x = (cx << 4) + rnd.nextInt(16), z = (cz << 4) + rnd.nextInt(16);
                    int y = o.minY + rnd.nextInt(o.maxY - o.minY + 1);
                    for (int k = 0; k < o.size; k++) {
                        if (r.isInRegion(x, y, z)) {
                            Material m = r.getType(x, y, z);
                            if (m == Material.STONE || m == Material.ANDESITE || m == Material.TUFF) r.setType(x, y, z, o.stone);
                            else if (m == Material.DEEPSLATE) r.setType(x, y, z, o.deep);
                        }
                        x += rnd.nextInt(3) - 1; y += rnd.nextInt(3) - 1; z += rnd.nextInt(3) - 1;
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------ structures
    private static final class Structs extends BlockPopulator {
        @Override
        public void populate(WorldInfo wi, Random rnd, int cx, int cz, LimitedRegion r) {
            Terrain t = terrain(wi.getSeed());
            for (Struct s : Struct.ALL) {
                int ccx = Math.floorDiv(cx << 4, s.cell), ccz = Math.floorDiv(cz << 4, s.cell);
                for (int dx = -1; dx <= 1; dx++)
                    for (int dz = -1; dz <= 1; dz++)
                        for (Terrain.Pos p : s.cands(t, ccx + dx, ccz + dz))
                            if ((p.x() >> 4) == cx && (p.z() >> 4) == cz) s.place(t, r, p);
            }
        }
    }

    // ------------------------------------------------------------------ vegetation
    private static final class Veg extends BlockPopulator {
        @Override
        public void populate(WorldInfo wi, Random rnd, int cx, int cz, LimitedRegion r) {
            Terrain t = terrain(wi.getSeed());
            int bx = cx << 4, bz = cz << 4;
            List<Terrain.Island> isl = t.islandsForChunk(cx, cz);
            for (int lx = 0; lx < 16; lx++)
                for (int lz = 0; lz < 16; lz++) {
                    if (rnd.nextDouble() > 0.22) continue;
                    int x = bx + lx, z = bz + lz;
                    int[] ir = Terrain.range(t, isl, x, z);
                    int top; Biome b;
                    if (ir != null) { top = ir[1]; b = Biome.FOREST; }
                    else { Terrain.Col c = t.sample(x, z); top = (int) Math.floor(c.h()); if (top <= SEA) continue; b = t.biome(c); }
                    if (!r.isInRegion(x, top + 1, z)) continue;
                    Material below = r.getType(x, top, z);
                    if ((below != Material.GRASS_BLOCK && below != Material.PODZOL) || !r.getType(x, top + 1, z).isAir()) continue;
                    Material pl = plant(b, rnd);
                    if (pl != null) r.setType(x, top + 1, z, pl);
                }
            for (int i = 0; i < 22; i++) {
                int x = bx + rnd.nextInt(16), z = bz + rnd.nextInt(16);
                int[] ir = Terrain.range(t, isl, x, z);
                int top; Biome b; boolean onIsland = ir != null;
                if (onIsland) { top = ir[1]; b = Biome.FOREST; }
                else { Terrain.Col c = t.sample(x, z); top = (int) Math.floor(c.h()); if (top <= SEA) continue; b = t.biome(c); }
                if (rnd.nextDouble() > density(b, onIsland) || !r.isInRegion(x, top + 1, z)) continue;
                Material below = r.getType(x, top, z);
                if (below != Material.GRASS_BLOCK && below != Material.PODZOL) continue;
                if (Struct.near(t, x, z, 19)) continue;
                try { r.generateTree(new Location(null, x, top + 1, z), rnd, tree(b, rnd, onIsland)); } catch (Exception ignored) { }
            }
        }

        static Material plant(Biome b, Random r) {
            if (b == Biome.DESERT || b == Biome.BADLANDS || b == Biome.SNOWY_PLAINS || b == Biome.SNOWY_TAIGA || b == Biome.GROVE) return null;
            double p = r.nextDouble();
            if (b == Biome.TAIGA || b == Biome.OLD_GROWTH_PINE_TAIGA) return p < 0.4 ? Material.FERN : Material.SHORT_GRASS;
            double flowers = (b == Biome.FLOWER_FOREST || b == Biome.MEADOW) ? 0.4 : 0.05;
            if (p < flowers) return new Material[]{Material.DANDELION, Material.POPPY, Material.CORNFLOWER, Material.AZURE_BLUET,
                    Material.OXEYE_DAISY}[r.nextInt(5)];
            return Material.SHORT_GRASS;
        }

        static double density(Biome b, boolean island) {
            if (island) return 0.85;
            if (b == Biome.DARK_FOREST || b == Biome.OLD_GROWTH_PINE_TAIGA) return 1.0;
            if (b == Biome.FOREST || b == Biome.BIRCH_FOREST || b == Biome.TAIGA) return 0.8;
            if (b == Biome.FLOWER_FOREST) return 0.6;
            if (b == Biome.SNOWY_TAIGA || b == Biome.SWAMP || b == Biome.GROVE) return 0.5;
            if (b == Biome.SAVANNA) return 0.1;
            if (b == Biome.PLAINS || b == Biome.MEADOW || b == Biome.SNOWY_PLAINS) return 0.04;
            return 0;
        }

        static TreeType tree(Biome b, Random r, boolean island) {
            double p = r.nextDouble();
            if (island) return p < 0.35 ? TreeType.BIG_TREE : p < 0.7 ? TreeType.TREE : TreeType.BIRCH;
            if (b == Biome.FOREST || b == Biome.FLOWER_FOREST) return p < 0.15 ? TreeType.BIG_TREE : p < 0.5 ? TreeType.BIRCH : TreeType.TREE;
            if (b == Biome.BIRCH_FOREST) return p < 0.3 ? TreeType.TALL_BIRCH : TreeType.BIRCH;
            if (b == Biome.DARK_FOREST) return p < 0.6 ? TreeType.DARK_OAK : TreeType.TREE;
            if (b == Biome.SAVANNA) return TreeType.ACACIA;
            if (b == Biome.SWAMP) return TreeType.SWAMP;
            if (b == Biome.PLAINS || b == Biome.MEADOW) return p < 0.5 ? TreeType.TREE : TreeType.BIRCH;
            return p < 0.3 ? TreeType.TALL_REDWOOD : TreeType.REDWOOD;
        }
    }
                                 }
