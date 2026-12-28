package oak4an.lineworld;

import net.fabricmc.api.ModInitializer;
import oak4an.lineworld.world.LineWorldTypes;
import turniplabs.halplibe.HalpLibe;
import turniplabs.halplibe.event.defs.CommonEvents;
import turniplabs.halplibe.util.dependency.Key;

public final class LineWorldMod implements ModInitializer {
    public static final String MOD_ID = HalpLibe.registerMod("lineworld", false);

    @Override
    public void onInitialize() {
        CommonEvents.BEFORE_GAME_START.listen(Key.of(MOD_ID), LineWorldTypes::register);
        CommonEvents.AFTER_GAME_START.listen(Key.of(MOD_ID + ":group"), LineWorldTypes::registerGroup);
    }
}
