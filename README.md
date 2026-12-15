<p align="center">
  <img src="common/src/main/resources/sci.png" width="144" height="144" alt="SpearCore Integration">
</p>

<h1 align="center">SpearCore Integration</h1>

<p align="center">为 <a href="https://center.mcmod.cn/863182/">SpearCore</a> 提供其他模组联动长矛的附属模组</p>

---

## 简介

**SpearCore Integration**（`spearcore_integration`）是 SpearCore 的联动附属：
把其他模组里的金属、宝石、龙鳞等材料做成 SpearCore 体系下的长矛，并移植对应纹理、模型和配方。

当前同时支持：

| Minecraft | 加载器 | 状态 |
| --- | --- | --- |
| 1.20.1 | Forge 47.4.29+ | 支持 |
| 1.21.1 | NeoForge 21.1.217+ | 支持 |

## 联动列表

| 联动模组 | 1.20.1 | 1.21.1 | 说明 |
| --- | --- | --- | --- |
| 更好的末地（BetterEnd） | 完全支持 | 完全支持 | 3 把矛 + 3 个矛头 |
| 更好的下界（BetterNether） | 完全支持 | 完全支持 | 4 把矛 |
| 暮色森林（The Twilight Forest） | 完全支持 | 完全支持 | 4 把矛：铁木 / 钢叶 / 骑士金属 / 炽铁 |
| 天境（The Aether） | 无对应版本（Forge） | 计划中 | 1.20.1 官方只有 Fabric/NeoForge 构建 |
| 高级下界合金（Advanced Netherite） | 完全支持 | 完全支持 | 4 把矛：下界合金-铁 / 金 / 绿宝石 / 钻石 |
| 幽邃黑暗（Deeper and Darker） | 计划中 | 计划中 | — |
| 生于混沌（Born in Chaos） | 计划中 | 计划中 | — |
| 龙战利品（DragonLoot） | 完全支持 | 完全支持 | 龙鳞矛 |
| 冰火传说社区版（Ice and Fire: CE） | 完全支持 | 完全支持 | 3 把龙钢矛：火 / 冰 / 闪电 |
| 末影合金（Enderite Mod） | 完全支持 | 完全支持 | 末影合金矛 |
| All the Ores | 计划中 | 计划中 | — |
| 砧板传承 | 计划中 | 计划中 | — |
| 等价交换重制版 | 计划中 | 计划中 | — |

目前已完全支持 **7 个联动模组**，共 **20 把矛 + 3 个矛头**；天境 1.21.1、幽邃黑暗、生于混沌、
All the Ores、砧板传承、等价交换重制版仍在计划中，其中天境 1.20.1 没有 Forge 构建。

### 状态说明

- **完全支持**：物品、纹理、模型、配方和标签均已实现。
- **计划中**：已列入联动计划，尚未实现。
- **无对应版本**：上游模组在该加载器/版本没有可用构建。

## 已实现联动

| 来源 | 长矛 |
| --- | --- |
| BetterEnd | 塔拉斯金矛（Thallasium）、终末合金矛（Terminite）、太古合金矛（Aeternium） |
| BetterEnd | 塔拉斯金矛头、终末合金矛头、太古合金矛头 |
| BetterNether | 辛辛那金矛（Cincinnasite）、镶钻辛辛那金矛、下界红宝石矛、烈焰红宝石矛 |
| The Twilight Forest | 铁木矛（Ironwood）、钢叶矛（Steeleaf）、骑士金属矛（Knightmetal）、炽铁矛（Fiery） |
| Advanced Netherite | 下界合金-铁矛、下界合金-金矛、下界合金-绿宝石矛、下界合金-钻石矛 |
| DragonLoot | 龙鳞矛（Dragon Spear） |
| Ice and Fire: Community Edition | 龙钢火矛、龙钢冰矛、龙钢闪电矛 |
| Enderite Mod | 末影合金矛（Enderite Spear） |

