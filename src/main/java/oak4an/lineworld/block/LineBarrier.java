package oak4an.lineworld.block;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.material.Materials;
import net.minecraft.core.block.tag.BlockTags;
import net.minecraft.core.sound.BlockSounds;

public final class LineBarrier {
    /** The ID BTA's nightly uses for its barrier, so walls should carry over to the official one. */
    private static final int ID = 262;

    private static Block<?> block;

    private LineBarrier() {}

    public static void register() {
        if (block != null) return;
        // A later BTA with its own barrier already owns this ID: use that one.
        block = Blocks.blocksList[ID];
        if (block != null) return;

        block = Blocks.register("lineworld.barrier", "lineworld:block/barrier", ID,
                b -> new BlockLogicLineBarrier(b, Materials.STONE))
            .withSound(BlockSounds.STONE)
            .withSetUnbreakable()
            .withBlastResistance(6000000.0F)
            .withLightBlock(0)
            .withTags(BlockTags.NOT_IN_CREATIVE_MENU, BlockTags.PREVENT_MOB_SPAWNS);
    }

    public static Block<?> block() {
        return block;
    }
}
