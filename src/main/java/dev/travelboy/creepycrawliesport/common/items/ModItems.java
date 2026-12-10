package dev.travelboy.creepycrawliesport.common.items;

import dev.travelboy.creepycrawliesport.CreepyCrawliesPort;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Item registry. Ids match the original mod's, under this port's own namespace. */
public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CreepyCrawliesPort.MOD_ID);

    /** 8 uses, as in the original. */
    public static final DeferredItem<WormstickItem> WORMSTICK = ITEMS.register("wormstick",
        () -> new WormstickItem(new Item.Properties().durability(8)));
    /** Small fishing bait (tag {@code tfc:small_fishing_bait}). */
    public static final DeferredItem<Item> WORM = ITEMS.registerSimpleItem("worm");
    /** Small fishing bait, caught with the net. */
    public static final DeferredItem<Item> BEE = ITEMS.registerSimpleItem("bee");
    /** 64 uses, as in the original. */
    public static final DeferredItem<NetItem> NET = ITEMS.register("net",
        () -> new NetItem(new Item.Properties().durability(64)));

    private ModItems() {}
}
