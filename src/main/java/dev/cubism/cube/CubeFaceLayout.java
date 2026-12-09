package dev.cubism.cube;

import java.util.Objects;
import net.minecraft.world.level.ChunkPos;

/**
 * The loader- and Minecraft-independent part of Cubism's six-face storage layout.
 *
 * <p>Each face occupies an upright wedge in a separate X strip. This class keeps
 * the exact face order, rotations, block-coordinate transforms, ownership tie
 * breaks and seam motion used by the upstream layout. Chunk management, world
 * access, networking, space storage and structure folding remain in the
 * Minecraft-facing {@code SeamLayout} adapter, which is not yet ported.
 */
public final class CubeFaceLayout {
    public enum Face {
        UP, EAST, DOWN, WEST, SOUTH, NORTH
    }

    public record BlockPosition(int x, int y, int z) {
    }

    public record Position(double x, double y, double z) {
    }

    private static final Face[] FACES = Face.values();

    // Row-major matrices that rotate the local UP-face frame onto each face.
    private static final int[][] ROTATIONS = {
        { 1,  0,  0,  0,  1,  0,  0,  0,  1}, // UP
        { 0,  1,  0, -1,  0,  0,  0,  0,  1}, // EAST
        {-1,  0,  0,  0, -1,  0,  0,  0,  1}, // DOWN
        { 0, -1,  0,  1,  0,  0,  0,  0,  1}, // WEST
        { 1,  0,  0,  0,  0, -1,  0,  1,  0}, // SOUTH
        { 1,  0,  0,  0,  0,  1,  0, -1,  0}  // NORTH
    };

    private final int radius;
    private final int centerY;
    private final int openHeight;
    private final int spacing;

    /**
     * @param radius half-width of the cube face in blocks
     * @param centerY storage Y of the cube center
     * @param openHeight open space stored above a face's surface
     */
    public CubeFaceLayout(int radius, int centerY, int openHeight) {
        if (radius <= 0) {
            throw new IllegalArgumentException("radius must be positive");
        }
        if (openHeight < 0) {
            throw new IllegalArgumentException("openHeight cannot be negative");
        }
        this.radius = radius;
        this.centerY = centerY;
        this.openHeight = openHeight;
        this.spacing = (Math.floorDiv(radius + openHeight, 16) + 1) * 32;
    }

    public int radius() {
        return this.radius;
    }

    public int centerY() {
        return this.centerY;
    }

    public int openHeight() {
        return this.openHeight;
    }

    public int spacing() {
        return this.spacing;
    }

    public int offsetX(int faceIndex) {
        checkFace(faceIndex);
        return faceIndex * this.spacing;
    }

    public int offsetX(Face face) {
        return this.offsetX(indexOf(face));
    }

    public static int indexOf(Face face) {
        Objects.requireNonNull(face, "face");
        return face.ordinal();
    }

    public static Face faceAtIndex(int faceIndex) {
        checkFace(faceIndex);
        return FACES[faceIndex];
    }

    public static int[] rotation(int faceIndex) {
        checkFace(faceIndex);
        return ROTATIONS[faceIndex].clone();
    }

    /** Storage X strip index, clamped to one of the six face strips. */
    public int faceIndexAt(int storageX) {
        int index = Math.floorDiv(storageX + this.spacing / 2, this.spacing);
        return clamp(index, 0, FACES.length - 1);
    }

    public boolean inRegion(int storageX, int storageZ) {
        int index = Math.floorDiv(storageX + this.spacing / 2, this.spacing);
        return index >= 0 && index < FACES.length && Math.abs((long) storageZ) < this.spacing / 2L;
    }

    /** Returns -1 for storage outside all six face strips. */
    public int regionAt(int storageX, int storageZ) {
        return this.inRegion(storageX, storageZ) ? this.faceIndexAt(storageX) : -1;
    }

