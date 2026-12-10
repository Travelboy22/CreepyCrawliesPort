package dev.travelboy.creepycrawliesport.test;

import dev.travelboy.creepycrawliesport.CreepyCrawliesPort;
import dev.travelboy.creepycrawliesport.common.items.ModItems;
import dev.travelboy.creepycrawliesport.event.WormStickDigEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Server-side game tests for the port: worm stick digging, net catches (fish on land, fish in water, big fish,
 * bees), recipes and tags. All run in the {@code empty} template. This source set is not part of the release JAR.
 */
@GameTestHolder(CreepyCrawliesPort.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PortGameTests {
    private static boolean forceWorms;

    static {
        // Make the dig roll deterministic while a worm stick test runs.
        NeoForge.EVENT_BUS.addListener(WormStickDigEvent.class, e -> { if (forceWorms) e.setChance(1.0); });
    }

    private static int count(Player player, Item item) {
        int n = 0;
        for (ItemStack s : player.getInventory().items) if (s.is(item)) n += s.getCount();
        return n;
    }

    private static Mob spawn(GameTestHelper helper, String id, BlockPos rel) {
        var type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(id));
        Mob mob = (Mob) helper.spawn(type, rel);
        mob.setNoAi(true);
        return mob;
    }

    @GameTest(template = "empty")
    public static void wormstickDigsWormsFromMud(GameTestHelper helper) {
        BlockPos mud = new BlockPos(1, 1, 1);
        helper.setBlock(mud, BuiltInRegistries.BLOCK.get(ResourceLocation.parse("tfc:mud/mollisol")));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Vec3 eye = helper.absoluteVec(new Vec3(1.5, 3.0, 1.5));
        player.moveTo(eye.x, eye.y - player.getEyeHeight(), eye.z, 0, 90);
        ItemStack stick = new ItemStack(ModItems.WORMSTICK.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, stick);
        player.startUsingItem(InteractionHand.MAIN_HAND);
        forceWorms = true;
        try {
            stick.getItem().onUseTick(helper.getLevel(), player, stick, 1);
        } finally {
            forceWorms = false;
        }
        helper.assertTrue(count(player, ModItems.WORM.get()) == 1, "No worm from mud");
        helper.assertTrue(stick.getDamageValue() == 1, "Worm stick not damaged");

        // Not mud: nothing happens and no durability is used.
        helper.setBlock(mud, Blocks.STONE);
        ItemStack stick2 = new ItemStack(ModItems.WORMSTICK.get());
        forceWorms = true;
        try {
            stick2.getItem().onUseTick(helper.getLevel(), player, stick2, 1);
        } finally {
            forceWorms = false;
        }
        helper.assertTrue(count(player, ModItems.WORM.get()) == 1 && stick2.getDamageValue() == 0, "Stone gave a worm");
        helper.assertTrue(stick.getMaxDamage() == 8 && new ItemStack(ModItems.NET.get()).getMaxDamage() == 64, "Wrong durability");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void netCatchesBeachedFish(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack net = new ItemStack(ModItems.NET.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, net);
        Mob cod = spawn(helper, "tfc:cod", new BlockPos(1, 2, 1));
        var result = net.interactLivingEntity(player, cod, InteractionHand.MAIN_HAND);
        helper.assertTrue(result == InteractionResult.SUCCESS, "Net did not catch beached cod: " + result);
        helper.assertTrue(cod.isRemoved(), "Cod not removed");
        helper.assertTrue(count(player, BuiltInRegistries.ITEM.get(ResourceLocation.parse("tfc:food/cod"))) >= 1, "No cod item");
        helper.assertTrue(net.getDamageValue() == 1, "Net not damaged");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void netRefusesFishInWaterAndBigFish(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack net = new ItemStack(ModItems.NET.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, net);
        helper.setBlock(new BlockPos(1, 2, 1), Blocks.WATER);
        helper.setBlock(new BlockPos(1, 3, 1), Blocks.WATER);
        Mob cod = spawn(helper, "tfc:cod", new BlockPos(1, 2, 1));
        Mob dolphin = spawn(helper, "tfc:dolphin", new BlockPos(3, 2, 3));
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(net.interactLivingEntity(player, cod, InteractionHand.MAIN_HAND) == InteractionResult.FAIL, "Caught a fish in water");
            helper.assertTrue(net.interactLivingEntity(player, dolphin, InteractionHand.MAIN_HAND) == InteractionResult.PASS, "Caught a dolphin");
            helper.assertTrue(!cod.isRemoved() && !dolphin.isRemoved() && net.getDamageValue() == 0, "Net used on refused catch");
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void netCatchesBees(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack net = new ItemStack(ModItems.NET.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, net);
        LivingEntity bee = spawn(helper, "minecraft:bee", new BlockPos(1, 2, 1));
        helper.assertTrue(net.interactLivingEntity(player, bee, InteractionHand.MAIN_HAND) == InteractionResult.SUCCESS, "Bee not caught");
        helper.assertTrue(bee.isRemoved() && count(player, ModItems.BEE.get()) == 1, "No bee item");
        LivingEntity cow = spawn(helper, "tfc:cow", new BlockPos(3, 2, 3));
        helper.assertTrue(net.interactLivingEntity(player, cow, InteractionHand.MAIN_HAND) == InteractionResult.PASS, "Net used on a cow");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void recipesAndTagsLoaded(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        helper.assertTrue(recipes.byKey(CreepyCrawliesPort.id("wormstick")).isPresent(), "Worm stick recipe missing");
        helper.assertTrue(recipes.byKey(CreepyCrawliesPort.id("net")).isPresent(), "Net recipe missing");
        TagKey<Item> bait = TagKey.create(Registries.ITEM, ResourceLocation.parse("tfc:small_fishing_bait"));
        TagKey<Item> rack = TagKey.create(Registries.ITEM, ResourceLocation.parse("tfc:usable_on_tool_rack"));
        helper.assertTrue(new ItemStack(ModItems.WORM.get()).is(bait) && new ItemStack(ModItems.BEE.get()).is(bait), "Bait tag");
        helper.assertTrue(new ItemStack(ModItems.NET.get()).is(rack) && new ItemStack(ModItems.WORMSTICK.get()).is(rack), "Tool rack tag");
        helper.succeed();
    }
}
