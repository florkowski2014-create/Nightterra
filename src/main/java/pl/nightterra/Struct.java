package pl.nightterra;

import org.bukkit.block.Biome;
import org.bukkit.generator.LimitedRegion;

import java.util.*;

/** Registry + deterministic placement of the 20 structures. Locating never loads chunks. */
public final class Struct {
    public interface Pred { boolean test(Terrain t, int x, int z); }
    public interface Build { void build(B b); }
    public enum Y { SURFACE, SEAFLOOR, ISLAND, BRIDGE }

    public static final List<Struct> ALL = new ArrayList<>();
    private static final int SEA = Terrain.SEA;

    public final int idx, cell, tries, minH, maxH, flatR, flatDiff;
    public final String id, label;
    final double chance;
    final Set<Biome> biomes;
    final Y y;
    final boolean rotate;
    final Pred extra;
    final Build build;

    private Struct(String id, String label, int cell, double chance, int tries, Set<Biome> biomes, int minH, int maxH,
                   int flatR, int flatDiff, Y y, boolean rotate, Pred extra, Build build) {
        this.idx = ALL.size(); this.id = id; this.label = label; this.cell = cell; this.chance = chance; this.tries = tries;
        this.biomes = biomes; this.minH = minH; this.maxH = maxH; this.flatR = flatR; this.flatDiff = flatDiff;
        this.y = y; this.rotate = rotate; this.extra = extra; this.build = build;
    }

    private static Set<Biome> bm(Biome... b) { return new HashSet<>(Arrays.asList(b)); }

    private static void reg(String id, String label, int cell, double chance, int tries, Set<Biome> biomes, int minH, int maxH,
                            int flatR, int flatDiff, Y y, boolean rotate, Pred extra, Build build) {
        ALL.add(new Struct(id, label, cell, chance, tries, biomes, minH, maxH, flatR, flatDiff, y, rotate, extra, build));
    }

    static int oceanCount(Terrain t, int x, int z, int d) {
        int n = 0;
        for (int i = 0; i < 8; i++)
            if (t.height(x + (int) (Math.cos(i * Math.PI / 4) * d), z + (int) (Math.sin(i * Math.PI / 4) * d)) < SEA) n++;
        return n;
    }

    static boolean riverNear(Terrain t, int x, int z, int d) {
        for (int i = 0; i < 8; i++)
            for (int k = 1; k <= 2; k++) {
                Biome b = t.biome(x + (int) (Math.cos(i * Math.PI / 4) * d * k / 2), z + (int) (Math.sin(i * Math.PI / 4) * d * k / 2));
                if (b == Biome.RIVER || b == Biome.FROZEN_RIVER) return true;
            }
        return false;
    }

    static boolean bridgeOk(Terrain t, int x, int z) {
        int a = t.height(x - 13, z), b = t.height(x + 13, z);
        return a >= SEA + 1 && b >= SEA + 1 && a <= SEA + 9 && b <= SEA + 9 && Math.abs(a - b) <= 3 && t.height(x, z) < SEA - 1;
    }

