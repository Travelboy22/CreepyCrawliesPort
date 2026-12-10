package dev.travelboy.creepycrawliesport.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

/**
 * Fired on the NeoForge event bus (server side) when a worm stick finishes a dig on a valid block, after the
 * durability cost and before the chance roll. Change the chance with {@link #setChance} or cancel to find nothing.
 * <p>
 * KubeJS (no plugin needed):
 * <pre>NativeEvents.onEvent('dev.travelboy.creepycrawliesport.event.WormStickDigEvent', e => e.setChance(1))</pre>
 */
public class WormStickDigEvent extends Event implements ICancellableEvent {
    private final Player player;
    private final BlockPos pos;
    private final BlockState state;
    private double chance;

    public WormStickDigEvent(Player player, BlockPos pos, BlockState state, double chance) {
        this.player = player;
        this.pos = pos;
        this.state = state;
        this.chance = chance;
    }

    public Player getPlayer() { return player; }
    public BlockPos getPos() { return pos; }
    public BlockState getState() { return state; }
    /** Chance from 0 to 1, already including the config's rain multiplier. */
    public double getChance() { return chance; }
    public void setChance(double chance) { this.chance = chance; }
}
