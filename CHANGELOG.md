# 0.3.41-alpha

- Replace flat Dexterity, Archery and Magicka damage with configurable linear percentage multipliers; all default to +50% at level 50.
- Scale standard arrows, crossbow fireworks, Draugr frost/fire projectiles and supported player-owned staff summons. Replace Utility 1.0.19's flat magic additions for Fireball and Sonorous staffs.
- Add 30 level-50 skill/global XP sliders with server-authoritative operator/host editing, sync and JSON persistence.
- Independently adjust mob, dragon, block/ore, fishing, cooking, bottle, trading and breeding blue XP weights, including zero.
- Correct the skill grid offset again: runtime draw origin and widget anchors move one GUI pixel left.
- Preserve defaults of every non-damage skill, player data, blacklist and prior mob/mining XP rates.

# 0.3.40-alpha

- Global blue LevelZ mob XP: +25%, including both dragon XP paths.
- Global blue LevelZ mining XP: −75%, retaining the 0.3.39 blacklist and ordinary Minecraft XP.
- Fractional XP awards round probabilistically without introducing a minimum-one floor.
- Shift the skill grid, icons, text, and actual clickable widgets one GUI pixel left; preserve panel size and tab anchors.
- No dependency, balance cap, player data, or config schema changes.

# 0.3.39-alpha

- Add a configurable block blacklist for blue LevelZ XP.
- Default to all vanilla and Deeper and Darker sculk variants; preserve normal XP.
- Support exact registry IDs and `*` wildcards in `config/goosker_levelz_overhaul.json`.
- Retain previous policy on invalid config and never overwrite malformed user config.

# 0.3.38-alpha

- Vitality toughness: +4.00 -> +10.0 maximum.
- Activity exhaustion reduction: 40% -> 100%; damage-related exhaustion is exempt from reduction.
- Villager and wandering trader discounts: 36% -> 95% maximum.
- Smithing total cooking XP: 250% -> 200% maximum.
- Replaces LevelZ native bonus ore duplication with a progressive 1x -> 3x drop multiplier, using a Fortune-free tool copy. Silk Touch and the held item's enchantments are preserved.
- Husbandry produce: 6.5x average -> 7x average total drops; UI shows percentages.
- Breeding skill XP: fixed 2x -> progressive 100%..200%, with native constant XP disabled.
- Central Satisfying Buttons tab coverage and direct active/clickable detection for LevelZ widgets. Existing custom back-arrow coverage retained, duplicate inventory-only hover hooks removed.
- Keeps all 0.3.37 panel, Inventory tooltip, maximum tooltip, breeding, and configuration-order fixes.

Validation: full Java 17 compilation; 5,327 runtime checks in an isolated Fabric 1.20.1 server; 100 Fortune III ore rolls all returned exactly three diamonds; Silk Touch returned one ore block; actual wheat extras, toughness, damage/activity exhaustion, seeded breeding XP (6/9/12 at levels 0/25/50), and actual smelting bonus XP at 0/25/50 passed. Standalone 5,100-outcome ore probability test passed. Ten patched classes transformed successfully on the client with Satisfying Buttons 1.1.2 present. No graphical/audio playtest was performed.
