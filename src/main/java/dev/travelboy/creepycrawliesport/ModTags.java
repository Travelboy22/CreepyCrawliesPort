package dev.travelboy.creepycrawliesport;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;

/** Every tag the mod reads. All are data-driven so packs can change them with a datapack or KubeJS. */
public final class ModTags {
    /** Blocks the worm stick can dig worms out of (the original's {@code worms_can_spawn_on}). */
    public static final TagKey<Block> WORMS_CAN_SPAWN_ON = TagKey.create(Registries.BLOCK, CreepyCrawliesPort.id("worms_can_spawn_on"));

    /** Entities the net turns into a Bee item. Default: minecraft:bee. */
    public static final TagKey<EntityType<?>> NET_CATCHES_AS_BEE = TagKey.create(Registries.ENTITY_TYPE, CreepyCrawliesPort.id("net_catches_as_bee"));

    /**
     * TFC aquatic mobs the net refuses. The original refused fish that need large bait; this tag contains
     * {@code #tfc:needs_large_fishing_bait} by default, so it behaves the same.
     */
    public static final TagKey<EntityType<?>> NET_CANNOT_CATCH = TagKey.create(Registries.ENTITY_TYPE, CreepyCrawliesPort.id("net_cannot_catch"));

    private ModTags() {}

}
