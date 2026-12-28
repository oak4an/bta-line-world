package oak4an.lineworld.mixin;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicPortal;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.util.helper.DyeColor;
import net.minecraft.core.world.Dimension;
import net.minecraft.core.world.PortalHandler;
import net.minecraft.core.world.World;
import net.minecraft.core.world.type.WorldType;
import oak4an.lineworld.world.LinePortals;
import oak4an.lineworld.world.LineWorldTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Dimension coordinate scaling moves Z away from 0; bring the traveller back to the line. */
@Mixin(value = PortalHandler.class, remap = false)
public abstract class PortalHandlerMixin {
    @Inject(method = "teleportEntity", at = @At("HEAD"))
    private void lineworld$keepOnLine(World world, Entity entity, DyeColor color,
                                      Dimension oldDim, Dimension newDim, CallbackInfo ci) {
        if (LineWorldTypes.isLine(world.getWorldType())) {
            entity.absMoveTo(entity.x, entity.y, 0.5, entity.yRot, entity.xRot);
        }
    }

    @Inject(method = "generatePortal", at = @At("HEAD"), cancellable = true)
    private void lineworld$buildAlongLine(World world, Entity entity, DyeColor color,
                                          Dimension oldDim, Dimension newDim, CallbackInfoReturnable<Boolean> cir) {
        if (!LineWorldTypes.isLine(world.getWorldType())) return;

        WorldType from = oldDim.getDimensionData(world).getWorldType();
        WorldType to = newDim.getDimensionData(world).getWorldType();
        double height = (entity.y - entity.heightOffset - from.getMinPortalY())
            / (from.getMaxPortalY() - from.getMinPortalY());
        int y = (int) Math.floor(height * (to.getMaxPortalY() - to.getMinPortalY()) + to.getMinPortalY());
        Block<? extends BlockLogicPortal> portal = newDim.homeDim == null ? oldDim.portalBlock : newDim.portalBlock;

        LinePortals.build(world, (int) Math.floor(entity.x), y, color, portal.getLogic());
        cir.setReturnValue(true);
    }
}