    static {
        reg("ruiny_fortu", "Ruiny fortu strażniczego", 416, 0.8, 24, bm(Biome.STONY_PEAKS, Biome.JAGGED_PEAKS, Biome.SNOWY_SLOPES, Biome.GROVE, Biome.FROZEN_PEAKS),
                110, 270, 7, 14, Y.SURFACE, true, null, Builders::fort);
        reg("schronisko_gorskie", "Schronisko górskie", 352, 0.8, 24, bm(Biome.SNOWY_SLOPES, Biome.GROVE, Biome.SNOWY_TAIGA, Biome.FROZEN_PEAKS),
                80, 260, 5, 6, Y.SURFACE, true, null, Builders::hut);
        reg("krasnoludzka_brama", "Krasnoludzka brama", 480, 0.7, 32, bm(Biome.STONY_PEAKS, Biome.JAGGED_PEAKS, Biome.FROZEN_PEAKS),
                120, 280, 8, 20, Y.SURFACE, true, null, Builders::dwarf);
        reg("lodowa_swiatynia", "Lodowa świątynia", 480, 0.7, 16, bm(Biome.SNOWY_PLAINS, Biome.SNOWY_TAIGA),
                64, 100, 6, 3, Y.SURFACE, true, null, Builders::ice);
        reg("chata_drwala", "Chata drwala", 320, 0.8, 12, bm(Biome.TAIGA, Biome.OLD_GROWTH_PINE_TAIGA, Biome.SNOWY_TAIGA, Biome.FOREST),
                64, 120, 5, 3, Y.SURFACE, true, null, Builders::lumber);
        reg("oboz_lowcow", "Obóz łowców", 352, 0.8, 12, bm(Biome.TAIGA, Biome.OLD_GROWTH_PINE_TAIGA, Biome.SNOWY_TAIGA),
                64, 120, 8, 3, Y.SURFACE, true, null, Builders::hunters);
        reg("domek_zielarki", "Domek zielarki", 352, 0.8, 12, bm(Biome.FOREST, Biome.BIRCH_FOREST, Biome.FLOWER_FOREST, Biome.MEADOW),
                64, 130, 6, 3, Y.SURFACE, true, null, Builders::herb);
        reg("wielkie_drzewo", "Wielkie drzewo", 416, 0.7, 12, bm(Biome.FOREST, Biome.DARK_FOREST, Biome.BIRCH_FOREST),
                64, 120, 4, 3, Y.SURFACE, true, null, Builders::bigtree);
        reg("wiatrak_farma", "Wiatrak z farmą", 352, 0.85, 10, bm(Biome.PLAINS, Biome.MEADOW),
                64, 110, 8, 3, Y.SURFACE, true, null, Builders::windmill);
        reg("ruiny_zamku", "Ruiny zamku", 512, 0.7, 24, bm(Biome.PLAINS, Biome.MEADOW, Biome.FOREST),
                70, 140, 12, 8, Y.SURFACE, true, null, Builders::castle);
        reg("mlyn_wodny", "Młyn wodny", 384, 0.8, 24, bm(Biome.PLAINS, Biome.FOREST, Biome.MEADOW, Biome.TAIGA, Biome.BIRCH_FOREST),
                SEA + 1, 110, 5, 3, Y.SURFACE, true, (t, x, z) -> riverNear(t, x, z, 16), Builders::watermill);
        reg("kamienny_most", "Kamienny most z wieżami", 448, 0.8, 40, bm(Biome.RIVER, Biome.FROZEN_RIVER),
                SEA - 9, SEA - 1, 0, 0, Y.BRIDGE, false, Struct::bridgeOk, Builders::bridge);
        reg("karawanseraj", "Karawanseraj z oazą", 480, 0.8, 12, bm(Biome.DESERT),
                64, 100, 9, 3, Y.SURFACE, true, null, Builders::caravan);
        reg("zasypana_swiatynia", "Zasypana świątynia", 480, 0.8, 12, bm(Biome.DESERT),
                64, 100, 7, 3, Y.SURFACE, true, null, Builders::temple);
        reg("oboz_nomadow", "Obóz nomadów", 352, 0.8, 12, bm(Biome.SAVANNA),
                64, 110, 8, 3, Y.SURFACE, true, null, Builders::nomad);
        reg("latarnia_morska", "Latarnia morska", 416, 0.8, 32, bm(Biome.BEACH, Biome.STONY_SHORE, Biome.SNOWY_BEACH),
                SEA, SEA + 8, 4, 5, Y.SURFACE, true, (t, x, z) -> oceanCount(t, x, z, 12) >= 3, Builders::lighthouse);
        reg("chata_wiedzmy", "Chata wiedźmy", 320, 0.9, 16, bm(Biome.SWAMP),
                SEA, SEA + 6, 5, 3, Y.SURFACE, true, null, Builders::witch);
        reg("zatopiony_statek", "Zatopiony statek", 320, 0.8, 12, bm(Biome.OCEAN, Biome.DEEP_OCEAN, Biome.WARM_OCEAN),
                20, SEA - 10, 8, 3, Y.SEAFLOOR, true, null, Builders::ship);
        reg("jaskinia_piratow", "Jaskinia piratów", 384, 0.8, 32, null,
                SEA + 2, SEA + 25, 6, 6, Y.SURFACE, true, (t, x, z) -> oceanCount(t, x, z, 26) >= 5, Builders::pirate);
        reg("wieza_maga", "Wieża maga (latająca wyspa)", Terrain.ACELL, 1.0, 1, null,
                0, 400, 0, 0, Y.ISLAND, true, null, Builders::mage);
    }

