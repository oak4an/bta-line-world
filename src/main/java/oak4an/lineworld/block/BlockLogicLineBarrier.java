package oak4an.lineworld.block;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicTransparent;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;

/** Invisible, solid and permanent. The cursor passes through it. Modeled on BTA's nightly barrier. */
public final class BlockLogicLineBarrier extends BlockLogicTransparent {
    public BlockLogicLineBarrier(Block<?> block, Material material) {
        super(block, material);
    }

    @Override
    public boolean canCollideCheck(int data, boolean shouldCollideWithFluids) {
        return false;
    }

    @Override
    public int getPistonPushReaction(@NotNull World world, @NotNull TilePosc tilePos) {
        return 2;
    }
}
