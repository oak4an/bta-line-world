package oak4an.lineworld.world;

import net.minecraft.client.render.worldtype.WorldTypeFX;
import net.minecraft.client.render.worldtype.WorldTypeFXDispatcher;
import net.minecraft.client.render.worldtype.WorldTypeFXDrift;
import net.minecraft.client.render.worldtype.WorldTypeFXNether;
import net.minecraft.client.render.worldtype.WorldTypeFXOverworld;
import net.minecraft.core.world.type.WorldType;

/** Same skies as BTA's default dimensions. */
final class LineWorldTypeFX {
    private LineWorldTypeFX() {}

    static void register(WorldType overworldType, WorldType netherType, WorldType driftType) {
        WorldTypeFXDispatcher dispatcher = WorldTypeFXDispatcher.getInstance();

        WorldTypeFX overworld = new WorldTypeFXOverworld(overworldType);
        overworld.setHasAurora(true);
        dispatcher.addDispatch(overworld);

        WorldTypeFX nether = new WorldTypeFXNether(netherType);
        nether.setHasClouds(false);
        nether.setHasSky(false);
        dispatcher.addDispatch(nether);

        WorldTypeFX drift = new WorldTypeFXDrift(driftType);
        drift.setCloudHeight(8.0F);
        drift.setHasGround(false);
        dispatcher.addDispatch(drift);
    }
}
