package dev.travelboy.creepycrawliesport.common.items;

import dev.travelboy.creepycrawliesport.ModTags;
import dev.travelboy.creepycrawliesport.event.NetCatchEvent;
import net.dries007.tfc.common.entities.aquatic.AquaticMob;
import net.dries007.tfc.common.fluids.TFCFluids;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeMod;

import java.util.ArrayList;
import java.util.List;

/**
 * The net. Right click a mob with it:
 * <ul>
 *   <li>a TFC aquatic mob (fish, squid, jellyfish, crabs and the like) that is out of water: you get the mob's
 *   own loot, as if killed by you, and the mob is removed. Mobs in {@code #creepycrawliesport:net_cannot_catch}
 *   (big fish that need large bait, by default) are refused;</li>
 *   <li>a mob in {@code #creepycrawliesport:net_catches_as_bee} (vanilla bees): you get one Bee item.</li>
 * </ul>
 * Each catch costs one durability. Port notes: the original matched bees by their display name "Bee"; the
 * port uses an entity type tag instead, so name tags and other languages do not change the result.
 */
public class NetItem extends Item {
    public NetItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        boolean fish = target instanceof AquaticMob && !target.getType().is(ModTags.NET_CANNOT_CATCH);
        boolean bee = !fish && target.getType().is(ModTags.NET_CATCHES_AS_BEE);
        if (!fish && !bee) return InteractionResult.PASS;
        if (fish && !isOutsideOfWater(target)) return InteractionResult.FAIL;
        if (player.level().isClientSide) return InteractionResult.SUCCESS;

        List<ItemStack> drops = new ArrayList<>();
        if (fish) {
            drops.addAll(rollMobLoot((ServerLevel) player.level(), player, target));
        } else {
            drops.add(new ItemStack(ModItems.BEE.get()));
        }
        if (NeoForge.EVENT_BUS.post(new NetCatchEvent(player, target, drops)).isCanceled()) return InteractionResult.FAIL;

        for (ItemStack drop : drops) {
            if (!player.addItem(drop)) player.drop(drop, false);
        }
        target.remove(Entity.RemovalReason.DISCARDED);
        // Use the stack the game handed us: interactLivingEntity may get a copy in creative mode.
        stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        return InteractionResult.SUCCESS;
    }

    /** The mob's own loot table, rolled as a kill by the player (same parameters as the original). */
    private static List<ItemStack> rollMobLoot(ServerLevel level, Player player, LivingEntity target) {
        LootTable table = level.getServer().reloadableRegistries().getLootTable(target.getLootTable());
        LootParams params = new LootParams.Builder(level)
            .withParameter(LootContextParams.THIS_ENTITY, target)
            .withParameter(LootContextParams.ORIGIN, target.position())
            .withParameter(LootContextParams.DAMAGE_SOURCE, player.damageSources().generic())
            .withParameter(LootContextParams.ATTACKING_ENTITY, player)
            .withParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, player)
            .withParameter(LootContextParams.LAST_DAMAGE_PLAYER, player)
            .create(LootContextParamSets.ENTITY);
        return table.getRandomItems(params);
    }

    /** Not in water, salt water or spring water (the original's three checks). */
    static boolean isOutsideOfWater(LivingEntity target) {
        return !target.isInFluidType(NeoForgeMod.WATER_TYPE.value())
            && !target.isInFluidType(TFCFluids.SALT_WATER.getType())
            && !target.isInFluidType(TFCFluids.SPRING_WATER.getType());
    }
}
