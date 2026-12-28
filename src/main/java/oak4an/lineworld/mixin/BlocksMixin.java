package oak4an.lineworld.mixin;

import net.minecraft.core.block.Blocks;
import oak4an.lineworld.block.LineBarrier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Blocks.class, remap = false)
public abstract class BlocksMixin {
    @Inject(method = "init", at = @At("HEAD"))
    private static void lineworld$registerBarrier(CallbackInfo ci) {
        LineBarrier.register();
    }
}
