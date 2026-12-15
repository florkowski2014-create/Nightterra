package pl.nightterra;

import org.bukkit.block.Biome;
import org.bukkit.util.noise.SimplexOctaveGenerator;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/** Deterministic terrain, biomes and floating islands. Pure functions of (seed, x, z). */
public final class Terrain {
    public static final int SEA = 63;
    public static final int ACELL = 480;

    public record Col(double h, double c, double river, double mtn, double temp, double moist) {}
    public record Pos(int x, int z) {}
    private record CK(int idx, int cx, int cz) {}

    public static final List<Biome> USED = List.of(Biome.PLAINS, Biome.MEADOW, Biome.FOREST, Biome.BIRCH_FOREST,
            Biome.FLOWER_FOREST, Biome.DARK_FOREST, Biome.TAIGA, Biome.OLD_GROWTH_PINE_TAIGA, Biome.SNOWY_TAIGA,
            Biome.SNOWY_PLAINS, Biome.SWAMP, Biome.SAVANNA, Biome.DESERT, Biome.BADLANDS, Biome.RIVER,
            Biome.FROZEN_RIVER, Biome.BEACH, Biome.SNOWY_BEACH, Biome.STONY_SHORE, Biome.OCEAN, Biome.DEEP_OCEAN,
            Biome.FROZEN_OCEAN, Biome.WARM_OCEAN, Biome.FROZEN_PEAKS, Biome.JAGGED_PEAKS, Biome.STONY_PEAKS,
            Biome.SNOWY_SLOPES, Biome.GROVE);

    public static final class Island {
        public int x, z, y, r, thick;
        public boolean tower, fall;
        public int srcX, srcZ, srcY, fallX, fallZ, fallBottom;

        int[] range(Terrain t, int px, int pz) {
            double dx = px - x, dz = pz - z;
            double d = Math.sqrt(dx * dx + dz * dz) / (r * (1 + 0.38 * n(t.shape, px, pz)));
            if (d >= 1) return null;
            int top = y + (int) Math.round(4 * (1 - d * d) + 2.5 * n(t.hill, px, pz));
            double k = Math.pow(1 - d, 1.3);
            int bottom = y - 2 - (int) (thick * k) - (int) (Math.abs(n(t.stal, px, pz)) * 8 * k);
            return top > bottom ? new int[]{bottom, top} : null;
        }
    }

    final long seed;
    final SimplexOctaveGenerator cont, mtn, ridge, hill, temp, moist, river, warpX, warpZ, shape, stal, cavA, cavB, cavC, entr;
    private final Map<Long, List<Island>> arch = new ConcurrentHashMap<>();
    private final Map<CK, List<Pos>> candCache = new ConcurrentHashMap<>();

    public Terrain(long seed) {
        this.seed = seed;
        cont = gen(seed, 1, 4, 1500); mtn = gen(seed, 2, 3, 1100); ridge = gen(seed, 3, 4, 300);
        hill = gen(seed, 4, 4, 90); temp = gen(seed, 5, 2, 2200); moist = gen(seed, 6, 2, 1500);
        river = gen(seed, 7, 3, 900); warpX = gen(seed, 8, 2, 350); warpZ = gen(seed, 9, 2, 350);
        shape = gen(seed, 10, 2, 40); stal = gen(seed, 11, 2, 7);
        cavA = gen(seed, 12, 2, 55); cavB = gen(seed, 13, 2, 55); cavC = gen(seed, 14, 2, 70); entr = gen(seed, 15, 2, 120);
    }

    private static SimplexOctaveGenerator gen(long seed, int salt, int oct, double scale) {
        SimplexOctaveGenerator g = new SimplexOctaveGenerator(seed * 131 + salt, oct);
        g.setScale(1.0 / scale);
        return g;
    }

    static double n(SimplexOctaveGenerator g, double x, double z) {
        return Math.max(-1, Math.min(1, g.noise(x, z, 2.0, 0.5, true) * 1.5));
    }

    static double n3(SimplexOctaveGenerator g, int x, int y, int z) {
        return Math.max(-1, Math.min(1, g.noise(x, y, z, 2.0, 0.5, true) * 1.5));
    }

    static double smooth(double a, double b, double x) {
        double t = Math.max(0, Math.min(1, (x - a) / (b - a)));
        return t * t * (3 - 2 * t);
    }

    public static long mix(long a, long b, long c, long d) {
        long h = a * 0x9E3779B97F4A7C15L; h ^= h >>> 32;
        h += b * 0xC2B2AE3D27D4EB4FL; h ^= h >>> 29;
        h += c * 0x165667B19E3779F9L; h ^= h >>> 32;
        h += d * 0x27D4EB2F165667C5L; h ^= h >>> 31;
        h *= 0x94D049BB133111EBL; h ^= h >>> 29;
        return h;
    }

