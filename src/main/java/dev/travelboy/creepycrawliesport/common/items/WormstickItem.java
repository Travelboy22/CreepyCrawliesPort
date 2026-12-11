package dev.travelboy.creepycrawliesport.common.items;

import dev.travelboy.creepycrawliesport.Config;
import dev.travelboy.creepycrawliesport.CreepyCrawliesPort;
import dev.travelboy.creepycrawliesport.ModTags;
import dev.travelboy.creepycrawliesport.event.WormStickDigEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.NeoForge;

import java.util.List;

/**
 * The worm stick. Hold right click while looking at a block in {@code #creepycrawliesport:worms_can_spawn_on}
 * (mud by default). On the last tick of the use (72 ticks by default) it costs one durability and rolls the
 * worm chance, which is higher in rain. On success it gives the player the loot table
 * {@code creepycrawliesport:gameplay/worm_stick} (one worm by default, as in the original).
 * <p>
 * Port notes: the original gave a worm item directly; the loot table and {@link WormStickDigEvent} make it
 * data-driven and scriptable. The chance math is unchanged.
 */
public class WormstickItem extends Item {
    public static final ResourceKey<LootTable> DIG_LOOT = ResourceKey.create(Registries.LOOT_TABLE, CreepyCrawliesPort.id("gameplay/worm_stick"));

    public WormstickItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        // Start using so onUseTick fires every tick; the dig happens at the end of the use.
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        if (level.isClientSide || !(entity instanceof Player player) || remainingUseDuration != 1) return;

        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hit.getType() != HitResult.Type.BLOCK) return;
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(ModTags.WORMS_CAN_SPAWN_ON)) return;

        if (!player.isCreative()) {
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
        }
        double chance = Math.min(1.0, Config.wormChance() * (level.isRainingAt(pos.above()) ? Config.rainMultiplier() : 1.0));

        WormStickDigEvent event = NeoForge.EVENT_BUS.post(new WormStickDigEvent(player, pos, state, chance));
        if (event.isCanceled() || level.random.nextDouble() >= event.getChance()) return;

        ServerLevel server = (ServerLevel) level;
        LootParams params = new LootParams.Builder(server)
            .withParameter(LootContextParams.ORIGIN, pos.getCenter())
            .withParameter(LootContextParams.BLOCK_STATE, state)
            .withParameter(LootContextParams.TOOL, stack)
            .withParameter(LootContextParams.THIS_ENTITY, player)
            .create(LootContextParamSets.BLOCK);
        List<ItemStack> drops = server.getServer().reloadableRegistries().getLootTable(DIG_LOOT).getRandomItems(params);
        for (ItemStack drop : drops) {
            if (!player.addItem(drop)) player.drop(drop, false);
        }
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return Config.wormstickUseTicks();
    }
}
