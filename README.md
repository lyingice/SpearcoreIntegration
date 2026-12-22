<p align="center">
  <img src="common/src/main/resources/sci.png" width="144" height="144" alt="SpearCore Integration">
</p>

<h1 align="center">SpearCore Integration · 长矛核心：集成</h1>

<p align="center">简体中文 · <a href="README.en.md">English</a></p>

为 SpearCore 添加其他模组的材料长矛、配方和武器特性。[SpearCore](https://modrinth.com/mod/spear-core)

## 联动列表

0.3.0 的 Forge 1.20.1 版支持 11 个联动模组：9 个内容联动（共 23 把矛和 3 个矛头），以及匠魂（模块化长矛）和 Json Things（自定义矛物品类型）。安装来源模组后，对应物品和配方才会加载。长矛会出现在「长矛核心：集成」创造栏中，也会排在来源创造栏的对应剑后面。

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
| 匠魂（Tinkers' Construct） | 支持 | 未实现 | 模块化长矛（专用矛头 + 两个工具手柄，支持部件台与三种铸模），在工匠站组装、强化与修理 |
| Json Things | 支持 | 未实现 | 自定义物品类型 `spearcore_integration:spear`，由 Thing Pack 定义长矛 |
| 天境（The Aether） | 上游无 Forge 构建 | 计划中 | |
| 幽邃黑暗（Deeper and Darker） | 计划中 | 计划中 | |
| 生于混沌（Born in Chaos） | 计划中 | 计划中 | |
| All the Ores | 计划中 | 计划中 | |

### 0.2.0 新武器

- **暗物质矛**用两个暗物质和一个钻石合成，冲刺命中伤害提高 25%。
- **红物质矛**用两个红物质和一把暗物质矛升级，冲刺命中伤害提高 50%。两把物质矛均无耐久损耗，无法附魔。
- **砧板矛**用两个砧板类方块和一个砧板钩合成，无耐久损耗，命中时护甲减免前的伤害至少为 1024 点。
- 更好的末地与更好的下界长矛模型直接引用对应来源模组的贴图。

### 匠魂长矛（Forge 1.20.1）

- 匠魂长矛 `spearcore_integration:tinkers_spear` 在工匠站用专用长矛头 `spearcore_integration:tinkers_spear_head` 和两个匠魂工具手柄 `tconstruct:tool_handle` 组装。矛头用两单位材料：匠魂允许直接制作的材料走部件台，金属走铸造台。
- 用 90 mB 熔金和一个矛头制成可重复使用的金铸模（消耗原矛头）；沙子和红沙铸模各只能浇铸一次。两种沙模都可在铸造台压模或按部件台配方制作。
- 材料、强化、耐久和损坏状态由匠魂 `ToolDefinition` / `ToolStack` 保存；刺击、蓄力与冲刺命中由 SpearCore 结算。桥接只监听 Forge 的 `LivingHurtEvent` / `LivingDamageEvent`，分别应用 `MELEE_DAMAGE` 和 `MELEE_HIT` 的 `afterMeleeHit` 钩子，不调用完整 `ToolAttackUtil`，避免双重伤害、击退或磨损。
- 损坏时无法刺击或蓄力造成伤害，物品不会消失，仍可在工匠站修复。材料决定攻击属性、耐久与矛头和手柄各自的材质外观；不同材料或强化组合表现为同一物品 ID 的不同 `ItemStack`。
- 冲刺速度附伤倍率由矛头材料决定：木 0.80×、石与骨 0.90×、铜 1.05×、燧石与玛玉灵 1.10×、黑曜合金 1.15×、钴 1.20×；铁和其他未配置材料沿用 0.95×。这是冲刺速度附伤的系数，不是总伤害倍率；不改变普通刺击或手柄的规则。包作者可在匠魂长矛工具定义的 `spearcore_integration:head_charge` 模块中调整 `materials`。
- 已验证的强化示例：锋利（改变攻击属性）、火焰附加（命中回调）、加固（改变耐久损耗）。
- 首版限制：动作参数（攻击距离、蓄力/刺击时长、音效、条件阈值等）固定采用 SpearCore 铁矛基线，不随材料变化；只桥接上述两个近战钩子，不保证兼容所有匠魂强化与行为；不显示匠魂强化专属模型或贴图层，不支持投掷。木、石、燧石、骨、铜、铁、钴、玛玉灵等常见材料自带独立调色贴图；没有专用贴图的材料由匠魂按资源包渲染定义回退。需要 Tinkers' Construct `>= 3.12.1.231`；Mantle 是匠魂自身的依赖，不是本模组的全局前置。

### Json Things 自定义矛（Forge 1.20.1）

- 注册自定义 Json Things 物品类型 `spearcore_integration:spear`，在模组构造阶段完成，早于 Thing Pack 解析；工厂返回真正的 SpearCore 矛对象。需要 Json Things `>= 0.9.13`。
- Thing Pack 中的物品 ID 由文件路径决定。示例包位于 `examples/thing_pack_demo/`，不随正式 JAR 自动启用，复制到游戏目录的 `thingpacks/` 后生效；用于测试拒绝行为的非法示例位于 `examples/bad_thing_pack/`。
- 支持的物品字段：
  - `type`：必填，值为 `spearcore_integration:spear`。
  - `max_damage`：必填，正整数（1–1,000,000），同时作为物品、`ItemStack` 与 SpearCore `SpearStats` 的唯一耐久上限来源。
  - `max_stack_size`：可选；只允许 `1`，省略时工厂同样保证堆叠上限为 1。
  - `group`：可选，创造模式物品栏 ID。
  - `spear`：必填对象。
    - `attack_damage_bonus`：0–64 的 JSON 数字，映射到 SpearCore 的攻击伤害加成。
    - `charge_damage_multiplier`：0–8 的 JSON 数字，映射到 SpearCore 的蓄力速度伤害项系数，不是全局伤害倍率。
- 未知字段、非整数/非数字、超范围或缺字段都会被拒绝；拒绝日志包含 Thing Pack 物品 ID、字段和原因。若定义试图占用已存在的注册表 ID（如 `minecraft:diamond`）或保留命名空间 `spearcore_integration`，同样拒绝且不覆盖原物品。
- 热重载限制：`/reload` 不会注册新物品，也不会修改已注册物品；Thing Pack 只在冷启动时解析。多个 Thing Pack 的同路径文件遵循资源包优先级覆盖规则，不按重复定义合并。
- 首版不支持上述字段以外的 SpearCore 行为字段、事件、脚本、自定义食物或容器等能力。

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

Forge 1.20.1 新增的可选联动编译依赖固定为 Tinkers' Construct `3.12.1.231`、Mantle `1.11.128` 和 Json Things `0.9.13`，分别从 Modrinth Maven 与 CurseMaven 解析；它们仅用于编译（`compileOnly`），不会内嵌或重打包进本模组 JAR。只构建 Forge 模块可运行 `./gradlew :forge-1.20.1:build`。

## 许可

代码采用 [MIT](LICENSE)，原创美术采用 [CC BY 4.0](LICENSE-ASSETS.md)。BetterEnd、BetterNether 移植内容的上游许可与署名见 [NOTICE.md](NOTICE.md)。
