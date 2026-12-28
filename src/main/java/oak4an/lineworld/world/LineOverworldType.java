package oak4an.lineworld.world;

import net.minecraft.core.block.Block;
import net.minecraft.core.world.World;
import net.minecraft.core.world.biome.Biome;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.type.overworld.WorldTypeOverworld;

/** BTA's spawn search wanders in X and Z and could end up in the void, so search along the line. */
public final class LineOverworldType extends WorldTypeOverworld {
    private static final int SEARCH_DISTANCE = 2000;

    LineOverworldType(Properties properties) {
        super(properties);
    }

    @Override
    public void getInitialSpawnLocation(World world, Biome startingBiome) {
        TilePos ground = new TilePos();
        for (int step = 0; step <= SEARCH_DISTANCE * 2; step++) {
            // 0, 4, -4, 8, -8, ...
            int x = (step + 1) / 2 * (step % 2 == 0 ? -4 : 4);
            world.getChunkProvider().provideChunk(x >> 4, 0);
            ground.x = x;
            ground.z = 0;
            ground.y = world.getHeightValue(x, 0) - 1;
            if (ground.y <= 0) continue;

            Block<?> block = world.getBlockType(ground);
            if (block != null && !block.getMaterial().isLiquid()) {
                world.getLevelData().getSpawnPos().set(ground);
                return;
            }
        }
        world.getLevelData().getSpawnPos().set(0, 100, 0);
    }

    @Override
    public void getRespawnLocation(World world) {
        int x = world.getLevelData().getSpawnPos().x();
        int z = world.getLevelData().getSpawnPos().z();
        // The player may have dug out the spawn column.
        if (z < -1 || z > 1 || world.getHeightValue(x, z) <= 0) {
            boolean searching = world.findingSpawnPoint;
            world.findingSpawnPoint = true;
            this.getInitialSpawnLocation(world, null);
            world.findingSpawnPoint = searching;
        }
    }
}
