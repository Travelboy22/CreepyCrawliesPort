# TFC: Creepy-crawlies (Unofficial Port)

An **unofficial** port of [TFC: Creepy-crawlies](https://github.com/RTCornejo/tfc-creepycrawlies) by RTCornejo to
**Minecraft 1.21.1, NeoForge and TerraFirmaCraft 4.2**, made by Travelboy22.

TFC: Creepy-crawlies is a small TerraFirmaCraft add-on about fishing bait. Instead of spending seeds or shellfish on
your rod, dig worms out of mud with a worm stick, or catch bees with a net. The net also lets you grab fish that you
have pulled out of the water before they flop back in.

All the credit for the mod belongs to RTCornejo
([GitHub](https://github.com/RTCornejo/tfc-creepycrawlies),
[CurseForge](https://www.curseforge.com/minecraft/mc-mods/tfc-creepy-crawlies),
[Modrinth](https://modrinth.com/mod/tfc-creepycrawlies)). The textures and the ideas are theirs.

This port is not made or supported by the original author. Please report problems with it here, not to them.
If TFC: Creepy-crawlies ever gets an official 1.21.1 release, use that instead: this port has its own mod id
(`creepycrawliesport`) so the two can never be mixed up, and it refuses to load next to the official mod.

## Requirements

| | Version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.234 or newer |
| [TerraFirmaCraft](https://www.curseforge.com/minecraft/mc-mods/terrafirmacraft) | 4.2.15 or newer 4.2.x (tested with 4.2.16) |
| [Patchouli](https://www.curseforge.com/minecraft/mc-mods/patchouli) | required by TFC |

## Items

### Worm Stick
- Recipe (shapeless): any knife and two sticks. The knife takes one point of damage and stays in the grid.
- Look at mud and hold right click. After about 3.5 seconds (72 ticks) the stick loses one durability and you have
  a 20% chance to find a worm. The chance is 1.5 times higher (30%) while it rains (not snows) on that block.
- 8 uses. Works on every TFC mud, every TFC muddy roots block, vanilla mud and muddy mangrove roots.
- Fits on a TFC tool rack.

### Net
- Recipe (shaped, diagonal): three sticks and one wool or silk cloth.
  ```
  . . S
  . S C
  S . .
  ```
- Right click a bee to catch it as a Bee item.
- Right click a TFC water creature that is **out of water** (a fish you just reeled in, a beached squid, a crab, a
  jellyfish) to catch it. You get the same items as if you had killed it, and it is gone. Creatures still in water
  can't be caught, and neither can the big ones that need large bait (orcas and dolphins).
- Be quick: TFC fish only survive a few seconds out of water.
- 64 uses. Fits on a TFC tool rack.

### Worm and Bee
- Small fishing bait. Put them on any TFC fishing rod that takes small bait (copper, bronze and better).

## For modpack makers

### Config (`config/creepycrawliesport-server.toml`, synced to clients)
A copy in a world's `serverconfig/` folder overrides it for that world.

| Option | Default | Range | What it does |
|---|---|---|---|
| `wormChance` | 0.2 | 0 to 1 | Chance that one worm stick dig finds worms. |
| `rainMultiplier` | 1.5 | 0 to 100 | Multiplier on the chance while it rains at the block. The result is capped at 1. |
| `wormstickUseTicks` | 72 | 2 to 72000 | How long one dig takes, in ticks. |

Durability (worm stick 8, net 64) is fixed at registration. Change it with KubeJS if needed:
```js
ItemEvents.modification(event => {
  event.modify('creepycrawliesport:net', item => { item.maxDamage = 128 })
})
```

### Tags
| Tag | Default | Used for |
|---|---|---|
| `#creepycrawliesport:worms_can_spawn_on` (block) | `#tfc:mud`, all `tfc:muddy_roots/*`, `minecraft:muddy_mangrove_roots` | Blocks the worm stick works on |
| `#creepycrawliesport:net_catches_as_bee` (entity type) | `minecraft:bee` | Mobs the net turns into a Bee item |
| `#creepycrawliesport:net_cannot_catch` (entity type) | `#tfc:needs_large_fishing_bait` | TFC water creatures the net refuses |
| `#tfc:small_fishing_bait` (item) | adds `creepycrawliesport:worm`, `creepycrawliesport:bee` | TFC fishing bait |
| `#tfc:usable_on_tool_rack` (item) | adds the net and the worm stick | TFC tool rack |

The net only acts on TFC water creatures (anything TFC marks as aquatic) and on the bee tag.

### Data files
- `data/creepycrawliesport/loot_table/gameplay/worm_stick.json`: what one successful dig gives (one worm). It is a
  `minecraft:block` loot table, so conditions such as `match_tool` or block state checks work. Replace it with a
  datapack or KubeJS to give more worms or other finds.
- `data/creepycrawliesport/recipe/wormstick.json` (TFC `advanced_shapeless_crafting`) and `net.json` (shaped).
  Override or remove them with a datapack, or with KubeJS `event.remove({ id: 'creepycrawliesport:net' })`.

### Events (KubeJS without a plugin)
Both are NeoForge events, fired on the server. KubeJS can listen to them with `NativeEvents`; KubeJS is never needed.

`dev.travelboy.creepycrawliesport.event.WormStickDigEvent`: a dig on a valid block finished. `getPlayer()`,
`getPos()`, `getState()`, `getChance()` and `setChance(double)`; cancel it to find nothing.
```js
// server_scripts: worms are guaranteed on TFC mollisol mud
NativeEvents.onEvent('dev.travelboy.creepycrawliesport.event.WormStickDigEvent', e => {
  if (e.getState().block.id == 'tfc:mud/mollisol') e.setChance(1)
})
```

`dev.travelboy.creepycrawliesport.event.NetCatchEvent`: the net is about to catch a mob. `getPlayer()`,
`getTarget()` and `getDrops()` (a list you can change); cancel it to leave the mob alone.
```js
NativeEvents.onEvent('dev.travelboy.creepycrawliesport.event.NetCatchEvent', e => {
  if (e.getTarget().type == 'tfc:jellyfish') e.setCanceled(true)
})
```

## Differences from the original
- Mod id `creepycrawliesport` instead of `creepycrawlies`, so item ids are `creepycrawliesport:worm` and so on.
- TFC 4.2 replaced its soils (silt, loam and so on) with new ones, so the worm stick now works on every TFC mud and
  muddy roots block instead of a list of the old soils.
- Bees are recognised by entity type (a tag) instead of by the name "Bee", so name tags and other languages don't
  matter.
- The rain bonus works. The original checked for rain inside the mud block itself, which is never true, so the
  bonus never applied there.
- When your inventory is full, catches and worms drop at your feet instead of being lost.
- The net only works on the server side, so the caught mob no longer flickers on the client first.
- The numbers above are configurable, the dig result is a loot table, and two events were added for scripts.

## Building from source
Java 21. `./gradlew build` puts the jar in `build/libs`. `./gradlew runGameTestServer` runs the GameTests in
`src/gameTest` (worm stick digging, net catches on land, in water and on bees, recipes and tags).

## Branches
- `1.21.1`: this port (NeoForge 1.21.1, TFC 4.2). There is no `1.20.1` branch: on 1.20.1 use the original mod.

## License and credits
MIT, like the original. Copyright (c) 2024 RTCornejo; see `LICENSE`, which also ships inside the jar.
TFC: Creepy-crawlies, its textures and ideas by RTCornejo. This port by Travelboy22.
