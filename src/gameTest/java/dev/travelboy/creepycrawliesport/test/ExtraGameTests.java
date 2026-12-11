package dev.travelboy.creepycrawliesport.test;

import dev.travelboy.creepycrawliesport.Config;
import dev.travelboy.creepycrawliesport.CreepyCrawliesPort;
import dev.travelboy.creepycrawliesport.ModTags;
import dev.travelboy.creepycrawliesport.common.items.ModItems;
import dev.travelboy.creepycrawliesport.event.NetCatchEvent;
import dev.travelboy.creepycrawliesport.event.WormStickDigEvent;
import net.dries007.tfc.common.component.Bait;
import net.dries007.tfc.common.component.BaitType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

import java.util.List;

/**
 * Second batch of game tests: rain bonus, config defaults, every mud block, events (cancel and change drops),
 * creative use, full inventory, net breaking, and worms and bees as bait on a TFC fishing rod.
 */
@GameTestHolder(CreepyCrawliesPort.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ExtraGameTests {
    private static Double lastChance;
    private static boolean cancelDig, forceDig, cancelNet, replaceNetDrops;

    static {
        NeoForge.EVENT_BUS.addListener(WormStickDigEvent.class, e -> {
            lastChance = e.getChance();
            if (forceDig) e.setChance(1.0);
            if (cancelDig) e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener(NetCatchEvent.class, e -> {
            if (cancelNet) e.setCanceled(true);
            if (replaceNetDrops) { e.getDrops().clear(); e.getDrops().add(new ItemStack(Items.DIAMOND)); }
        });
    }

    private static Block block(String id) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id));
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
    }

    private static int count(Player player, Item item) {
        int n = 0;
        for (ItemStack s : player.getInventory().items) if (s.is(item)) n += s.getCount();
        return n;
    }

    private static void lookDownAt(GameTestHelper helper, Player player, BlockPos rel) {
        Vec3 eye = helper.absoluteVec(Vec3.atBottomCenterOf(rel).add(0, 2.0, 0));
        player.moveTo(eye.x, eye.y - player.getEyeHeight(), eye.z, 0, 90);
    }

    private static void dig(GameTestHelper helper, Player player, ItemStack stick) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stick);
        player.startUsingItem(InteractionHand.MAIN_HAND);
        stick.getItem().onUseTick(helper.getLevel(), player, stick, 1);
    }

    @GameTest(template = "empty")
    public static void configDefaults(GameTestHelper helper) {
        helper.assertTrue(Config.SPEC.isLoaded(), "Server config not loaded");
        helper.assertTrue(Config.wormChance() == 0.2, "wormChance " + Config.wormChance());
        helper.assertTrue(Config.rainMultiplier() == 1.5, "rainMultiplier " + Config.rainMultiplier());
        helper.assertTrue(Config.wormstickUseTicks() == 72, "useTicks " + Config.wormstickUseTicks());
        ItemStack stick = new ItemStack(ModItems.WORMSTICK.get());
        helper.assertTrue(stick.getUseDuration(helper.makeMockPlayer(GameType.SURVIVAL)) == 72, "Use duration not from config");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void everyMudAndMuddyRootsDigs(GameTestHelper helper) {
        String[] soils = {"entisol", "aridisol", "oxisol", "fluvisol", "andisol", "podzol", "alfisol", "mollisol"};
        for (String soil : soils) {
            helper.assertTrue(block("tfc:mud/" + soil).defaultBlockState().is(ModTags.WORMS_CAN_SPAWN_ON), "mud/" + soil);
            helper.assertTrue(block("tfc:muddy_roots/" + soil).defaultBlockState().is(ModTags.WORMS_CAN_SPAWN_ON), "muddy_roots/" + soil);
            helper.assertTrue(!block("tfc:dirt/" + soil).defaultBlockState().is(ModTags.WORMS_CAN_SPAWN_ON), "dirt/" + soil + " should not dig");
        }
        helper.assertTrue(Blocks.MUD.defaultBlockState().is(ModTags.WORMS_CAN_SPAWN_ON), "vanilla mud");
        helper.assertTrue(Blocks.MUDDY_MANGROVE_ROOTS.defaultBlockState().is(ModTags.WORMS_CAN_SPAWN_ON), "muddy mangrove roots");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void rainRaisesWormChance(GameTestHelper helper) {
        BlockPos mud = new BlockPos(1, 1, 1);
        helper.setBlock(mud, block("tfc:mud/mollisol"));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        lookDownAt(helper, player, mud);
        var level = helper.getLevel();
        BlockPos abs = helper.absolutePos(mud);
        try {
            level.setWeatherParameters(6000, 0, false, false);
            lastChance = null;
            dig(helper, player, new ItemStack(ModItems.WORMSTICK.get()));
            helper.assertTrue(lastChance != null && Math.abs(lastChance - 0.2) < 1e-9, "Dry chance " + lastChance);

            // TFC decides rain per position from its own climate model, which the flat test world lacks,
            // so here we only check the math matches what the level reports. Real rain is checked in game.
            level.setWeatherParameters(0, 6000, true, false);
            level.setRainLevel(1.0F);
            boolean raining = level.isRainingAt(abs.above());
            lastChance = null;
            dig(helper, player, new ItemStack(ModItems.WORMSTICK.get()));
            double expected = raining ? 0.3 : 0.2;
            helper.assertTrue(lastChance != null && Math.abs(lastChance - expected) < 1e-9, "Chance " + lastChance + " raining=" + raining);
        } finally {
            level.setWeatherParameters(6000, 0, false, false);
            level.setRainLevel(0F);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void digEventCancelAndCreative(GameTestHelper helper) {
        BlockPos mud = new BlockPos(1, 1, 1);
        helper.setBlock(mud, block("tfc:mud/fluvisol"));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        lookDownAt(helper, player, mud);
        ItemStack stick = new ItemStack(ModItems.WORMSTICK.get());
        forceDig = true;
        cancelDig = true;
        try {
            dig(helper, player, stick);
        } finally {
            cancelDig = false;
        }
        helper.assertTrue(count(player, ModItems.WORM.get()) == 0, "Cancelled dig gave a worm");
        helper.assertTrue(stick.getDamageValue() == 1, "Cancelled dig should still cost durability, as a failed roll does");

        Player creative = helper.makeMockPlayer(GameType.CREATIVE);
        lookDownAt(helper, creative, mud);
        ItemStack stick2 = new ItemStack(ModItems.WORMSTICK.get());
        try {
            dig(helper, creative, stick2);
        } finally {
            forceDig = false;
        }
        helper.assertTrue(count(creative, ModItems.WORM.get()) == 1, "Creative dig gave no worm");
        helper.assertTrue(stick2.getDamageValue() == 0, "Creative dig used durability");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void wormstickBreaksAfterEightDigs(GameTestHelper helper) {
        BlockPos mud = new BlockPos(1, 1, 1);
        helper.setBlock(mud, block("tfc:mud/podzol"));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        lookDownAt(helper, player, mud);
        ItemStack stick = new ItemStack(ModItems.WORMSTICK.get());
        forceDig = true;
        try {
            for (int i = 0; i < 8; i++) dig(helper, player, stick);
        } finally {
            forceDig = false;
        }
        helper.assertTrue(stick.isEmpty(), "Worm stick did not break after 8 digs (damage " + stick.getDamageValue() + ")");
        helper.assertTrue(count(player, ModItems.WORM.get()) == 8, "Expected 8 worms, got " + count(player, ModItems.WORM.get()));
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void fullInventoryDropsWorm(GameTestHelper helper) {
        BlockPos mud = new BlockPos(1, 1, 1);
        helper.setBlock(mud, block("tfc:mud/alfisol"));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        lookDownAt(helper, player, mud);
        ItemStack stick = new ItemStack(ModItems.WORMSTICK.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, stick);
        for (int i = 0; i < player.getInventory().items.size(); i++) {
            if (i != player.getInventory().selected) player.getInventory().items.set(i, new ItemStack(Blocks.STONE, 64));
        }
        forceDig = true;
        try {
            dig(helper, player, stick);
        } finally {
            forceDig = false;
        }
        helper.runAfterDelay(2, () -> {
            AABB box = new AABB(player.blockPosition()).inflate(4);
            List<ItemEntity> items = helper.getLevel().getEntitiesOfClass(ItemEntity.class, box, e -> e.getItem().is(ModItems.WORM.get()));
            helper.assertTrue(!items.isEmpty(), "Worm was lost with a full inventory");
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void netEventCancelAndReplaceDrops(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack net = new ItemStack(ModItems.NET.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, net);
        Mob bee = (Mob) helper.spawn(BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse("minecraft:bee")), new BlockPos(1, 2, 1));
        bee.setNoAi(true);
        cancelNet = true;
        try {
            helper.assertTrue(net.interactLivingEntity(player, bee, InteractionHand.MAIN_HAND) == InteractionResult.FAIL, "Cancelled catch not FAIL");
        } finally {
            cancelNet = false;
        }
        helper.assertTrue(!bee.isRemoved() && net.getDamageValue() == 0 && count(player, ModItems.BEE.get()) == 0, "Cancelled catch changed something");

        replaceNetDrops = true;
        try {
            helper.assertTrue(net.interactLivingEntity(player, bee, InteractionHand.MAIN_HAND) == InteractionResult.SUCCESS, "Catch failed");
        } finally {
            replaceNetDrops = false;
        }
        helper.assertTrue(count(player, Items.DIAMOND) == 1 && count(player, ModItems.BEE.get()) == 0, "Drops not replaced by event");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void netBreaksAfterLastUse(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack net = new ItemStack(ModItems.NET.get());
        net.setDamageValue(63);
        player.setItemInHand(InteractionHand.MAIN_HAND, net);
        Mob bee = (Mob) helper.spawn(BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse("minecraft:bee")), new BlockPos(1, 2, 1));
        bee.setNoAi(true);
        helper.assertTrue(net.interactLivingEntity(player, bee, InteractionHand.MAIN_HAND) == InteractionResult.SUCCESS, "Catch failed");
        helper.assertTrue(net.isEmpty(), "Net did not break at 64 uses");
        helper.assertTrue(count(player, ModItems.BEE.get()) == 1, "Last catch lost");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void wormAndBeeBaitTfcRod(GameTestHelper helper) {
        var level = helper.getLevel();
        for (Item baitItem : new Item[] {ModItems.WORM.get(), ModItems.BEE.get()}) {
            ItemStack rod = new ItemStack(item("tfc:metal/fishing_rod/copper"));
            ItemStack bait = new ItemStack(baitItem);
            helper.assertTrue(BaitType.getType(bait) == BaitType.SMALL, baitItem + " is not small bait");
            CraftingInput input = CraftingInput.of(2, 1, List.of(rod, bait));
            var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level);
            helper.assertTrue(recipe.isPresent(), "No recipe for rod + " + baitItem);
            ItemStack out = recipe.get().value().assemble(input, level.registryAccess());
            helper.assertTrue(out.is(rod.getItem()), "Result is not the rod: " + out);
            helper.assertTrue(Bait.getBait(out).is(baitItem), "Rod not baited with " + baitItem + ": " + Bait.getBait(out));
        }
        helper.succeed();
    }
}
