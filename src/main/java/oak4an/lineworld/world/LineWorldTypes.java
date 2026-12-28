package oak4an.lineworld.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.Dimension;
import net.minecraft.core.world.type.WorldType;
import net.minecraft.core.world.type.WorldTypeGroups;
import net.minecraft.core.world.type.WorldTypes;
import net.minecraft.core.world.type.drift.WorldTypeDrift;
import net.minecraft.core.world.type.nether.WorldTypeNether;
import net.minecraft.core.world.type.overworld.WorldTypeOverworld;
import net.minecraft.core.world.type.tag.WorldTypeTags;

/**
 * Normal Overworld, Nether and Drift settings; the terrain is cut to a line afterwards.
 * Each exists open (void at the sides) and walled (invisible barrier at z = -2 and 2).
 */
public final class LineWorldTypes {
    private static Set open;
    private static Set walled;

    private record Set(WorldType overworld, WorldType nether, WorldType drift) {
        boolean has(WorldType type) {
            return type == overworld || type == nether || type == drift;
        }
    }

    private LineWorldTypes() {}

    public static boolean isLine(WorldType type) {
        return type != null && open != null && (open.has(type) || walled.has(type));
    }

    public static boolean isWalled(WorldType type) {
        return type != null && walled != null && walled.has(type);
    }

    public static void register() {
        if (open != null) return;
        open = registerSet("", "worldType.lineworld");
        walled = registerSet("walled_", "worldType.lineworld.walled");
    }

    private static Set registerSet(String prefix, String key) {
        WorldType overworld = WorldTypes.register("lineworld:" + prefix + "overworld", new LineOverworldType(
            WorldTypeOverworld.defaultProperties(key)
                .bounds(0, 127, 64)
                .portalBounds(0, 255)
                .withTags(WorldTypeTags.OVERWORLD)));
        WorldType nether = WorldTypes.register("lineworld:" + prefix + "nether", new WorldTypeNether(
            WorldTypeNether.defaultProperties(key + ".nether")
                .portalBounds(63, 255)
                .withNoAurora()
                .withTags(WorldTypeTags.NETHER, WorldTypeTags.HOT,
                    WorldTypeTags.BREAKS_COMPASS, WorldTypeTags.BREAKS_TIMEPIECES)));
        WorldType drift = WorldTypes.register("lineworld:" + prefix + "drift", new WorldTypeDrift(
            WorldTypeDrift.defaultProperties(key + ".drift")
                .withNoFloor()
                .withTags(WorldTypeTags.DRIFT, WorldTypeTags.COLD,
                    WorldTypeTags.BREAKS_COMPASS, WorldTypeTags.BREAKS_TIMEPIECES)));

        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            LineWorldTypeFX.register(overworld, nether, drift);
        }
        return new Set(overworld, nether, drift);
    }

    /** Must run after the game has initialized its dimensions. */
    public static void registerGroup() {
        for (Set set : new Set[] {open, walled}) {
            WorldTypeGroups.GROUPS.add(new WorldTypeGroups.Group(set.overworld())
                .with(Dimension.NETHER, set.nether())
                .with(Dimension.DRIFT, set.drift()));
        }
    }
}
