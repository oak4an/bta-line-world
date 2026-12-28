package oak4an.lineworld.world;

import net.minecraft.core.block.BlockLogicPortal;
import net.minecraft.core.util.helper.DyeColor;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;

/** Builds arrival portals along the line. BTA's own builder may face across it, into the walls. */
public final class LinePortals {
    private LinePortals() {}

    public static void build(World world, int targetX, int targetY, DyeColor color,
                             BlockLogicPortal logic) {
        int minY = world.getWorldType().getMinPortalY() + 1;
        int maxY = world.getWorldType().getMaxPortalY() - 4;
        targetY = Math.max(minY, Math.min(maxY, targetY));
        int x = targetX;
        int y = targetY;

        search:
        for (int i = 0; i <= 32; i++) {
            int tryX = targetX + (i + 1) / 2 * (i % 2 == 0 ? -1 : 1);
            for (int j = 0; j <= 256; j++) {
                int tryY = targetY + (j + 1) / 2 * (j % 2 == 0 ? -1 : 1);
                if (tryY >= minY && tryY <= maxY && fits(world, tryX, tryY)) {
                    x = tryX;
                    y = tryY;
                    break search;
                }
            }
        }

        int frame = logic.portalFrame.id();
        world.noNeighborUpdate = true;
        for (int offset = -1; offset <= 2; offset++) {
            for (int up = -1; up <= 3; up++) {
                boolean border = offset == -1 || offset == 2 || up == -1 || up == 3;
                world.setBlockWithNotify(x + offset, y + up, 0, border ? frame : 0);
            }
        }
        logic.tryToCreatePortal(world, new TilePos(x, y, 0), color);
        world.noNeighborUpdate = false;

        // A ledge and headroom on both sides, so the traveller can step out.
        for (int side = -1; side <= 1; side += 2) {
            for (int offset = -1; offset <= 2; offset++) {
                if (!world.getBlockMaterial(x + offset, y - 1, side).isSolid()) {
                    world.setBlockWithNotify(x + offset, y - 1, side, frame);
                }
            }
            for (int offset = 0; offset <= 1; offset++) {
                for (int up = 0; up <= 2; up++) world.setBlockWithNotify(x + offset, y + up, side, 0);
            }
        }
    }

    private static boolean fits(World world, int x, int y) {
        for (int offset = -1; offset <= 2; offset++) {
            if (!world.getBlockMaterial(x + offset, y - 1, 0).isSolid()) return false;
            for (int up = 0; up <= 3; up++) {
                if (!world.isAirBlock(x + offset, y + up, 0)) return false;
            }
        }
        return true;
    }
}
