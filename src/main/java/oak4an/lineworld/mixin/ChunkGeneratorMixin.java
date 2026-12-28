package oak4an.lineworld.mixin;

import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.generate.chunk.ChunkGenerator;
import oak4an.lineworld.world.LineCutter;
import oak4an.lineworld.world.LineWorldTypes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ChunkGenerator.class, remap = false)
public abstract class ChunkGeneratorMixin {
    @Shadow @Final protected World world;

    @Inject(method = "generate", at = @At("RETURN"))
    private void lineworld$emptyOutsideRows(int chunkX, int chunkZ, CallbackInfoReturnable<Chunk> cir) {
        if (LineWorldTypes.isLine(this.world.getWorldType()) && !LineCutter.isLineRow(chunkZ)) {
            LineCutter.cut(cir.getReturnValue());
        }
    }

    @Inject(method = "decorate", at = @At("HEAD"), cancellable = true)
    private void lineworld$skipOtherRows(Chunk chunk, CallbackInfo ci) {
        if (!LineWorldTypes.isLine(this.world.getWorldType())) return;
        if (chunk.pos.z() != -1) ci.cancel();
        else LineCutter.beforeDecoration(chunk);
    }

    @Inject(method = "decorate", at = @At("RETURN"))
    private void lineworld$cutFinishedColumns(Chunk chunk, CallbackInfo ci) {
        if (LineWorldTypes.isLine(this.world.getWorldType()) && chunk.pos.z() == -1) {
            LineCutter.afterDecoration(this.world, chunk);
        }
    }
}
