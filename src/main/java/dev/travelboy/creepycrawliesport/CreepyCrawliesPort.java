package dev.travelboy.creepycrawliesport;

import dev.travelboy.creepycrawliesport.common.items.ModItems;
import net.dries007.tfc.common.TFCCreativeTabs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

/**
 * Entry point of the unofficial 1.21.1 port of TFC: Creepy-crawlies (original by RTCornejo, MIT).
 * <p>
 * The mod adds four items: the worm stick (digs worms out of mud), worms and bees (fishing bait for TFC's
 * fishing rods) and the net (catches bees and fish that are out of water). Everything gameplay-related lives in
 * {@link ModItems} and the two item classes; the tunable numbers are in {@link Config}.
 */
@Mod(CreepyCrawliesPort.MOD_ID)
public final class CreepyCrawliesPort {
    public static final String MOD_ID = "creepycrawliesport";

    public CreepyCrawliesPort(IEventBus modBus, ModContainer container) {
        ModItems.ITEMS.register(modBus);
        // SERVER config: gameplay values, synced to clients so the use animation length matches.
        container.registerConfig(ModConfig.Type.SERVER, Config.SPEC);
        modBus.addListener(CreepyCrawliesPort::addToCreativeTabs);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    /** Same tabs as the original: tools in the tools tab, the two baits with TFC's food. */
    private static void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.NET.get());
            event.accept(ModItems.WORMSTICK.get());
        }
        if (event.getTab() == TFCCreativeTabs.TFC_FOODS_DRINKS.tab().get()) {
            event.accept(ModItems.BEE.get());
            event.accept(ModItems.WORM.get());
        }
    }
}