- 共 **20 把矛 + 3 个矛头**，注册在 `spearcore_integration:*`，创造栏为「长矛核心集成：长矛」。
- 数值映射到 SpearCore 的 `BaseSpearItem` / `SpearStats`：耐久、蓄力/伤害倍率、延迟和三段条件
  均来自各联动模组的高版本实现。
- 烈焰红宝石矛会自带 `betternether:ruby_fire`；炽铁矛保留动态纹理。
- 配方：
  - BetterEnd：铁砧制作矛头 → 锻造模板组装 → 熔炼/高炉回收。
  - BetterNether：工作台斜向合成 → 锻造模板升级。
  - Twilight Forest / Advanced Netherite / Ice and Fire / Enderite / DragonLoot：按各自材料体系
    移植合成/锻造/升级配方。
  - 全部配方带 `mod_loaded` 条件，只有安装对应模组时才会加载。
- 物品加入 `spearcore:spears` / `minecraft:spears`，并使用 `repair/*` 标签作为修理材料。

## 安装

1. 安装对应版本的 **SpearCore**（必需前置）。
2. 可选：安装任意已支持的联动模组：BetterEnd、BetterNether、The Twilight Forest、
   Advanced Netherite、DragonLoot、Ice and Fire: CE、Enderite Mod。只有安装后对应配方才会生效。
3. 把本模组的 jar 放进 `mods/`：
   - Forge 1.20.1：`spearcore_integration-forge-1.20.1-*.jar`
   - NeoForge 1.21.1：`spearcore_integration-neoforge-1.21.1-*.jar`

## 构建

```bash
# 1. 获取 SpearCore 依赖（从 Modrinth 下载到 libs/，也可按 libs/README.md 手动放入）
python .github/scripts/fetch_spearcore.py
# 2. 构建
./gradlew build
```

产物：

- `forge-1.20.1/build/libs/spearcore_integration-forge-1.20.1-*.jar`
- `neoforge-1.21.1/build/libs/spearcore_integration-neoforge-1.21.1-*.jar`

开发运行：

```bash
./gradlew :forge-1.20.1:runClient
./gradlew :neoforge-1.21.1:runClient
```

`runClient` 会自动加载 `reference/mods` 与 `reference/deps` 下的参考模组；这些 jar 不提交到仓库。
如需服务端联调，可加 `-PwithReferenceServer`。

## 发布

推送版本标签并发布 GitHub Release 后，[`.github/workflows/publish.yml`](.github/workflows/publish.yml)
会自动构建并通过 mc-publish 上传 Modrinth 与 CurseForge；需要配置的 Secrets 和发布流程见
[PUBLISHING.md](PUBLISHING.md)。

## 项目结构

```
common/            # 版本无关的共享代码与资源
forge-1.20.1/      # Forge 1.20.1
neoforge-1.21.1/   # NeoForge 1.21.1
tools/             # 参考模组下载 / 长矛资源生成脚本
libs/              # 本地 SpearCore jar（不提交）
reference/         # 参考模组、运行前置、高版本 jar（jar 不提交）
```

## 鸣谢与许可

- **SpearCore**：Lyingice。
- **BetterEnd / BetterNether**：BetterX Team、paulevsGitch 与 New Dawn 维护者 Raijin（Reijin2312）。
  本模组移植的长矛纹理、模型和配方来自其 MIT 许可的上游项目；完整版权与许可文本见
  [NOTICE.md](NOTICE.md)。
- **The Twilight Forest、Advanced Netherite、DragonLoot、Ice and Fire: Community Edition、
  Enderite Mod**：名称、物品与配方概念归各自作者所有；本仓库提供的是非官方联动实现，
  与上游无隶属关系。
- **许可**：本模组代码采用 [MIT](LICENSE)；纹理、模型等美术资产采用 [CC BY 4.0](LICENSE-ASSETS.md)。从 BetterEnd / BetterNether 移植的内容保留上游 MIT 版权与许可声明，详见 [NOTICE.md](NOTICE.md)。

源码：<https://github.com/lyingice/SpearcoreIntegration>
