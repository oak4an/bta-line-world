package oak4an.lineworld.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.render.block.model.BlockModelEmpty;
import oak4an.lineworld.LineWorldMod;
import oak4an.lineworld.block.BlockLogicLineBarrier;
import oak4an.lineworld.block.LineBarrier;
import turniplabs.halplibe.event.defs.ClientEvents;
import turniplabs.halplibe.util.dependency.Key;

public final class LineWorldClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientEvents.BLOCK_MODEL_RELOAD.listen(Key.of(LineWorldMod.MOD_ID), dispatcher -> {
            // Draws nothing. The texture is never seen. An official barrier keeps its own model.
            if (LineBarrier.block().getLogic() instanceof BlockLogicLineBarrier) {
                dispatcher.addDispatch(new BlockModelEmpty<>(LineBarrier.block())
                    .setAllTextures("minecraft:block/bedrock"));
            }
        });
    }
}
