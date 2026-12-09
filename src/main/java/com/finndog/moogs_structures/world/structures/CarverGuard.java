package com.finndog.moogs_structures.world.structures;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import com.finndog.moogs_structures.utils.MixinUtils;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
//? if >=26.3 {
/*import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.chunk.CarverOutput;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import java.util.ArrayList;
import java.util.Map;
*///?}
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * The blocks of one chunk that the world's carvers (Nether caves, Overworld caves and canyons) leave alone: the
 * ground MSL structures keep for themselves ({@link GenericJigsawStructure#rowsKeptFromCarvers}). The carvers run
 * after the terrain and know nothing of structures, so a cave would otherwise cut away the ground a structure was
 * placed on, or that its terrain adaptation buried it in, and leave its pieces floating.
 *
 * <p>Round each piece it keeps a shape that reads as natural ground rather than a pasted-in block: up the piece's
 * sides, its footprint and a skirt that slopes in from {@link #SKIRT} blocks out at the piece's bottom; under it, a
 * plug with rounded corners that narrows by a block a row, so caves meet a sloped, rounded underside, down to at most
 * the structure's rows at the middle. Every edge is roughened by a small fixed noise of the block's position.
 *
 * <p>Every other block carves exactly as before, and a chunk no such structure reaches into gets no guard at all.
 * The shape depends only on the pieces and the block's position, and the structures a chunk touches are fixed before
 * carving starts, so the result is the same in any chunk order.
 */
public final class CarverGuard {

    private static final ThreadLocal<CarverGuard> CARVING = new ThreadLocal<>();

    /** How far past a piece's footprint the ground is kept at the piece's bottom, before the roughness. */
    static final int SKIRT = 3;
    /** How far the roughness moves an edge in or out, in blocks. */
    private static final double ROUGHNESS = 1.5;
    /** How many rows the deepest row of the plug may come up short of the structure's rows. */
    private static final double FLOOR_ROUGHNESS = 2.5;
    /** The size of the noise's cells, in blocks. */
    private static final int NOISE_CELL = 4;
    /** How far outside a piece's footprint anything is kept: the skirt and the furthest the roughness takes it. */
    public static final int REACH = SKIRT + 2;

    private final int chunkX;
    private final int chunkZ;
    /** Seven ints per box, in world blocks: min x, min z, max x, max z, bottom y, top y, and the rows of shaped ground
     * kept under it, or -1 for a box kept exactly as it is. */
    private final int[] boxes;

    private CarverGuard(ChunkPos pos, int[] boxes) {
        //? if <26.1.2 {
        this.chunkX = pos.x;
        this.chunkZ = pos.z;
        //?} else {
        /*this.chunkX = pos.x();
        this.chunkZ = pos.z();
        *///?}
        this.boxes = boxes;
    }

    /** What the carvers must leave in chunk {@code pos}, or null when no structure keeps anything there. */
    @Nullable
    public static CarverGuard of(StructureManager structureManager, ChunkPos pos) {
        //? if <26.3 {
        List<StructureStart> starts = structureManager.startsForStructure(pos, CarverGuard::guards);
        //?} else {
        /*List<StructureStart> starts = structureManager.startsForStructure(pos.x(), pos.z(), CarverGuard::guards);
        *///?}
        return from(pos, starts);
    }

    //? if >=26.3 {
    /*// The same, read while a chunk is carved or placed (26.3 hands the carvers no structure manager). Start chunks
    // the region can't reach are skipped rather than loaded; the chunk being carved reaches all of its own.
    @Nullable
    public static CarverGuard of(WorldGenRegion region, ChunkAccess chunk) {
        StructureManager structureManager = region.getLevel().structureManager();
        List<StructureStart> starts = new ArrayList<>();
        for (Map.Entry<Structure, LongSet> entry : chunk.getAllReferences().entrySet()) {
            if (!guards(entry.getKey())) {
                continue;
            }
            for (long reference : entry.getValue()) {
                int x = ChunkPos.getX(reference);
                int z = ChunkPos.getZ(reference);
                if (!region.hasChunk(x, z)) {
                    continue;
                }
                StructureStart start = structureManager.getStartForStructure(entry.getKey(), region.getChunk(x, z, ChunkStatus.STRUCTURE_STARTS));
                if (MixinUtils.isValidStart(start)) {
                    starts.add(start);
                }
            }
        }
        return from(chunk.getPos(), starts);
    }
    *///?}

    /** What the carvers must leave in chunk {@code pos} for these structure starts, or null when that is nothing. */
    @Nullable
    public static CarverGuard from(ChunkPos pos, List<StructureStart> starts) {
        if (starts.isEmpty()) {
            return null;
        }
        int minX = pos.getMinBlockX();
        int minZ = pos.getMinBlockZ();
        IntArrayList boxes = new IntArrayList();
        for (StructureStart start : starts) {
            if (!(start.getStructure() instanceof GenericJigsawStructure structure)) {
                continue;
            }
            int rows = structure.rowsKeptFromCarvers();
            for (StructurePiece piece : start.getPieces()) {
                BoundingBox box = piece.getBoundingBox();
                if (rows >= 0) {
                    add(boxes, box, rows, minX, minZ);
                }
                structure.keptFromCarvers(box, exact -> add(boxes, exact, -1, minX, minZ));
            }
        }
        return boxes.isEmpty() ? null : new CarverGuard(pos, boxes.toIntArray());
    }

    /** Adds a piece's shaped ground ({@code rows} 0 or more) or an exact box ({@code rows} -1) that reaches this chunk. */
    private static void add(IntArrayList boxes, BoundingBox box, int rows, int minX, int minZ) {
        int reach = rows < 0 ? 0 : REACH;
        if (box.maxX() + reach >= minX && box.minX() - reach <= minX + 15 && box.maxZ() + reach >= minZ && box.minZ() - reach <= minZ + 15) {
            boxes.addElements(boxes.size(), new int[]{box.minX(), box.minZ(), box.maxX(), box.maxZ(), box.minY(), box.maxY(), rows});
        }
    }

    private static boolean guards(Structure structure) {
        return structure instanceof GenericJigsawStructure generic && generic.keepsAnythingFromCarvers();
    }

    /** Whether the carvers must leave the block at {@code x} and {@code z} inside the chunk (0 to 15) and world height {@code y}. */
    public boolean keeps(int x, int y, int z) {
        int wx = this.chunkX * 16 + x;
        int wz = this.chunkZ * 16 + z;
        for (int i = 0; i < this.boxes.length; i += 7) {
            int rows = this.boxes[i + 6];
            int reach = rows < 0 ? 0 : REACH;
            if (wx >= this.boxes[i] - reach && wz >= this.boxes[i + 1] - reach && wx <= this.boxes[i + 2] + reach
                    && wz <= this.boxes[i + 3] + reach && y >= this.boxes[i + 4] - Math.max(rows, 0) && y <= this.boxes[i + 5]
                    && (rows < 0 || keepsAround(wx, y, wz, i))) {
                return true;
            }
        }
        return false;
    }

    /** Whether the piece at {@code i} keeps the block at world {@code wx}, {@code y}, {@code wz}, inside its outer bounds. */
    private boolean keepsAround(int wx, int y, int wz, int i) {
        int bottom = this.boxes[i + 4];
        // Block centres, against the footprint's outer edges.
        double px = wx + 0.5;
        double pz = wz + 0.5;
        double x0 = this.boxes[i];
        double z0 = this.boxes[i + 1];
        double x1 = this.boxes[i + 2] + 1;
        double z1 = this.boxes[i + 3] + 1;
        double rough = ROUGHNESS * noise(wx, y, wz, 0);
        double reach;
        if (y >= bottom) {
            // Up the sides: the whole footprint, and a skirt that slopes in to it.
            reach = Math.max(0, SKIRT - (y - bottom) + rough);
        } else {
            int depth = bottom - y;
            if (depth > this.boxes[i + 6] - FLOOR_ROUGHNESS * (noise(wx, 0, wz, 1) + 1) / 2) {
                return false;
            }
            reach = SKIRT - depth + rough;
        }
        if (reach >= 0) {
            // The footprint grown by reach, with rounded corners.
            double dx = Math.max(Math.max(x0 - px, px - x1), 0);
            double dz = Math.max(Math.max(z0 - pz, pz - z1), 0);
            return dx * dx + dz * dz <= reach * reach;
        }
        // The footprint shrunk by inset, its corners rounded with the same radius.
        double inset = -reach;
        double ix0 = x0 + inset;
        double iz0 = z0 + inset;
        double ix1 = x1 - inset;
        double iz1 = z1 - inset;
        if (px < ix0 || px > ix1 || pz < iz0 || pz > iz1) {
            return false;
        }
        double cx = Math.max(Math.max(ix0 + inset - px, px - (ix1 - inset)), 0);
        double cz = Math.max(Math.max(iz0 + inset - pz, pz - (iz1 - inset)), 0);
        return cx * cx + cz * cz <= inset * inset;
    }

    /** Smooth value noise from -1 to 1 over cells of {@link #NOISE_CELL} blocks, the same in every world. */
    private static double noise(int x, int y, int z, int salt) {
        int cx = Math.floorDiv(x, NOISE_CELL);
        int cy = Math.floorDiv(y, NOISE_CELL);
        int cz = Math.floorDiv(z, NOISE_CELL);
        double fx = smooth((x - cx * NOISE_CELL + 0.5) / NOISE_CELL);
        double fy = smooth((y - cy * NOISE_CELL + 0.5) / NOISE_CELL);
        double fz = smooth((z - cz * NOISE_CELL + 0.5) / NOISE_CELL);
        double c00 = lerp(fx, lattice(cx, cy, cz, salt), lattice(cx + 1, cy, cz, salt));
        double c10 = lerp(fx, lattice(cx, cy + 1, cz, salt), lattice(cx + 1, cy + 1, cz, salt));
        double c01 = lerp(fx, lattice(cx, cy, cz + 1, salt), lattice(cx + 1, cy, cz + 1, salt));
        double c11 = lerp(fx, lattice(cx, cy + 1, cz + 1, salt), lattice(cx + 1, cy + 1, cz + 1, salt));
        return lerp(fz, lerp(fy, c00, c10), lerp(fy, c01, c11));
    }

    private static double smooth(double t) {
        return t * t * (3 - 2 * t);
    }

    private static double lerp(double t, double a, double b) {
        return a + t * (b - a);
    }

    /** A fixed value from -1 to 1 for one corner of the noise's cells. */
    private static double lattice(int x, int y, int z, int salt) {
        long h = x * 0x9E3779B97F4A7C15L ^ y * 0xC2B2AE3D27D4EB4FL ^ z * 0x165667B19E3779F9L ^ salt * 0xD6E8FEB86659FD93L;
        h = (h ^ (h >>> 33)) * 0xFF51AFD7ED558CCDL;
        h = (h ^ (h >>> 33)) * 0xC4CEB9FE1A85EC53L;
        h ^= h >>> 33;
        return (h >>> 11) * 0x1.0p-53 * 2 - 1;
    }

    /** Called round the carving of one chunk, so the carvers can ask {@link #keepsWhileCarving}. */
    public static void startCarving(@Nullable CarverGuard guard) {
        CARVING.set(guard);
    }

    public static void stopCarving() {
        CARVING.remove();
    }

    /** The guard of the chunk being carved on this thread, or null. */
    @Nullable
    public static CarverGuard carving() {
        return CARVING.get();
    }

    /** Whether the chunk at {@code pos} that is being carved on this thread keeps the block at {@code x}, {@code y}, {@code z}. */
    public static boolean keepsWhileCarving(ChunkPos pos, int x, int y, int z) {
        CarverGuard guard = CARVING.get();
        //? if <26.1.2 {
        return guard != null && guard.chunkX == pos.x && guard.chunkZ == pos.z && guard.keeps(x, y, z);
        //?} else {
        /*return guard != null && guard.chunkX == pos.x() && guard.chunkZ == pos.z() && guard.keeps(x, y, z);
        *///?}
    }

    //? if >=26.3 {
    /*// The carvers' output, leaving out the blocks this guard keeps (the carvers hand it x and z inside the chunk).
    public CarverOutput guarding(CarverOutput output) {
        return new CarverOutput() {
            @Override
            public void carve(int x, int y, int z) {
                if (!CarverGuard.this.keeps(x & 15, y, z & 15)) {
                    output.carve(x, y, z);
                }
            }

            @Override
            public int minY() {
                return output.minY();
            }

            @Override
            public int maxY() {
                return output.maxY();
            }
        };
    }
    *///?}
}