    /**
     * Upstream seam layout rule: a face is stored as an upright pyramid wedge.
     * Chunks below this floor are outside the useful face volume and need not
     * generate terrain or biome samples. The returned value is section-aligned.
     *
     * @return Integer.MIN_VALUE when the chunk does not belong to a face strip
     */
    public int generationFloor(ChunkPos pos) {
        int middleX = pos.getMiddleBlockX();
        int middleZ = pos.getMiddleBlockZ();
        if (!this.inRegion(middleX, middleZ)) {
            return Integer.MIN_VALUE;
        }

        int offset = this.offsetX(this.faceIndexAt(middleX));
        int across = Math.max(
            distanceFromZero(pos.getMinBlockX() - offset, pos.getMaxBlockX()),
            distanceFromZero(pos.getMinBlockZ(), pos.getMaxBlockZ())
        );
        return Math.floorDiv(this.centerY + across - WEDGE_FLOOR_MARGIN, 16) * 16;
    }

    /** Compatibility overload for callers that already hold inclusive chunk bounds. */
    public int generationFloor(int minBlockX, int maxBlockX, int minBlockZ, int maxBlockZ) {
        int middleX = minBlockX + (maxBlockX - minBlockX) / 2;
        int middleZ = minBlockZ + (maxBlockZ - minBlockZ) / 2;
        if (!this.inRegion(middleX, middleZ)) {
            return Integer.MIN_VALUE;
        }
        int offset = this.offsetX(this.faceIndexAt(middleX));
        int across = Math.max(
            distanceFromZero(minBlockX - offset, maxBlockX),
            distanceFromZero(minBlockZ, maxBlockZ)
        );
        return Math.floorDiv(this.centerY + across - WEDGE_FLOOR_MARGIN, 16) * 16;
    }

    /**
     * Returns true when all four chunk-column corners lie outside the face
     * storage strips. Such a chunk contains no part of any upright face wedge.
     */
    public boolean emptyChunk(ChunkPos pos) {
        return !this.inRegion(pos.getMinBlockX(), pos.getMinBlockZ())
            && !this.inRegion(pos.getMaxBlockX(), pos.getMinBlockZ())
            && !this.inRegion(pos.getMinBlockX(), pos.getMaxBlockZ())
            && !this.inRegion(pos.getMaxBlockX(), pos.getMaxBlockZ());
    }

    /** Compatibility overload for callers that already hold inclusive chunk bounds. */
    public boolean emptyChunk(int minBlockX, int maxBlockX, int minBlockZ, int maxBlockZ) {
        return !this.inRegion(minBlockX, minBlockZ)
            && !this.inRegion(maxBlockX, minBlockZ)
            && !this.inRegion(minBlockX, maxBlockZ)
            && !this.inRegion(maxBlockX, maxBlockZ);
    }

    /**
     * Collects the chunks on the other face wedges that are visible from a
     * position on this face. The test is performed in each candidate face's
     * upright storage frame, where the viewer is just outside that face's
     * wedge. Chunk boxes, rather than chunk centers, are used for distance.
     *
     * <p>The extra crossing lead preloads the faces behind the next face so a
     * player does not cross an edge before those chunks have arrived.
     */
    public void collectNeighborChunks(int storageX, int storageY, int storageZ, int viewDistance, java.util.Set<Long> out) {
        if (viewDistance < 0) {
            return;
        }
        int region = this.regionAt(storageX, storageZ);
        int face = region < 0 ? this.faceIndexAt(storageX) : region;
        BlockPosition cubePosition = this.toCube(face, storageX, storageY, storageZ);
        int[] cube = {cubePosition.x(), cubePosition.y(), cubePosition.z()};
        this.collectAround(face, cube, viewDistance, out);

        // The opposite face is only close near the core. Other faces begin
        // loading early when they are behind the face the player is about to
        // cross into.
        for (int neighbor = 0; neighbor < FACES.length; neighbor++) {
            if (neighbor != face && neighbor != OPPOSITE_FACES[face]
                && this.edgeDistance(neighbor, cube) < CROSSING_LEAD) {
                this.collectAround(neighbor, cube, viewDistance, out);
            }
        }
    }

    private static final int CROSSING_LEAD = 96;
    private static final int[] OPPOSITE_FACES = {2, 3, 0, 1, 5, 4};

    /** Same stable packed X/Z representation used by ChunkPos, without a Minecraft dependency. */
    private static long packChunk(int chunkX, int chunkZ) {
        return (long) chunkX & 0xffffffffL | (long) chunkZ << 32;
    }

