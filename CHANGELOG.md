# Changelog

## 5.1-together.1

Custom Forge 1.20.1 build for Integrated Together. Server-side only.

### YUNG's Better End Island

- Crystal respawn no longer treats YUNG's central summoning crystals as fight crystals. Those crystals sit near the redesigned portal, can be invulnerable, and previously slipped past the hard-coded `(0, 65, 0)` ignore check, so they could respawn in the tower.
- Fight crystals are snapshotted from the crystals actually present in the arena at fight start, then respawned at those recorded world positions. This follows YUNG's relocated towers instead of vanilla spike coordinates.
- Player-placed crystals stay ignored. Summoning crystals near the real portal are ignored on both the first fight and later resummons.
- Podium, melee-add, lightning and explosion origins now use the real perch / portal height from the world. The old `(0, 68, 0)` and `y=65` assumptions missed YUNG's tower and portal heights, so adds could spawn inside the tower and explosion rings could skip the island.
- Landing fireballs use distance from the real perch instead of `x + z > 15`.
- The custom fight no longer stays marked running before YUNG summons the dragon, so Endermen are not cancelled across the island during the pre-fight approach.
- Dragon path nodes are rebuilt from the real terrain after vanilla initializes its 24-node graph. YUNG's pillars sit farther out (radius 54) and are much taller, and the central tower is 29 blocks wide, so vanilla rings at 20 / 40 / 60 and heightmap+5/+15 sent the dragon through towers and into the ground. Nodes are pushed out of those footprints and raised above nearby obstacles. Landing, takeoff and death targets use the real perch (the tower roof on YUNG's island) instead of a vanilla fountain height.
- Fly targets that sit inside or below towers are lifted by the configured clearance. Vanilla pathing is left unchanged when YUNG's mod is not installed, or when `yungIslandCompat` is false.

### Lag

- Custom fight work runs only on the End level tick END phase, so it no longer runs twice per tick.
- Dragon max-health setup is no longer reapplied every tick while the dragon is at full health.
- Arena portal / perch / crystal scans are bounded boxes and cached for 40 ticks. Path nodes rebuild at most every 40 ticks.
- Lightning waves, explosion waves, sitting adds, crystal-death mobs and crystal-respawn mobs are capped.
- New config can disable explosion circles, landing fireballs and crystal-respawn warning lightning, and can slow the custom fight tick interval.

### New config keys

Existing keys are unchanged. New keys, with defaults:

- `yungIslandCompat` (true)
- `pathingClearance` (10, range 4-24)
- `maxLightningPerWave` (12, range 0-64)
- `maxExplosionsPerWave` (10, range 0-64)
- `maxMeleeAdds` (8, range 0-32)
- `maxCrystalDeathMobs` (6, range 0-16)
- `maxCrystalRespawnMobs` (4, range 0-16)
- `disableExplosions` (false)
- `disableLandingFireballs` (false)
- `disableRespawnWarningLightning` (false)
- `fightWorkInterval` (1, range 1-10)