    public static Struct byId(String s) {
        String q = s.toLowerCase(Locale.ROOT);
        for (Struct st : ALL) if (st.id.equals(q)) return st;
        return null;
    }

    boolean valid(Terrain t, int x, int z) {
        Terrain.Col c = t.sample(x, z);
        int h = (int) Math.floor(c.h());
        if (h < minH || h > maxH) return false;
        if (biomes != null && !biomes.contains(t.biome(c))) return false;
        if (flatR > 0)
            for (int[] d : new int[][]{{flatR, flatR}, {-flatR, flatR}, {flatR, -flatR}, {-flatR, -flatR}})
                if (Math.abs(t.height(x + d[0], z + d[1]) - h) > flatDiff) return false;
        return extra == null || extra.test(t, x, z);
    }

    public List<Terrain.Pos> cands(Terrain t, int cx, int cz) {
        return t.cache(idx, cx, cz, () -> compute(t, cx, cz));
    }

    private List<Terrain.Pos> compute(Terrain t, int cx, int cz) {
        if (y == Y.ISLAND) return t.towerPositions(cx, cz);
        long hh = Terrain.mix(t.seed, idx * 1315423911L, cx, cz);
        if (Terrain.rnd(hh, 1) > chance) return List.of();
        int margin = 40, span = cell - 2 * margin;
        for (int k = 0; k < tries; k++) {
            int x = cx * cell + margin + (int) (Terrain.rnd(hh, 10 + 2 * k) * span);
            int z = cz * cell + margin + (int) (Terrain.rnd(hh, 11 + 2 * k) * span);
            if (valid(t, x, z)) return List.of(new Terrain.Pos(x, z));
        }
        return List.of();
    }

    int groundY(Terrain t, Terrain.Pos p) {
        switch (y) {
            case ISLAND: { int[] ir = t.islandAt(p.x(), p.z()); return ir == null ? 150 : ir[1]; }
            case BRIDGE: return Math.max(t.height(p.x() - 13, p.z()), t.height(p.x() + 13, p.z()));
            default: return t.height(p.x(), p.z());
        }
    }

    void place(Terrain t, LimitedRegion r, Terrain.Pos p) {
        if (y == Y.ISLAND && t.islandAt(p.x(), p.z()) == null) return;
        Random rr = new Random(Terrain.mix(t.seed, idx, p.x(), p.z()));
        build.build(new B(r, p.x(), groundY(t, p) + 1, p.z(), rr, rotate, id));
    }

    /** True if any structure anchor is within rad blocks (used to keep trees away). */
    public static boolean near(Terrain t, int x, int z, int rad) {
        for (Struct s : ALL) {
            int cx = Math.floorDiv(x, s.cell), cz = Math.floorDiv(z, s.cell);
            for (int dx = -1; dx <= 1; dx++)
                for (int dz = -1; dz <= 1; dz++)
                    for (Terrain.Pos p : s.cands(t, cx + dx, cz + dz))
                        if (Math.abs(p.x() - x) <= rad && Math.abs(p.z() - z) <= rad) return true;
        }
        return false;
    }

    /** Nearest structure position, or null if none within maxRadius blocks. */
    public static Terrain.Pos locate(Terrain t, Struct s, int px, int pz, int maxRadius) {
        int cx0 = Math.floorDiv(px, s.cell), cz0 = Math.floorDiv(pz, s.cell), maxRing = maxRadius / s.cell + 2;
        Terrain.Pos best = null;
        double bd = Double.MAX_VALUE;
        for (int ring = 0; ring <= maxRing; ring++) {
            for (int dx = -ring; dx <= ring; dx++)
                for (int dz = -ring; dz <= ring; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) continue;
                    for (Terrain.Pos p : s.cands(t, cx0 + dx, cz0 + dz)) {
                        double d = Math.hypot(p.x() - px, p.z() - pz);
                        if (d < bd) { bd = d; best = p; }
                    }
                }
            if (best != null && bd <= (ring - 1) * (double) s.cell) break;
        }
        return best != null && bd <= maxRadius ? best : null;
    }
}
