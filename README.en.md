<p align="center">
  <img src="common/src/main/resources/sci.png" width="144" height="144" alt="SpearCore Integration">
</p>

<h1 align="center">SpearCore Integration</h1>

<p align="center"><a href="README.md">简体中文</a> · English</p>

An addon that brings spears, recipes, and weapon traits from other mods into the SpearCore combat system. [SpearCore](https://modrinth.com/mod/spear-core)

## Integrations

Version 0.2.0 supports 9 mods, with 23 spears and 3 spear tips. Each integration registers its items and recipes when its source mod is installed. Spears appear in the SpearCore: Integration creative tab and after their matching swords in the source tabs.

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
| The Aether | No upstream Forge build | Planned | |
| Deeper and Darker | Planned | Planned | |
| Born in Chaos | Planned | Planned | |
| All the Ores | Planned | Planned | |

### New in 0.2.0

- Craft the **Dark Matter Spear** with two Dark Matter and a diamond. Charge hits deal 25% more damage.
- Upgrade a Dark Matter Spear with two Red Matter to craft the **Red Matter Spear**. Charge hits deal 50% more damage. Both matter spears have no durability loss and cannot be enchanted.
- Craft the **Manaita Spear** with two eligible Manaita blocks and a Manaita Hook. Hits deal at least 1,024 damage before armor, and the spear has no durability loss.
- BetterEnd and BetterNether spear models load textures directly from their source mods.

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

## License

Code is licensed under [MIT](LICENSE). Original artwork is licensed under [CC BY 4.0](LICENSE-ASSETS.md). See [NOTICE.md](NOTICE.md) for upstream BetterEnd and BetterNether licenses and attribution.
