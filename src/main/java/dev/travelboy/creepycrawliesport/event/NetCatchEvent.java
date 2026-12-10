package dev.travelboy.creepycrawliesport.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

import java.util.List;

/**
 * Fired on the NeoForge event bus (server side) when a net is about to catch a mob. {@link #getDrops()} is the
 * mutable list of items the player will get (the fish's own loot, or one Bee). Cancel to leave the mob alone
 * and not use the net.
 * <p>
 * KubeJS (no plugin needed):
 * <pre>NativeEvents.onEvent('dev.travelboy.creepycrawliesport.event.NetCatchEvent', e => { if (e.getTarget().type == 'tfc:jellyfish') e.setCanceled(true) })</pre>
 */
public class NetCatchEvent extends Event implements ICancellableEvent {
    private final Player player;
    private final LivingEntity target;
    private final List<ItemStack> drops;

    public NetCatchEvent(Player player, LivingEntity target, List<ItemStack> drops) {
        this.player = player;
        this.target = target;
        this.drops = drops;
    }

    public Player getPlayer() { return player; }
    public LivingEntity getTarget() { return target; }
    public List<ItemStack> getDrops() { return drops; }
}
