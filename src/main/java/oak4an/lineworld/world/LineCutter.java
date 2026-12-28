package oak4an.lineworld.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.LightLayer;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.chunk.ChunkSection;
import net.minecraft.core.world.pos.ChunkTilePos;
import oak4an.lineworld.block.LineBarrier;
import org.joml.primitives.AABBd;

/**
 * The line is z = -1..1, so it lies in chunk rows -1 and 0. Only row -1 is
 * decorated (its features are offset by +8 and reach z = -8..8). A column of the
 * line is cut once the two row -1 chunks that can write to it are decorated,
 * which happens once, so blocks the player builds later are never removed.
 */
public final class LineCutter {
    private static final int HEIGHT = 256;

    /**
     * Row -1 chunks whose decoration is still running. BTA flags a chunk as populated
     * before decorating it, and decorating can populate a neighbor in the middle.
     */
    private static final Set<Chunk> DECORATING = Collections.newSetFromMap(new IdentityHashMap<>());

    private LineCutter() {}

    public static void beforeDecoration(Chunk chunk) {
        DECORATING.add(chunk);
    }

    public static boolean isLineRow(int chunkZ) {
        return chunkZ == -1 || chunkZ == 0;
    }

    /** Removes every block of the chunk that is outside z = -1..1. */
    public static void cut(Chunk chunk) {
        cut(chunk, false);
    }

    private static void cut(Chunk chunk, boolean walls) {
        int worldZ = chunk.pos.z() * 16;
        chunk.tileEntityMap.keySet().removeIf(pos -> {
            int z = worldZ + (pos.z() & 15);
            return z < -1 || z > 1;
        });
        for (int localZ = 0; localZ < 16; localZ++) {
            int z = worldZ + localZ;
            if (z >= -1 && z <= 1) continue;
            // Write to the sections directly: Chunk's setters queue a light update per block.
            for (int y = 0; y < HEIGHT; y++) {
                ChunkSection section = chunk.getSection(y >> 4);
                if (section.blocks == null) continue;
                for (int x = 0; x < 16; x++) {
                    section.setBlock(x, y & 15, localZ, 0);
                    section.setData(x, y & 15, localZ, 0);
                    // Forget the glow of removed lava.
                    chunk.setLightLevel(LightLayer.Block, new ChunkTilePos(x, y, localZ), 0);
                }
            }
        }
        if (walls) {
            // z = -2 is local 14 of row -1; z = 2 is local 2 of row 0.
            buildWall(chunk, chunk.pos.z() == -1 ? 14 : 2);
        }
        chunk.recalcHeightmapAndLightmap();
        chunk.setChunkModified();
    }

    private static void buildWall(Chunk chunk, int localZ) {
        int barrier = LineBarrier.block().id();
        for (int y = 0; y < HEIGHT; y++) {
            ChunkSection section = chunk.getSection(y >> 4);
            for (int x = 0; x < 16; x++) section.setBlock(x, y & 15, localZ, barrier);
        }
    }

    /** Called after the row -1 chunk at chunkX has been decorated. */
    public static void afterDecoration(World world, Chunk chunk) {
        DECORATING.remove(chunk);
        int chunkX = chunk.pos.x();
        if (isDecorated(world, chunkX - 1)) cutColumn(world, chunkX);
        if (isDecorated(world, chunkX + 1)) cutColumn(world, chunkX + 1);
    }

    private static boolean isDecorated(World world, int chunkX) {
        if (!world.getChunkProvider().isChunkLoaded(chunkX, -1)) return false;
        Chunk chunk = world.getChunkProvider().provideChunk(chunkX, -1);
        return chunk.isTerrainPopulated && !DECORATING.contains(chunk);
    }

    /** Animals and dropped items outside the line would all fall at once and lag the game. */
    private static void removeOutsideEntities(World world, Chunk chunk) {
        int x = chunk.pos.x() * 16;
        int z = chunk.pos.z() * 16;
        List<Entity> entities = new ArrayList<>();
        chunk.getEntitiesWithin((Entity) null, new AABBd(x, 0, z, x + 16, HEIGHT, z + 16), entities);
        for (Entity entity : entities) {
            if (!(entity instanceof Player) && (entity.z < -1 || entity.z >= 2)) entity.remove();
        }
    }

    private static void cutColumn(World world, int chunkX) {
        for (int chunkZ = -1; chunkZ <= 0; chunkZ++) {
            if (world.getChunkProvider().isChunkLoaded(chunkX, chunkZ)) {
                Chunk chunk = world.getChunkProvider().provideChunk(chunkX, chunkZ);
                removeOutsideEntities(world, chunk);
                cut(chunk, LineWorldTypes.isWalled(world.getWorldType()));
            }
        }
        // Let light reach caves and overhangs from the newly opened sides.
        for (LightLayer layer : new LightLayer[] {LightLayer.Sky, LightLayer.Block}) {
            world.scheduleLightingUpdate(layer, chunkX * 16, 0, -1, chunkX * 16 + 15, 127, 1);
        }
        world.markBlocksDirty(chunkX * 16, 0, -16, chunkX * 16 + 15, HEIGHT - 1, 15);
    }
}
