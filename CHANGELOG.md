# TFC: Creepy-crawlies (Unofficial Port) 1.0.1 for Minecraft 1.21.1 (NeoForge)

## Fixed
- The worm stick's rain bonus now works. It checked for rain inside the mud block, which is solid, so the chance
  never went up. It now checks the space above the block, so the chance is 30% instead of 20% while it rains there
  (not while it snows). The original mod had the same mistake.

# TFC: Creepy-crawlies (Unofficial Port) 1.0.0 for Minecraft 1.21.1 (NeoForge)

First release. An unofficial port by Travelboy22 of TFC: Creepy-crawlies 1.1.0 (RTCornejo, MIT) to NeoForge 1.21.1
and TerraFirmaCraft 4.2.

## Identity
- Mod id `creepycrawliesport`, Java package `dev.travelboy.creepycrawliesport`. Every `creepycrawlies:` id is now
  `creepycrawliesport:` (item paths unchanged: `wormstick`, `worm`, `bee`, `net`). Declares the official mod id
  `creepycrawlies` incompatible.
- Requires NeoForge 21.1.234 or newer and TerraFirmaCraft `[4.2.15,4.3)`. Tested with TerraFirmaCraft 4.2.16.

## Ported
- Worm stick (8 uses, 72 tick use, bow animation, 20% chance, x1.5 in rain), worm, bee and net (64 uses).
- Recipes: worm stick as `tfc:advanced_shapeless_crafting` (knife plus two `#c:rods/wooden`, knife damaged and kept),
  net shaped (three `#c:rods/wooden`, one `#tfc:high_quality_cloth`).
- Tags `#tfc:small_fishing_bait` (worm, bee) and `#tfc:usable_on_tool_rack` (net, worm stick).
- Creative tabs: net and worm stick in Tools and Utilities, worm and bee in TFC Foods and Drinks.

## Changed
- `#creepycrawliesport:worms_can_spawn_on` now holds `#tfc:mud`, every `tfc:muddy_roots/<soil>` and
  `minecraft:muddy_mangrove_roots`. TFC 4.2 replaced the old soil types the original listed.
- The net finds bees with `#creepycrawliesport:net_catches_as_bee` (default `minecraft:bee`) instead of comparing the
  display name to "Bee".
- The net refuses `#creepycrawliesport:net_cannot_catch` (default `#tfc:needs_large_fishing_bait`) instead of reading
  the TFC tag directly.
- A successful dig rolls the loot table `creepycrawliesport:gameplay/worm_stick` (type `minecraft:block`, one worm).
- The net acts on the server only; the client just returns success. Items that don't fit in the inventory drop.

## Added for modpack makers
- Server config `config/creepycrawliesport-server.toml` (per-world override in `<world>/serverconfig/`): `wormChance` (0.2), `rainMultiplier` (1.5), `wormstickUseTicks` (72).
- NeoForge events `WormStickDigEvent` (cancellable, settable chance) and `NetCatchEvent` (cancellable, mutable drop
  list), usable from KubeJS `NativeEvents` without a KubeJS dependency.
