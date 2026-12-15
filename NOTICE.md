# Third-party notices

## Licensing overview

- Source code in this repository is licensed under the MIT License (see `LICENSE`).
- Original visual assets (textures, item models, icons, etc.) are licensed under CC BY 4.0 (see `LICENSE-ASSETS.md`).
- Files ported from BetterEnd: New Dawn / BetterNether: New Dawn retain the upstream MIT license and attribution reproduced below.

## BetterEnd / BetterNether spear port

This project ports the spear items, textures, models, and recipe data that BetterEnd: New Dawn
and BetterNether: New Dawn added for newer Minecraft versions.

Upstream sources:

- BetterEnd: New Dawn — <https://github.com/Reijin2312/BetterEnd_Neoforge>
  (branches `26.4` and `main`)
- BetterNether: New Dawn — <https://github.com/Reijin2312/BetterNether_Neoforge>
  (branches `26.4` and `master`)
- Original BetterEnd — <https://github.com/quiqueck/BetterEnd>
- Original BetterNether — <https://github.com/quiqueck/BetterNether>

Ported files:

- `common/src/main/resources/assets/spearcore_integration/textures/item/*_spear*.png`
- `common/src/main/resources/assets/spearcore_integration/models/item/*_spear*.json`
- `forge-1.20.1/src/main/resources/assets/spearcore_integration/models/item/*_spear.json`
- `neoforge-1.21.1/src/main/resources/assets/spearcore_integration/models/item/*_spear.json`
- `*/src/main/resources/data/spearcore_integration/{recipes,recipe}/**`
- Item tuning values in `common/src/main/java/com/spearcore/integration/spear/IntegrationSpears.java`,
  derived from `EndToolMaterial`, `MetalMaterial`, `VanillaBackportSpears`, `BNToolMaterial`
  and `NetherSpear`.

License: MIT.

```
MIT License

Copyright (c) 2020 paulevsGitch
Copyright (c) 2022 Team BetterX
Copyright (c) 2026 Raijin

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

The upstream `LICENSE.ASSETS` files mark some assets as CC BY-NC-SA 4.0. The spear textures used
here are not among the listed files; they remain under the MIT license above. Upstream requests
the attribution "Team BetterX". This port is unofficial and is not endorsed by the upstream
authors.

## Other supported mods

This project also provides unofficial compatibility for:

- The Twilight Forest
- Advanced Netherite
- DragonLoot
- Ice and Fire: Community Edition
- Enderite Mod

Their names, item concepts and any derived assets belong to their respective authors. This project
is not affiliated with or endorsed by them. Check each upstream project's license before
redistributing derived assets.

