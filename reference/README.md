# 参考模组（纹理制作）

由 `tools/fetch_reference_mods.py` 下载。jar 不提交到版本库（见 `.gitignore`）。

用途：提取各模组的材料/矿石/锭/装备纹理，作为 SpearCore Integration 长矛纹理的配色与像素风格参考。

## Minecraft 1.20.1

| 中文名 | 模组 | 版本 | 加载器 | 文件 | 大小 |
| --- | --- | --- | --- | --- | --- |
| 天境 | The Aether（aether） | 1.5.2 | NeoForge | `aether-1.20.1-1.5.2-neoforge.jar` | 37.9 MiB |
| 高级下界合金 | Advanced Netherite（advancednetherite） | 2.1.3 | Forge | `advancednetherite-forge-2.1.3-1.20.1.jar` | 0.5 MiB |
| 幽邃黑暗 | Deeper and Darker（deeperdarker） | 1.3.3 | Forge | `deeperdarker-forge-1.20.1-1.3.3.jar` | 17.0 MiB |
| 更好的末地 | BetterEnd（betterend） | 20.0.18 | Forge | `better-end-20.0.18.jar` | 93.2 MiB |
| 更好的下界 | BetterNether（betternether） | 20.0.16 | Forge | `better-nether-20.0.16.jar` | 25.4 MiB |
| 生于混沌 | Born in Chaos（born_in_chaos_v1） | 1.7.5 | Forge | `born_in_chaos_[Forge]1.20.1_1.7.5.jar` | 11.3 MiB |
| 龙战利品 | DragonLoot (Enderdragon Loot)（dragonloot） | 1.1.16 | Forge | `dragonloot-1.1.16-1.20.1-forge.jar` | 0.2 MiB |
| 冰火传说社区版 | Ice and Fire: Community Edition（iceandfire） | 1.2.7 | Forge | `IceAndFireCE-1.2.7-1.20.1-forge.jar` | 19.3 MiB |
| 末影合金 | Enderite Mod（enderitemod） | 1.5.1 | Forge | `enderitemod-1.5.1-1.20.1-forge.jar` | 2.5 MiB |
| All the Ores | ATO - All the Ores（alltheores） | 2.2.4 | Forge | `alltheores-1.20.1-47.1.3-2.2.4.jar` | 1.0 MiB |

## Minecraft 1.21.1

| 中文名 | 模组 | 版本 | 加载器 | 文件 | 大小 |
| --- | --- | --- | --- | --- | --- |
| 暮色森林 | The Twilight Forest（twilightforest） | 4.8.3345 | NeoForge | `twilightforest-1.21.1-4.8.3345-universal.jar` | 25.9 MiB |
| 天境 | The Aether（aether） | 1.5.10 | NeoForge | `aether-1.21.1-1.5.10-neoforge.jar` | 38.4 MiB |
| 高级下界合金 | Advanced Netherite（advancednetherite） | 2.3.1 | NeoForge | `advancednetherite-neoforge-2.3.1-1.21.1.jar` | 0.5 MiB |
| 幽邃黑暗 | Deeper and Darker（deeperdarker） | 1.4.1 | NeoForge | `deeperdarker-neoforge-1.21.1-1.4.1.jar` | 3.7 MiB |
| 更好的下界 | BetterNether（betternether） | 21.0.34 | NeoForge | `BetterNether-21.0.34.jar` | 25.5 MiB |
| 生于混沌 | Born in Chaos（born_in_chaos_v1） | 1.7.6 | NeoForge | `born_in_chaos_[Neoforge]_1.21.1_1.7.6.jar` | 11.3 MiB |
| 龙战利品 | DragonLoot (Enderdragon Loot)（dragonloot） | 1.1.16 | NeoForge | `dragonloot-1.1.16-1.21.1-neoforge.jar` | 0.2 MiB |
| 冰火传说社区版 | Ice and Fire: Community Edition（iceandfire） | 2.0 | NeoForge | `iceandfire-2.0.jar` | 19.8 MiB |
| 末影合金 | Enderite Mod（enderitemod） | 1.6.3 | NeoForge | `enderitemod-neoforge-1.6.3.jar` | 0.5 MiB |
| All the Ores | ATO - All the Ores（alltheores） | 3.2.0 | NeoForge | `alltheores-3.2.0_neoforge_1.21.1.jar` | 1.6 MiB |

## 说明

- **天境**（The Aether，1.20.1: neoforge / 1.21.1: neoforge）：1.20.1 官方只发布 Fabric/NeoForge 构建，没有 Forge 版；纹理与加载器无关。
- **更好的末地**（BetterEnd，1.20.1: forge / 1.21.1: neoforge）：1.20.1 使用 Before Dawn Forge 移植；1.21.1 使用 New Dawn NeoForge 移植。
- **更好的下界**（BetterNether，1.20.1: forge / 1.21.1: neoforge）：1.20.1 使用 Before Dawn Forge 移植；1.21.1 使用 New Dawn NeoForge 移植。
- **龙战利品**（DragonLoot (Enderdragon Loot)，1.20.1: Forge / 1.21.1: NeoForge）：CurseForge 上的 Forge/NeoForge 发行版（1.1.16），不是 Modrinth 的 Fabric 版。
- **冰火传说社区版**（Ice and Fire: Community Edition，1.20.1: forge / 1.21.1: neoforge）：1.21.1 选择稳定版 2.0，跳过 2.1-beta.1。

## 使用建议

- 直接改后缀为 `.zip` 或用解压工具打开 jar，纹理在 `assets/<modid>/textures/`。
- 金属/矿石类材料通常在 `textures/item/`（锭、粒、粉）与 `textures/block/`（矿石、块）。
- 龙鳞/龙钢等特殊材料可在对应模组的 `textures/item/` 下按关键字搜索。
- 运行前置已放在 `reference/deps/`（BCLib、WunderLib、WorldWeaver、Architectury、Jupiter、Uranus、GeckoLib、owo-lib、Accessories），由 runClient 自动加载。

完整文件名、SHA-1 与来源链接见 `manifest.json`。
