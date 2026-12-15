# runClient 运行前置

由 `tools/fetch_reference_mods.py --deps` 下载，仅用于让 `reference/mods` 里的内容模组在开发客户端加载。
jar 不提交到版本库（见 `.gitignore`）。

## Minecraft 1.20.1

| 前置 | 版本 | 加载器 | 文件 | 大小 | modId |
| --- | --- | --- | --- | --- | --- |
| BCLib (Before Dawn / New Dawn) | 20.0.21 | Forge | `bclib-20.0.21.jar` | 2.2 MiB | bclib |
| WunderLib (Before Dawn / New Dawn) | 20.0.2 | Forge | `WunderLib-20.0.2.jar` | 0.2 MiB | wunderlib |
| Architectury API | 9.2.14 | Forge | `architectury-9.2.14-forge.jar` | 0.6 MiB | architectury |
| GeckoLib | 4.8.6 | Forge | `geckolib-forge-1.20.1-4.8.6.jar` | 1.0 MiB | geckolib |
| Jupiter | 2.3.7 | Forge | `jupiter-2.3.7-1.20.1-forge.jar` | 0.3 MiB | jupiter |
| Uranus | 2.2.6 | Forge | `uranus-2.2.6-bugfix.2-1.20.1-forge.jar` | 0.8 MiB | uranus |

## Minecraft 1.21.1

| 前置 | 版本 | 加载器 | 文件 | 大小 | modId |
| --- | --- | --- | --- | --- | --- |
| BCLib (Before Dawn / New Dawn) | 21.0.33 | NeoForge | `bclib-21.0.33.jar` | 2.1 MiB | bclib |
| WunderLib (Before Dawn / New Dawn) | 21.0.12 | NeoForge | `wunderlib-21.0.12.jar` | 0.4 MiB | wunderlib |
| WorldWeaver: New Dawn | 21.0.37 | NeoForge | `worldweaver-21.0.37.jar` | 2.1 MiB | wover |
| oωo (owo-lib) | 0.12.15.6 | NeoForge | `owo-lib-neoforge-0.12.15.6-beta.1+1.21.jar` | 1.2 MiB | owo |
| Accessories | 1.1.0 | NeoForge | `accessories-neoforge-1.1.0-beta.54+1.21.1.jar` | 1.0 MiB | accessories |
| Architectury API | 13.0.12 | NeoForge | `architectury-13.0.12-neoforge.jar` | 0.6 MiB | architectury |
| GeckoLib | 4.9.6 | NeoForge | `geckolib-neoforge-1.21.1-4.9.6.jar` | 0.6 MiB | geckolib |
| Jupiter | 2.3.7 | NeoForge | `jupiter-2.3.7-1.21.1-neoforge.jar` | 0.3 MiB | jupiter |
| Uranus | 2.4.1 | NeoForge | `uranus-2.4.1-1.21.1-neoforge.jar` | 0.8 MiB | uranus |

完整文件名、SHA-1 与来源链接见 `manifest.json`。