    private int edgeDistance(int face, int[] cube) {
        int[] rotation = ROTATIONS[face];
        int normalX = rotation[1];
        int normalY = rotation[4];
        int normalZ = rotation[7];
        return this.radius - (normalX * cube[0] + normalY * (cube[1] - this.centerY) + normalZ * cube[2]);
    }

    private void collectAround(int viewerFace, int[] cube, int viewDistance, java.util.Set<Long> out) {
        int[] viewer = new int[3];
        int reach = viewDistance * 16;
        int top = CubePlanetMath.BUILD_TOP_Y;
        int half = this.spacing / 2;
        long reachSquared = (long) reach * reach;

        for (int face = 0; face < FACES.length; face++) {
            if (viewerFace != -1 && face == viewerFace) {
                continue;
            }
            BlockPosition storage = this.toStorage(face, cube[0], cube[1], cube[2]);
            viewer[0] = storage.x();
            viewer[1] = storage.y();
            viewer[2] = storage.z();

            int offset = this.offsetX(face);
            int minChunkX = Math.floorDiv(Math.max(viewer[0] - reach, offset - half), 16);
            int maxChunkX = Math.floorDiv(Math.min(viewer[0] + reach, offset + half - 1), 16);
            int minChunkZ = Math.floorDiv(Math.max(viewer[2] - reach, -half), 16);
            int maxChunkZ = Math.floorDiv(Math.min(viewer[2] + reach, half - 1), 16);

            for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
                for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                    int middleX = chunkX * 16 + 8;
                    int middleZ = chunkZ * 16 + 8;
                    long dx = Math.max(0, Math.abs(viewer[0] - middleX) - 8);
                    long dz = Math.max(0, Math.abs(viewer[2] - middleZ) - 8);
                    int floor = this.centerY + Math.max(Math.abs(middleX - offset), Math.abs(middleZ)) - 8;
                    long dy = viewer[1] - Math.clamp(viewer[1], floor, top);
                    if (dx * dx + dy * dy + dz * dz <= reachSquared) {
                        out.add(packChunk(chunkX, chunkZ));
                    }
                }
            }
        }
    }

    private static final int WEDGE_FLOOR_MARGIN = 16;

    private static int distanceFromZero(int min, int max) {
        return min > 0 ? min : max < 0 ? -max : 0;
    }

    /** Maps a block position in one face's storage frame to the shared cube frame. */
    public BlockPosition toCube(int faceIndex, int storageX, int storageY, int storageZ) {
        checkFace(faceIndex);
        int[] m = ROTATIONS[faceIndex];
        int x = storageX - this.offsetX(faceIndex);
        int y = storageY - this.centerY;
        return new BlockPosition(
            m[0] * x + m[1] * y + m[2] * storageZ,
            m[3] * x + m[4] * y + m[5] * storageZ + this.centerY,
            m[6] * x + m[7] * y + m[8] * storageZ
        );
    }

    /** Maps a cube block position into the storage frame of the requested face. */
    public BlockPosition toStorage(int faceIndex, int cubeX, int cubeY, int cubeZ) {
        checkFace(faceIndex);
        int[] m = ROTATIONS[faceIndex];
        int y = cubeY - this.centerY;
        return new BlockPosition(
            m[0] * cubeX + m[3] * y + m[6] * cubeZ + this.offsetX(faceIndex),
            m[1] * cubeX + m[4] * y + m[7] * cubeZ + this.centerY,
            m[2] * cubeX + m[5] * y + m[8] * cubeZ
        );
    }

    /** A cube position belongs to the face whose normal-axis magnitude is greatest. */
    public int ownerFace(int cubeX, int cubeY, int cubeZ) {
        return dominantFace(cubeX, cubeY - this.centerY, cubeZ);
    }

    /** True when a storage block lies in the wedge owned by the face strip containing it. */
    public boolean insideWedge(int storageX, int storageY, int storageZ) {
        int face = this.regionAt(storageX, storageZ);
        if (face < 0) {
            return false;
        }
        BlockPosition cube = this.toCube(face, storageX, storageY, storageZ);
        return this.ownerFace(cube.x(), cube.y(), cube.z()) == face;
    }

    /** Signed storage-space distance past the wedge diagonal; values above zero are outside the wedge. */
    public double pastWedge(int faceIndex, double storageX, double storageY, double storageZ) {
        checkFace(faceIndex);
        return Math.max(
            Math.abs(storageX - this.offsetX(faceIndex) - 0.5), Math.abs(storageZ - 0.5)
        ) - (storageY - this.centerY - 0.5);
    }

    /**
     * Returns the face crossed into, or -1 while the position remains inside the wedge
     * or within {@code margin} blocks of its diagonal.
     */
    public int crossingFace(double storageX, double storageY, double storageZ, double margin) {
        int blockX = floor(storageX);
        int blockZ = floor(storageZ);
        if (!this.inRegion(blockX, blockZ)) {
            return -1;
        }
        int face = this.faceIndexAt(blockX);
        if (this.pastWedge(face, storageX, storageY, storageZ) <= margin) {
            return -1;
        }
        double cx = storageX - this.offsetX(face) - 0.5;
        double cy = storageY - this.centerY - 0.5;
        double cz = storageZ - 0.5;
        int[] m = ROTATIONS[face];
        int owner = dominantFace(
            m[0] * cx + m[1] * cy + m[2] * cz,
            m[3] * cx + m[4] * cy + m[5] * cz,
            m[6] * cx + m[7] * cy + m[8] * cz
        );
        return owner == face ? -1 : owner;
    }

    /**
     * The 90-degree rigid motion from one face's storage frame to another.
     * Returns row-major 3x3 rotation followed by XYZ translation. The returned
     * array is a fresh copy and may be changed by the caller.
     */
    public int[] motion(int fromFace, int toFace) {
        checkFace(fromFace);
        checkFace(toFace);
        int[] a = ROTATIONS[toFace];
        int[] b = ROTATIONS[fromFace];
        int[] motion = new int[12];
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                int sum = 0;
                for (int k = 0; k < 3; k++) {
                    sum += a[k * 3 + row] * b[k * 3 + column];
                }
                motion[row * 3 + column] = sum;
            }
        }
        int[] from = {this.offsetX(fromFace), this.centerY, 0};
        int[] to = {this.offsetX(toFace), this.centerY, 0};
        for (int row = 0; row < 3; row++) {
            int translation = to[row];
            int rowSum = 0;
            for (int column = 0; column < 3; column++) {
                int coefficient = motion[row * 3 + column];
                translation -= coefficient * from[column];
                rowSum += coefficient;
            }
            motion[9 + row] = rowSum < 0 ? translation + 1 : translation;
        }
        return motion;
    }

    /** Applies {@link #motion(int, int)} to a continuous position. */
    public Position move(int fromFace, int toFace, double x, double y, double z) {
        int[] m = this.motion(fromFace, toFace);
        return new Position(
            m[0] * x + m[1] * y + m[2] * z + m[9],
            m[3] * x + m[4] * y + m[5] * z + m[10],
            m[6] * x + m[7] * y + m[8] * z + m[11]
        );
    }

    public boolean sharesSeam(int face, int other) {
        checkFace(face);
        checkFace(other);
        return face != other && this.motion(face, other)[4] != -1;
    }

    private static int dominantFace(double x, double y, double z) {
        double ax = Math.abs(x);
        double ay = Math.abs(y);
        double az = Math.abs(z);
        if (ay >= ax && ay >= az) {
            return y >= 0.0 ? indexOf(Face.UP) : indexOf(Face.DOWN);
        }
        if (ax >= az) {
            return x > 0.0 ? indexOf(Face.EAST) : indexOf(Face.WEST);
        }
        return z > 0.0 ? indexOf(Face.SOUTH) : indexOf(Face.NORTH);
    }

    private static int floor(double value) {
        return (int) Math.floor(value);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static void checkFace(int faceIndex) {
        if (faceIndex < 0 || faceIndex >= FACES.length) {
            throw new IndexOutOfBoundsException("Invalid face index: " + faceIndex);
        }
    }
}
