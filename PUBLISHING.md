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
| `MODRINTH_TOKEN` | Modrinth 个人访问令牌，需要能写入 `spearcore-integration` 项目的版本。在 <https://modrinth.com/settings/pats> 创建。 |
| `CURSEFORGE_TOKEN` | CurseForge API token，在 <https://legacy.curseforge.com/account/api-tokens>（或 <https://console.curseforge.com/>）获取。 |
| `CURSEFORGE_PROJECT_ID` | CurseForge 项目的数字 ID（项目创建后，在项目后台或项目 URL 中查看）。 |

> CurseForge 项目必须先创建好。`publish.yml` 中的 Modrinth 项目 ID 固定为 `jYo0aPnQ`
> （`spearcore-integration`），SpearCore 依赖的 Modrinth 项目 ID 为 `V8rh24lv`（`spear-core`）；
> 如果重建项目或迁移仓库，需要同步修改 `publish.yml`。

### 2. 检查 `gradle.properties`

发布版本号来自 `mod_version`。`publish.yml` 会校验 Release 标签与它一致（标签可以写 `v0.1.0` 或 `0.1.0`）。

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
   - 两个版本号相同，但各自是独立版本记录；都带 `SpearCore` 必需依赖（Modrinth）和 `client | server` 环境；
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

- 工作流不会自动创建 GitHub Release 附件，文件只上传到 Modrinth 与 CurseForge。
- CurseForge 的 SpearCore 依赖关系没有自动配置（缺少其 CurseForge 项目 ID）；如果后续需要，
  可在 `publish.yml` 的 `dependencies` 中补充 `{curseforge:<id>}` 并去掉 `#(ignore:curseforge)`。
- 参考模组 jar 只用于本地开发客户端，CI 构建不需要也不会下载它们。
