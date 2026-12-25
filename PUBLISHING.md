# 发布与自动上传

本项目使用 GitHub Actions 构建双版本，并通过 [mc-publish](https://github.com/Kira-NT/mc-publish) 自动上传到 Modrinth 和 CurseForge。

## 工作流

| 文件 | 触发 | 作用 |
| --- | --- | --- |
| `.github/workflows/build.yml` | push 到 `main`、Pull Request、手动 | 拉取 SpearCore 依赖、构建两个加载器，并上传构建产物 |
| `.github/workflows/publish.yml` | GitHub Release 发布、手动 | 构建并上传 Forge 1.20.1 与 NeoForge 1.21.1 到 Modrinth / CurseForge |

两个工作流都使用 JDK 17（Forge 1.20.1 / `common`）和 JDK 21（NeoForge 1.21.1），并在构建前运行
`python3 .github/scripts/fetch_spearcore.py`，从 Modrinth 上 `spear-core` 项目下载 `gradle.properties`
指定版本的 SpearCore jar 到 `libs/`。

## 一次性配置

### 1. GitHub Secrets

在仓库 `Settings → Secrets and variables → Actions` 添加：

| Secret | 说明 |
| --- | --- |
| `MODRINTH_TOKEN` | 能为本项目创建版本的 Modrinth 令牌。在 <https://modrinth.com/settings/pats> 创建。 |
| `CURSEFORGE_TOKEN` | 能向 CurseForge 项目 `1876733` 上传文件的令牌。在 <https://legacy.curseforge.com/account/api-tokens> 获取。 |

在仓库的 Actions **Variables** 中用 `MODRINTH_PROJECT_ID` 指定项目 ID。工作流保留历史默认值 `jYo0aPnQ`，该 ID 当前无法通过公开 API 读取，需用项目维护者账号确认有效性。SpearCore 的依赖项目 ID 为 Modrinth `V8rh24lv`、CurseForge `1560727`。

### 2. 检查 `gradle.properties`

双端同步发布使用 `mod_version`，Release 标签为 `v<mod_version>`。仅发布 Forge 补丁时，在 `forge_mod_version` 填写 Forge 版本，Release 标签用 `v<forge_mod_version>-forge`，例如 `v0.3.1-forge`，只附 Forge JAR。此标签触发的工作流只构建并上传 Forge，不修改 NeoForge 版本。恢复双端同号发布时，移除 `forge_mod_version` 或将它设为与 `mod_version` 一致。

## 发布流程

1. 更新 `gradle.properties` 里的 `mod_version`（以及 README / 版本说明），提交并推送到 `main`。
2. 在 GitHub 上创建 Release：
   - Tag：`v<mod_version>`，例如 `v0.1.0`；
   - 填写 Release notes（会作为 Modrinth / CurseForge 的 changelog）。
3. 点击 **Publish release**，`publish.yml` 自动执行：
   - 构建 `forge-1.20.1` 与 `neoforge-1.21.1`；
   - 分别调用 mc-publish 上传：
     - Forge：`loaders=forge`、`game-versions=1.20.1`
     - NeoForge：`loaders=neoforge`、`game-versions=1.21.1`
   - 两个版本号相同，各自是独立版本记录。两个平台都标记 SpearCore 为必需依赖，环境为 `client | server`。
   - 如果 Release 勾选了 “Set as a pre-release”，版本类型会上传为 `beta`，否则为 `release`。

## 手动触发 / 试运行

在 Actions → **Publish** → **Run workflow**：

- 勾选 `dry_run`：只构建，不调用 mc-publish（用于验证构建和依赖下载）；
- 不勾选 `dry_run`：用当前分支的 `mod_version` 直接发布；如果该版本已经存在，平台会拒绝重复版本。

## 本地复现 CI 依赖步骤

```bash
python .github/scripts/fetch_spearcore.py          # 只补齐缺失的 jar
python .github/scripts/fetch_spearcore.py --force  # 强制重新下载并校验 SHA1
./gradlew build
```

## 说明

- 创建 GitHub Release 时添加两端 JAR 附件。工作流负责 Modrinth 与 CurseForge 的版本上传。
- 平台独立上传。缺少某站凭据时，该站会跳过，工作流结束时会明确报错。补齐凭据后可从同一版本标签手动触发；已有版本时应先核对该站的文件记录。
- 两站的项目描述支持复制 [English README](README.en.md) 中的联动表和版本内容；项目描述在各站项目编辑页维护。
- 参考模组 jar 用于本地开发客户端。CI 构建只下载 SpearCore 依赖。