    public static double rnd(long h, int salt) {
        return (mix(h, salt, 0x51, 0x77) >>> 11) * (1.0 / (1L << 53));
    }

    public Col sample(int x, int z) {
        double ax = x + 80 * n(warpX, x, z), az = z + 80 * n(warpZ, x, z);
        double c = n(cont, ax, az);
        double land = smooth(-0.15, 0.1, c);
        double h = SEA + 6 + c * 45 + n(hill, x, z) * 9 * land;
        double m = smooth(0.0, 0.5, n(mtn, ax, az)) * smooth(-0.05, 0.25, c);
        double rg = 1 - Math.abs(n(ridge, ax, az));
        h += m * (28 + 175 * rg * rg);
        double t = (1 - smooth(0, 0.07, Math.abs(n(river, ax, az)))) * smooth(-0.05, 0.15, c);
        double target = SEA - 3 + m * 60;
        if (h > target) h -= (h - target) * t * t;
        h = Math.min(h, 300);
        return new Col(h, c, t, m, n(temp, x, z), n(moist, x, z));
    }

    public int height(int x, int z) { return (int) Math.floor(sample(x, z).h()); }

    public Biome biome(int x, int z) { return biome(sample(x, z)); }

    public Biome biome(Col s) {
        int h = (int) Math.floor(s.h());
        double tp = s.temp() - Math.max(0, h - 100) / 160.0, ms = s.moist();
        if (s.river() > 0.5 && h <= SEA + 1 && s.c() > -0.1) return tp < -0.3 ? Biome.FROZEN_RIVER : Biome.RIVER;
        if (h < SEA) {
            if (h < SEA - 28) return Biome.DEEP_OCEAN;
            return tp < -0.45 ? Biome.FROZEN_OCEAN : tp > 0.45 ? Biome.WARM_OCEAN : Biome.OCEAN;
        }
        if (h <= SEA + 2 && s.c() < -0.06)
            return tp < -0.4 ? Biome.SNOWY_BEACH : s.mtn() > 0.2 ? Biome.STONY_SHORE : Biome.BEACH;
        if (h >= 190) return tp < -0.15 ? Biome.FROZEN_PEAKS : tp < 0.2 ? Biome.JAGGED_PEAKS : Biome.STONY_PEAKS;
        if (h >= 140 && s.mtn() > 0.3)
            return tp < -0.1 ? Biome.SNOWY_SLOPES : tp < 0.25 ? Biome.GROVE : Biome.STONY_PEAKS;
        if (tp < -0.35) return ms > -0.05 ? Biome.SNOWY_TAIGA : Biome.SNOWY_PLAINS;
        if (tp < 0.0)
            return ms > 0.45 ? Biome.OLD_GROWTH_PINE_TAIGA : ms > 0.1 ? Biome.TAIGA : ms < -0.3 ? Biome.MEADOW : Biome.PLAINS;
        if (tp < 0.4) {
            if (h <= SEA + 4 && ms > 0.2) return Biome.SWAMP;
            if (ms > 0.55) return Biome.DARK_FOREST;
            if (ms > 0.35) return Biome.BIRCH_FOREST;
            if (ms > 0.18) return Biome.FOREST;
            if (ms > 0.1) return Biome.FLOWER_FOREST;
            return h > 85 ? Biome.MEADOW : Biome.PLAINS;
        }
        if (ms < -0.5 && tp > 0.55) return Biome.BADLANDS;
        if (ms < -0.1) return Biome.DESERT;
        return Biome.SAVANNA;
    }

    /** 3D caves: spaghetti tunnels + big caverns, rare surface entrances. */
    public boolean carve(int x, int y, int z, int h) {
        if (y > h) return false;
        boolean tunnel = Math.abs(n3(cavA, x, y, z)) < 0.08 && Math.abs(n3(cavB, x, y, z)) < 0.08;
        boolean cheese = !tunnel && y < 40 && y < h - 10 && n3(cavC, x, y, z) > 0.72;
        if (!tunnel && !cheese) return false;
        if (tunnel && y > h - 8) return h > SEA + 3 && n(entr, x, z) > 0.45;
        return true;
    }

    // ---------- floating islands ----------
    List<Island> archipelago(int ax, int az) {
        return arch.computeIfAbsent(((long) ax << 32) ^ (az & 0xffffffffL), k -> makeArch(ax, az));
    }

