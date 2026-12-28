package oak4an.lineworld.mixin;

import net.minecraft.core.block.BlockLogicFluidFlowing;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import oak4an.lineworld.world.LineWorldTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Water and lava never flow off the sides of the line: endless falls into the void cause lag. */
@Mixin(value = BlockLogicFluidFlowing.class, remap = false)
public abstract class FluidFlowMixin {
    @Inject(method = "canSpreadTo", at = @At("HEAD"), cancellable = true)
    private void lineworld$stayOnLine(World world, TilePos tilePos, CallbackInfoReturnable<Boolean> cir) {
        if ((tilePos.z < -1 || tilePos.z > 1) && LineWorldTypes.isLine(world.getWorldType())) {
            cir.setReturnValue(false);
        }
    }
}
