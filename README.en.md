<p align="center">
  <img src="common/src/main/resources/sci.png" width="144" height="144" alt="SpearCore Integration">
</p>

<h1 align="center">SpearCore Integration</h1>

<p align="center"><a href="README.md">简体中文</a> · English</p>

An addon that brings spears, recipes, and weapon traits from other mods into the SpearCore combat system. [SpearCore](https://modrinth.com/mod/spear-core)

## Integrations

Version 0.3.0 for Forge 1.20.1 supports 11 mods: 9 content integrations (23 spears and 3 spear tips), plus Tinkers' Construct (a modular spear) and Json Things (a custom spear item type). Each integration registers its items and recipes when its source mod is installed. Spears appear in the SpearCore: Integration creative tab and after their matching swords in the source tabs.

| Mod | Forge 1.20.1 | NeoForge 1.21.1 | Content |
| --- | --- | --- | --- |
| BetterEnd | Supported | Supported | Thallasium, Terminite, and Aeternium spears and tips |
| BetterNether | Supported | Supported | Cincinnasite, Cincinnasite-Diamond, Nether Ruby, and Fireruby spears |
| The Twilight Forest | Supported | Supported | Ironwood, Steeleaf, Knightmetal, and Fiery spears |
| Advanced Netherite | Supported | Supported | Netherite-Iron, Netherite-Gold, Netherite-Emerald, and Netherite-Diamond spears |
| DragonLoot | Supported | Supported | Dragon Spear |
| Ice and Fire: Community Edition | Supported | Supported | Fire, Frost, and Lightning Dragonsteel spears |
| Enderite Mod | Supported | Supported | Enderite Spear |
| ProjectE | Supported | Supported | Dark Matter Spear and Red Matter Spear |
| ManaitaPlus Legacy | Supported | Supported | Manaita Spear |
| Tinkers' Construct | Supported | Not implemented | Modular spear (dedicated spear head + two tool handles, with Part Builder and three cast variants) assembled, modified, and repaired at the Tinker Station |
| Json Things | Supported | Not implemented | Custom item type `spearcore_integration:spear` that defines spears through Thing Packs |
| The Aether | No upstream Forge build | Planned | |
| Deeper and Darker | Planned | Planned | |
| Born in Chaos | Planned | Planned | |
| All the Ores | Planned | Planned | |

### New in 0.2.0

- Craft the **Dark Matter Spear** with two Dark Matter and a diamond. Charge hits deal 25% more damage.
- Upgrade a Dark Matter Spear with two Red Matter to craft the **Red Matter Spear**. Charge hits deal 50% more damage. Both matter spears have no durability loss and cannot be enchanted.
- Craft the **Manaita Spear** with two eligible Manaita blocks and a Manaita Hook. Hits deal at least 1,024 damage before armor, and the spear has no durability loss.
- BetterEnd and BetterNether spear models load textures directly from their source mods.

### Tinkers' Spear (Forge 1.20.1)

- Assemble `spearcore_integration:tinkers_spear` at a Tinker Station using a dedicated `spearcore_integration:tinkers_spear_head` and two `tconstruct:tool_handle` parts. A head costs two material units: use the Part Builder for craftable materials or the Casting Table for metals.
- Pour 90 mB of molten gold over a spear head to make a reusable Gold Cast, consuming the original head. Sand and Red Sand Casts are consumed when casting a head; make either by molding it on the Casting Table or through its Part Builder recipes.
- Materials, modifiers, durability, and broken state are stored by Tinkers' `ToolDefinition` / `ToolStack`; SpearCore handles stab, charge, and sprint-hit combat. The bridge only listens to Forge's `LivingHurtEvent` and `LivingDamageEvent`, applying the `MELEE_DAMAGE` and `MELEE_HIT` `afterMeleeHit` hooks. It never calls the full `ToolAttackUtil`, avoiding double damage, knockback, or durability loss.
- A broken spear cannot deal stab or charge damage, does not disappear, and can still be repaired at the Tinker Station. Materials determine attack stats, durability, and the independent appearances of the head and handle; different material or modifier combinations are different `ItemStack`s of the same item ID.
- The spear head sets the charge speed damage multiplier: wood 0.80×, stone and bone 0.90×, copper 1.05×, flint and manyullyn 1.10×, hepatizon 1.15×, and cobalt 1.20×. Iron and unlisted materials keep 0.95×. This scales the speed-based bonus, not total damage, and leaves jabs and handle rules unchanged. Pack authors can edit `materials` in the `spearcore_integration:head_charge` module of the spear's tool definition.
- Verified modifier examples: Sharpness (attack attribute), Fiery (hit callback), and Reinforced (durability loss).
- First-version limits: action parameters (attack range, stab/charge timing, sounds, condition thresholds) stay fixed to SpearCore's iron spear baseline instead of scaling with materials; only the two melee hooks above are bridged, so not every Tinkers modifier or behavior is supported; no modifier-specific visual overlays or spear throwing. Common materials such as wood, stone, flint, bone, copper, iron, cobalt, and manyullyn have dedicated palette sprites; materials with no matching sprite use Tinkers' resource-pack fallback. Requires Tinkers' Construct `>= 3.12.1.231`; Mantle is Tinkers' own dependency, not a global prerequisite of this mod.

### Json Things Custom Spears (Forge 1.20.1)

- Registers the custom Json Things item type `spearcore_integration:spear` during mod construction, before Thing Packs are parsed; the factory returns real SpearCore spear objects. Requires Json Things `>= 0.9.13`.
- Item IDs in a Thing Pack come from their file paths. The example pack in `examples/thing_pack_demo/` is not enabled by the release JAR; copy it into the game directory's `thingpacks/` to use it. `examples/bad_thing_pack/` contains invalid definitions for rejection testing.
- Supported item fields:
  - `type`: required, `spearcore_integration:spear`.
  - `max_damage`: required positive integer (1–1,000,000), used as the single durability source for the item, `ItemStack`, and SpearCore `SpearStats`.
  - `max_stack_size`: optional; only `1` is allowed, and the factory also enforces a stack size of 1 when omitted.
  - `group`: optional creative tab ID.
  - `spear`: required object.
    - `attack_damage_bonus`: JSON number in 0–64, mapped to SpearCore's attack damage bonus.
    - `charge_damage_multiplier`: JSON number in 0–8, mapped to SpearCore's charge speed-damage term multiplier, not a global damage multiplier.
- Unknown fields, non-integer/non-number values, out-of-range values, and missing fields are rejected; the log contains the Thing Pack item ID, field, and reason. Definitions that try to overwrite an existing registry ID (such as `minecraft:diamond`) or use the reserved `spearcore_integration` namespace are also rejected without touching the original item.
- Hot reload limit: `/reload` does not register new items or modify existing items; Thing Packs are only parsed on cold start. Files at the same path across multiple Thing Packs follow normal resource-pack priority override rather than being merged as duplicates.
- First-version scope: SpearCore behavior fields beyond those listed above, events, scripts, custom food, containers, and similar features are not supported.

## Installation

1. Choose the release for Minecraft 1.20.1 Forge or Minecraft 1.21.1 NeoForge.
2. Install the matching version of SpearCore and the mods you want to integrate.
3. Put the integration JAR in `mods/`. [GitHub Releases](../../releases)

Development builds use Forge 47.4.29 and NeoForge 21.1.238. Each enabled integration also inherits its source mod's loader requirements.

## Build

With JDK 17 and 21 available, run the following commands.

```bash
python .github/scripts/fetch_spearcore.py
./gradlew build
```

The JARs are written to `forge-1.20.1/build/libs/` and `neoforge-1.21.1/build/libs/`. Each module's `runClient` loads the matching local reference mods from `reference/mods` and `reference/deps`. See [PUBLISHING.md](PUBLISHING.md) for the release workflow and credentials.

The optional Forge 1.20.1 compile dependencies added for these integrations are pinned to Tinkers' Construct `3.12.1.231`, Mantle `1.11.128`, and Json Things `0.9.13`, resolved from Modrinth Maven and CurseMaven. They are `compileOnly` and are never embedded or repackaged into this mod's JAR. To build only the Forge module, run `./gradlew :forge-1.20.1:build`.

## License

Code is licensed under [MIT](LICENSE). Original artwork is licensed under [CC BY 4.0](LICENSE-ASSETS.md). See [NOTICE.md](NOTICE.md) for upstream BetterEnd and BetterNether licenses and attribution.
