# 本地依赖

`libs/` 存放不会提交到版本库的第三方模组 jar（`.gitignore` 已忽略 `libs/*.jar`）。

构建前需要放入以下两个 SpearCore jar（文件名必须一致）：

| 模块 | 文件 |
| --- | --- |
| `forge-1.20.1` | `spearcore-1.20.1-forge-3.2.1.jar` |
| `neoforge-1.21.1` | `spearcore-1.21.1-neo-3.2.2.jar` |

也可以直接运行 `python .github/scripts/fetch_spearcore.py`，脚本会按 `gradle.properties` 里的版本
从 Modrinth 下载这两个 jar 到 `libs/` 并校验 SHA1（CI 也使用同一脚本）。

本机来源：

- `C:/Users/12501/MCreatorWorkspaces/spearcore-1.20.1/build/libs/spearcore-1.20.1-forge-3.2.1.jar`
- `C:/Users/12501/MCreatorWorkspaces/spearcore/build/libs/spearcore-1.21.1-neo-3.2.2.jar`

升级 SpearCore 后：

1. 重新构建对应版本的 SpearCore；
2. 把新 jar 复制到 `libs/`，同时更新 `gradle.properties` 里的
   `spearcore_1201_version` / `spearcore_1211_version`；
3. 如 API 有破坏性变更，同步调整两个加载器模块中的集成代码。

> 1.20.1 的 jar 文件名是 `3.2.1`，但 jar 内 `mods.toml` 声明的版本是 `3.2.0`。
> `mods.toml` 的依赖范围因此从 `3.2.0` 起算（见 `spearcore_min_version`）。