    private List<Island> makeArch(int ax, int az) {
        long hh = mix(seed, ax, az, 0xA11CE);
        List<Island> out = new ArrayList<>();
        if (rnd(hh, 1) > 0.5) return out;
        int cx = ax * ACELL + 130 + (int) (rnd(hh, 2) * (ACELL - 260));
        int cz = az * ACELL + 130 + (int) (rnd(hh, 3) * (ACELL - 260));
        int count = 3 + (int) (rnd(hh, 4) * 4);
        for (int i = 0; i < count; i++) {
            Island is = new Island();
            double ang = rnd(hh, 10 + i) * Math.PI * 2, dist = i == 0 ? 0 : 55 + rnd(hh, 30 + i) * 85;
            is.x = cx + (int) (Math.cos(ang) * dist);
            is.z = cz + (int) (Math.sin(ang) * dist);
            is.r = i == 0 ? 34 + (int) (rnd(hh, 50) * 14) : 20 + (int) (rnd(hh, 50 + i) * 26);
            is.thick = 14 + (int) (is.r * 0.7);
            is.y = Math.min(Math.max(155 + (int) (rnd(hh, 70 + i) * 40), height(is.x, is.z) + 45), 285);
            is.tower = i == 0 && rnd(hh, 90) < 0.6;
            if (rnd(hh, 100 + i) < 0.22) computeFall(is, rnd(hh, 120 + i) * Math.PI * 2);
            out.add(is);
        }
        return out;
    }

    private void computeFall(Island is, double ang) {
        for (double s = 0.5; s < 1.7; s += 0.02) {
            int x = is.x + (int) Math.round(Math.cos(ang) * s * is.r), z = is.z + (int) Math.round(Math.sin(ang) * s * is.r);
            int[] rg = is.range(this, x, z);
            if (rg != null) { is.srcX = x; is.srcZ = z; is.srcY = rg[1]; }
            else if (s > 0.6 && is.srcY != 0) {
                is.fallX = x; is.fallZ = z; is.fallBottom = is.y - is.thick - 16; is.fall = true;
                return;
            }
        }
    }

    public List<Island> islandsForChunk(int cx, int cz) {
        int x0 = cx << 4, z0 = cz << 4;
        List<Island> out = new ArrayList<>();
        for (int ax = Math.floorDiv(x0 - 90, ACELL); ax <= Math.floorDiv(x0 + 105, ACELL); ax++)
            for (int az = Math.floorDiv(z0 - 90, ACELL); az <= Math.floorDiv(z0 + 105, ACELL); az++)
                for (Island is : archipelago(ax, az)) {
                    int ext = (int) (is.r * 1.4) + 3;
                    if (is.x + ext >= x0 && is.x - ext <= x0 + 15 && is.z + ext >= z0 && is.z - ext <= z0 + 15) out.add(is);
                }
        return out;
    }

    public static int[] range(Terrain t, List<Island> list, int x, int z) {
        int[] best = null;
        for (Island is : list) {
            int[] r = is.range(t, x, z);
            if (r == null) continue;
            if (best == null) best = r;
            else { best[0] = Math.min(best[0], r[0]); best[1] = Math.max(best[1], r[1]); }
        }
        return best;
    }

    public int[] islandAt(int x, int z) { return range(this, islandsForChunk(x >> 4, z >> 4), x, z); }

    public List<Pos> towerPositions(int ax, int az) {
        List<Pos> out = new ArrayList<>();
        for (Island is : archipelago(ax, az)) if (is.tower) out.add(new Pos(is.x, is.z));
        return out;
    }

    public List<Pos> cache(int idx, int cx, int cz, Supplier<List<Pos>> f) {
        return candCache.computeIfAbsent(new CK(idx, cx, cz), k -> f.get());
    }

    /** Nearest block (on a 48-block grid) whose biome matches; null if none within maxR. */
    public Pos locateBiome(Biome target, int px, int pz, int maxR) {
        final int step = 48;
        for (int r = 0; r <= maxR; r += step) {
            Pos best = null; double bd = Double.MAX_VALUE;
            for (int i = -r; i <= r; i += step) {
                int[][] pts = r == 0 ? new int[][]{{px, pz}}
                        : new int[][]{{px + i, pz - r}, {px + i, pz + r}, {px - r, pz + i}, {px + r, pz + i}};
                for (int[] p : pts) {
                    if (biome(p[0], p[1]) != target) continue;
                    double d = Math.hypot(p[0] - px, p[1] - pz);
                    if (d < bd) { bd = d; best = new Pos(p[0], p[1]); }
                }
                if (r == 0) break;
            }
            if (best != null) return best;
        }
        return null;
    }
}
