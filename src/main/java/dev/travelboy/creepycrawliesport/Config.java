package dev.travelboy.creepycrawliesport;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server config ({@code config/creepycrawliesport-server.toml}; a copy in {@code <world>/serverconfig/} overrides it).
 * NeoForge syncs it to clients.
 * <p>
 * Defaults are the original mod's hard-coded values. Item durability is not here: it is fixed when items are
 * registered, before configs load. Pack makers can change it with KubeJS item modification instead.
 */
public final class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue WORM_CHANCE = BUILDER
        .comment("Chance (0 to 1) that one full use of the worm stick on mud finds worms. Default 0.2.")
        .defineInRange("wormChance", 0.2, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue RAIN_MULTIPLIER = BUILDER
        .comment("Multiplier on the worm chance while it is raining at the dug block. Default 1.5.",
            "The final chance is capped at 1.")
        .defineInRange("rainMultiplier", 1.5, 0.0, 100.0);

    public static final ModConfigSpec.IntValue WORMSTICK_USE_TICKS = BUILDER
        .comment("How long (in ticks, 20 per second) the worm stick must be held on mud for one dig. Default 72.")
        .defineInRange("wormstickUseTicks", 72, 2, 72000);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private Config() {}

    /** Config values can be read before the server config loads (main menu tooltips etc.); fall back to defaults. */
    public static int wormstickUseTicks() {
        return SPEC.isLoaded() ? WORMSTICK_USE_TICKS.get() : WORMSTICK_USE_TICKS.getDefault();
    }

    public static double wormChance() {
        return SPEC.isLoaded() ? WORM_CHANCE.get() : WORM_CHANCE.getDefault();
    }

    public static double rainMultiplier() {
        return SPEC.isLoaded() ? RAIN_MULTIPLIER.get() : RAIN_MULTIPLIER.getDefault();
    }
}
