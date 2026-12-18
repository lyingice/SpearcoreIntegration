<p align="center">
  <img src="common/src/main/resources/sci.png" width="144" height="144" alt="SpearCore Integration">
</p>

<h1 align="center">SpearCore Integration · 长矛核心：集成</h1>

<p align="center">简体中文 · <a href="README.en.md">English</a></p>

为 SpearCore 添加其他模组的材料长矛、配方和武器特性。[SpearCore](https://modrinth.com/mod/spear-core)

## 联动列表

0.2.0 支持 9 个联动模组，共 23 把矛和 3 个矛头。安装来源模组后，对应物品和配方才会加载。长矛会出现在「长矛核心：集成」创造栏中，也会排在来源创造栏的对应剑后面。

| 模组 | Forge 1.20.1 | NeoForge 1.21.1 | 联动内容 |
| --- | --- | --- | --- |
| 更好的末地（BetterEnd） | 支持 | 支持 | 塔拉斯金、终末合金、太古合金矛及矛头 |
| 更好的下界（BetterNether） | 支持 | 支持 | 辛辛那金、镶钻辛辛那金、下界红宝石、烈焰红宝石矛 |
| 暮色森林（The Twilight Forest） | 支持 | 支持 | 铁木、钢叶、骑士金属、炽铁矛 |
| 高级下界合金（Advanced Netherite） | 支持 | 支持 | 铁、金、绿宝石、钻石四种下界合金矛 |
| 龙战利品（DragonLoot） | 支持 | 支持 | 龙矛 |
| 冰火传说社区版（Ice and Fire: CE） | 支持 | 支持 | 火、冰、闪电三种龙钢矛 |
| 末影合金（Enderite Mod） | 支持 | 支持 | 末影合金矛 |
| 等价交换重制版（ProjectE） | 支持 | 支持 | 暗物质矛、红物质矛 |
| 砧板传承（ManaitaPlus Legacy） | 支持 | 支持 | 砧板矛 |
| 天境（The Aether） | 上游无 Forge 构建 | 计划中 | |
| 幽邃黑暗（Deeper and Darker） | 计划中 | 计划中 | |
| 生于混沌（Born in Chaos） | 计划中 | 计划中 | |
| All the Ores | 计划中 | 计划中 | |

### 0.2.0 新武器

- **暗物质矛**用两个暗物质和一个钻石合成，冲刺命中伤害提高 25%。
- **红物质矛**用两个红物质和一把暗物质矛升级，冲刺命中伤害提高 50%。两把物质矛均无耐久损耗，无法附魔。
- **砧板矛**用两个砧板类方块和一个砧板钩合成，无耐久损耗，命中时护甲减免前的伤害至少为 1024 点。
- 更好的末地与更好的下界长矛模型直接引用对应来源模组的贴图。

## 安装

1. 选择 Minecraft 1.20.1 Forge 或 Minecraft 1.21.1 NeoForge 的发行包。
2. 安装对应版本的 SpearCore 和你想启用的联动模组。
3. 将本模组的 JAR 放入 `mods/`。[GitHub Releases](../../releases)

开发构建使用 Forge 47.4.29 和 NeoForge 21.1.238。启用联动时还需满足各来源模组的加载器要求。

## 构建

准备 JDK 17 和 21 后运行以下命令。

```bash
python .github/scripts/fetch_spearcore.py
./gradlew build
```

成品分别在 `forge-1.20.1/build/libs/` 和 `neoforge-1.21.1/build/libs/`。各模块的 `runClient` 会加载 `reference/mods` 和 `reference/deps` 中对应版本的本地参考模组。发布工作流和凭据配置见 [PUBLISHING.md](PUBLISHING.md)。

## 许可

代码采用 [MIT](LICENSE)，原创美术采用 [CC BY 4.0](LICENSE-ASSETS.md)。BetterEnd、BetterNether 移植内容的上游许可与署名见 [NOTICE.md](NOTICE.md)。
