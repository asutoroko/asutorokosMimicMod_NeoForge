<div align="center">

<img src="src/main/resources/asutorokos_mimic.png" alt="Asutoroko's Mimic Mod Logo" width="112" height="112" />

# Asutoroko's Mimic Mod

**A stealthy chest, barrel, trapped-chest & ender-chest mimic mod for Minecraft NeoForge 1.21.1**

[![Version](https://img.shields.io/badge/Version-1.1.0-8B1A1A?style=flat-square)](https://github.com/)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62B47A?style=flat-square&logo=minecraft&logoColor=white)](https://www.minecraft.net/)
[![Loader](https://img.shields.io/badge/Loader-NeoForge-D96B27?style=flat-square)](https://neoforged.net/)
[![GeckoLib](https://img.shields.io/badge/Requires-GeckoLib%204-4C9AFF?style=flat-square)](https://modrinth.com/mod/geckolib)
[![Jade](https://img.shields.io/badge/Optional-Jade%20Disguise-2ECC71?style=flat-square)](https://modrinth.com/mod/jade)
[![License: MIT](https://img.shields.io/badge/License-MIT-F1C40F?style=flat-square)](LICENSE)

[**English**](#english) · [**简体中文**](#简体中文)

</div>

---

<a id="english"></a>

## English

### What Is This Project?

**Asutoroko's Mimic Mod** (`asutorokos_mimic`) is a **Minecraft 1.21.1 (NeoForge)** mod that brings deadly, stealthy **Mimics** disguised as treasure containers into both classic and modern 1.21.1 dungeon exploration.

> [!NOTE]
> **Inspiration & Derivative Work Notice**
>
> This project is an **unofficial derivative work and expanded modern 1.21.1 re-implementation** inspired by [LukeGrahamLandry/mimic-mod](https://github.com/LukeGrahamLandry/mimic-mod) (originally released under the MIT License).
> It retains and adapts the original MIT-licensed GeckoLib chest geometry, animations, and base pixel-art assets by **Redrix** and **EpicNecromancer1**, while completely rewriting the codebase for **NeoForge 1.21.1** and **GeckoLib 4**, adding 3 brand-new Mimic variants with unique mechanics & custom textures/GUIs, modern 1.21.1 Jigsaw/underwater structure support, third-party modded container compatibility, persistent SavedData conversions, pet healing, advancements, and anti-spoiler stealth engineering.

---

### What Does This Mod Do?

#### 4 Distinct Mimic Variants

| Variant | Natural Spawn | Unique Appearance & Mechanics | Weakness |
| :--- | :--- | :--- | :--- |
| **Chest Mimic** | Classic & 1.21.1 structure chests | Classic treasure-chest disguise, bloody horror GUI with fangs & claw marks, absorbs chest loot or rolls `default_mimic_loot`. | **Axes** (`2×`) |
| **Barrel Mimic** | Trial Chambers, Shipwrecks & loot barrels *(configurable)* | Riveted iron-hooped barrel texture, uses vanilla **Barrel** open/close sounds, **+15 HP**, **+6 Armor**, heavy knockback slam. | **Axes** (`2×`) |
| **Trapped Chest Mimic** | **Never spawns naturally** *(Mimic Heart only!)* | Redstone-tinted latch disguise; ambushes with a **Redstone Shock Burst** dealing bonus magic damage + brief Slowness II & Blindness in a 3.5-block radius. | **Axes** (`2×`) |
| **Ender Chest Mimic** | Rare in End Cities *(configurable)* or Mimic Heart | Obsidian-teal texture, emits real **Ender Chest portal particles** while disguised, exclusive **Void-Blood GUI** & `ender_mimic_loot`, **+20 HP**, **+2 ATK**, **+4 Armor**, **Fire Immune**, and **short-range combat blink teleport**! Converting an Ender Chest never touches your personal Ender Chest storage. | **Pickaxes** (`2×`) |

#### Supported Structures & Modded Containers
- **8 Classic Structures**: Igloo, Stronghold, Nether Fortress, End City, Jungle Temple, Dungeon (Monster Room), Desert Pyramid, Woodland Mansion.
- **Extended 1.21.1 Structures** *(enabled by default, toggleable in server config)*: **Ancient City**, **Trial Chambers** (both chests & barrels!), **Bastion Remnant**, **Shipwreck**, **Underwater Ruin**, **Ruined Portal**, **Pillager Outpost** — plus underwater waterlogging preservation & drowning immunity for Shipwreck/Ocean Ruin Mimics!
- **Third-Party Modded Containers**: Supports modded `ChestBlock` / `BarrelBlock` subclasses (such as **Quark** wood-variant chests) and `#c:chests/wooden` / `#c:barrels/wooden` tags for container eating, Mimic Heart awakening, and exact Jade block disguise!

#### Items & Mechanics

| Item | ID | Recipe | Usage |
| :--- | :--- | :--- | :--- |
| **Mimic Lock** | `asutorokos_mimic:mimic_lock` | `Gold Ingot` + `Chain` (shapeless) | Right-click a wild Mimic to padlock its jaws shut for safe looting (taking items has a configurable 33% chance to make it panic and flee). Locked Mimics cannot be tamed. |
| **Mimic Key** | `asutorokos_mimic:mimic_key` | `Netherite Scrap` + `2× Gold Ingot` | Right-click an unlocked wild Mimic to tame it. Tamed Mimics follow you, teleport when >16 blocks away, toggle sit/stand with `Shift + Right-click`, open as clean 27-slot storage while sitting, and can be **repaired/healed** by feeding `#minecraft:planks`/`#minecraft:logs` (or Chorus Fruit / Ender Pearls / Obsidian for Ender Mimics). |
| **Mimic Heart** | `asutorokos_mimic:mimic_heart` | Chest + Iron/Gold Blocks, Fermented Spider Eye, Nether Wart, Blaze Powder, Ender Pearl, `#minecraft:diamond_ores`, `#minecraft:gold_ores` | `Shift + Right-click` any single Chest, Barrel, Trapped Chest, Ender Chest, or compatible modded container to awaken a matching Mimic after **4 seconds** (persisted via World `SavedData` so restarts never cancel conversions). |
| **Mimic Spawn Egg** | `asutorokos_mimic:mimic_spawn_egg` | Creative only | Spawns a wild Mimic directly. |

---

### Highlights & Key Features

- **Anti-Spoiler Stealth Engineering**
  - Exact cardinal grid & facing alignment with zero head-twitching, solid chest-like collision when disguised, hidden mob shadow & floating nameplate, variant-matched open/close sounds & portal particles.
  - **Desert Temple Safe**: Ignores pressure plates and tripwires (`isIgnoringBlockTriggers`).
  - **Smart Jade (WAILA) Disguise**: Disguises stealthed wild Mimics as their **exact container block** (Chest, Barrel, Trapped Chest, Ender Chest, or even the specific Quark/modded wood chest consumed!).
- **Polished Horror UI & Progression**
  - Redesigned bloody chest GUI with jagged splatters, claw slashes, and dripping fangs (`evil_mimic.png`), plus an exclusive obsidian void-blood GUI (`ender_mimic.png`) for Ender Mimics and a clean chest GUI (`tame_mimic.png`) for tamed pets.
  - **5 Built-In Advancements** (`That Chest Looks Funny`, `Shut Your Trap`, `Portable Hoarder`, `Awaken the Greed`, `Jaws of the Void`).
  - Extensive server & client TOML configs (`asutorokos_mimic-server.toml` & `asutorokos_mimic-client.toml`) and full `en_us` / `zh_cn` localization.

---

### Requirements & Build

| Dependency | Version | Requirement |
| :--- | :--- | :--- |
| Minecraft | `1.21.1` | Required |
| NeoForge | `>= 21.1` | Required |
| [GeckoLib 4](https://modrinth.com/mod/geckolib) | `>= 4.7` (NeoForge 1.21.1) | **Required** |
| [Jade](https://modrinth.com/mod/jade) | `>= 15.0` (NeoForge 1.21.1) | Optional |

```bash
# Build the mod JAR (requires JDK 21)
./gradlew build

# Launch development client
./gradlew runClient
```

---

### What May Still Be Needed (Roadmap)

- [ ] **Custom Sound Assets**: Dedicated voice-acted/custom mimic chomp, growl, barrel thud, and redstone zap audio tracks (currently crafted from layered vanilla sound events).
- [ ] **Dynamic Modded Wood Skin Tinting**: Automatically tinting the 3D chest texture to match Quark/modded wood colors (spruce, birch, crimson, bamboo, etc.) beyond Jade disguise.
- [ ] **Additional HUD & Recipe Compat**: WTHIT / Neat hide-bar hooks and JEI/EMI item info tabs.
- [ ] **Automated NeoForge GameTests**: Regression test suite covering all 4 variants, SavedData conversions, and structure spawning.

---

### License & Credits

Open-source under the **[MIT License](LICENSE)** (NeoForge MDK template files remain under [TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt)).

- **NeoForge 1.21.1 Re-implementation, Variants & Features**: Asutoroko (iku)
- **Original Inspiration & MIT Codebase**: [Luke Graham Landry](https://github.com/LukeGrahamLandry/mimic-mod)
- **Original MIT Base Chest Model, Animation & Texture Assets**: Redrix & EpicNecromancer1

---
---

<a id="简体中文"></a>

## 简体中文

### 这是什么项目？

**Asutoroko's Mimic Mod（`asutorokos_mimic`）** 是一款面向 **Minecraft 1.21.1（NeoForge）** 的宝箱怪模组，将伪装成各类战利品容器的致命怪物——**模仿者（Mimic）**——带入经典与现代 1.21.1 的地牢和遗迹探索中。

> [!NOTE]
> **灵感来源与二次创作声明**
>
> 本项目是基于 MIT 开源模组 [LukeGrahamLandry/mimic-mod](https://github.com/LukeGrahamLandry/mimic-mod) 启发并全面扩展重构的**非官方 NeoForge 1.21.1 二创版本**。
> 在严格遵循 MIT 开源协议的前提下，沿用并适配了原作者 **Luke Graham Landry** 的核心玩法创意以及 **Redrix**、**EpicNecromancer1** 制作的基础箱子模型与动画；针对 **NeoForge 1.21.1** 与 **GeckoLib 4** 彻底重写了代码，并新增 **木桶怪 / 陷阱箱怪 / 末影箱怪** 变体与独立机制贴图、1.21.1 新结构与水下结构生成、Quark 等第三方容器兼容、`SavedData` 持久化转化、驯服喂食回血、进度成就以及深度防穿帮系统。

---

### 这个 Mod 做了什么？

#### 4 种独具特色的模仿者变体

| 变体 | 自然生成方式 | 专属外观与独特机制 | 克制工具 |
| :--- | :--- | :--- | :--- |
| **宝箱怪（Chest）** | 经典与 1.21.1 结构宝箱 | 经典宝箱伪装，带滴血尖牙与爪痕的血腥界面，吸纳原宝箱战利品或使用可覆盖战利品表 `default_mimic_loot`。 | **斧头**（`2×`） |
| **木桶怪（Barrel）** | 试炼密室、沉船等战利品木桶*（可配置）* | 铆钉铁箍云杉木桶贴图、使用原版**木桶开关音效**，拥有 **+15 血量**、**+6 护甲** 与强力击退重击。 | **斧头**（`2×`） |
| **陷阱箱怪（Trapped）** | **绝不自然生成** *（仅玩家塞入模仿者之心！）* | 红石微光锁扣外观；伏击瞬间迸发**红石震爆冲击波**，对周围 3.5 格内生物造成额外电击伤害与短暂缓慢 II + 失明。 | **斧头**（`2×`） |
| **末影箱怪（Ender）** | 末地城罕见生成*（可配置）*或模仿者之心 | 黑曜石青绿外壳，潜伏时散发与真末影箱完全一致的**紫色传送门粒子**；专属**黑曜石虚空血腥 GUI** 与高价值 `ender_mimic_loot`；**+20 血量**、**+2 攻击**、**+4 护甲**、**免疫火焰/岩浆**，追击时会**短距离闪烁瞬移突袭**！用模仿者之心转化末影箱**绝不会损坏玩家自己的末影箱物品**。 | **镐子**（`2×`） |

#### 结构生成与第三方容器兼容
- **8 种经典结构**：雪屋、要塞、下界要塞、末地城、丛林神庙、地牢、沙漠神殿、林地府邸。
- **扩展 1.21.1 新结构***（默认开启，可在配置一键开关）*：**远古城市**、**试炼密室**（同时支持宝箱与木桶！）、**堡垒遗迹**、**沉船**、**海底废墟**、**废弃传送门**、**掠夺者前哨站**；水下结构自动保持含水无气囊，且模仿者免疫溺水！
- **第三方模组容器兼容**：自动识别其他模组继承 `ChestBlock` / `BarrelBlock` 的变体容器（例如 **Quark** 各种木材箱子）以及 `#c:chests/wooden`、`#c:barrels/wooden` 通用标签容器，支持吞噬、模仿者之心唤醒以及 Jade 原方块名伪装。

#### 道具与交互一览

| 物品 | 注册 ID | 合成配方 | 作用说明 |
| :--- | :--- | :--- | :--- |
| **模仿者之锁** | `asutorokos_mimic:mimic_lock` | `金锭` + `锁链`（无序） | 右键野生模仿者锁住它的嘴以安全取物（取物时默认 33% 几率惊慌逃跑）；锁定状态不可驯服。 |
| **模仿者钥匙** | `asutorokos_mimic:mimic_key` | `下界合金碎片` + `2× 金锭` | 右键未锁定的野生模仿者即可驯服。支持跟随、超过 16 格瞬移、`Shift + 右键` 切换坐下伪装与站起，坐下时打开干净的 27 格便携存储；受伤时可**喂食木板/原木**（末影箱怪喂食**紫颂果 / 末影珍珠 / 黑曜石**）修补回血。 |
| **模仿者之心** | `asutorokos_mimic:mimic_heart` | 箱子周围环绕铁块、金块、发酵蛛眼、下界疣、烈焰粉、末影珍珠、钻石矿石标签与金矿石标签 | 对任意单格箱子、木桶、陷阱箱、末影箱或兼容模组容器 `Shift + 右键`，**4 秒后**伴随心跳与变体专属粒子将其唤醒为对应变体的模仿者（已接入世界 `SavedData` 持久化，中途退服/重启不丢进度）。 |
| **模仿者刷怪蛋** | `asutorokos_mimic:mimic_spawn_egg` | 仅创造模式 | 直接生成一只野生模仿者。 |

---

### 这个 Mod 的特色

- **极致防穿帮潜伏细节**
  - 像素级方块网格与东南西北四向对齐、锁死头部转动、实心箱子碰撞箱、隐藏地面圆形阴影与名牌、变体专属原版开关音效与末影传送门粒子。
  - **沙漠神殿防炸**：免疫压力板与绊线触发（`isIgnoringBlockTriggers`）。
  - **Jade 智能多容器伪装**：安装 [Jade](https://modrinth.com/mod/jade) 时，准星指向潜伏中的野生模仿者会精确伪装为它原本对应的方块（普通箱子、木桶、陷阱箱、末影箱，乃至被吞噬的 Quark/第三方模组箱子！）。
- **定制恐怖 UI 与成长体系**
  - 全新重绘的血腥箱子界面（喷溅血迹、白骨滴血尖牙、斜向血爪痕、垂滴血柱与深血红标题），末影箱怪独享黑曜石紫红虚空血腥界面，驯服后切换回原版干净箱子界面。
  - 内置 **5 项专属进度成就**（这箱子不太对劲、闭嘴吧你、移动百宝箱、唤醒贪婪、虚空之颚）及模组列表专属像素图标。
  - 完善的服务端/客户端配置文件（`asutorokos_mimic-server.toml` / `asutorokos_mimic-client.toml`）与双语本地化。

---

### 运行环境与构建方式

| 依赖项 | 版本要求 | 说明 |
| :--- | :--- | :--- |
| Minecraft | `1.21.1` | 必需 |
| NeoForge | `>= 21.1` | 必需 |
| [GeckoLib 4](https://modrinth.com/mod/geckolib) | `>= 4.7`（NeoForge 1.21.1） | **必需前置** |
| [Jade](https://modrinth.com/mod/jade) | `>= 15.0`（NeoForge 1.21.1） | 可选（启用多容器伪装） |

```bash
# 编译打包模组 JAR（需 JDK 21）
./gradlew build

# 启动开发环境客户端测试
./gradlew runClient
```

---

### 后续可能还可以做什么（Roadmap）

- [ ] **原创定制音频资源**：录制/合成专属的宝箱怪咬合、低吼、木桶闷撞与红石爆裂自定义音效。
- [ ] **第三方木材动态着色**：除 Jade 名称伪装外，进一步根据被吞噬的 Quark/模组木箱自动映射对应木色贴图。
- [ ] **更多 HUD 与配方模组联动**：补充 WTHIT / Neat 伪装隐藏以及 JEI / EMI 物品信息说明页。
- [ ] **自动化 NeoForge GameTest**：覆盖 4 种变体机制、`SavedData` 持久化转化与结构生成的自动回归测试。

---

### 开源协议与致谢

本项目基于 **[MIT License](LICENSE)** 开源（NeoForge MDK 模板文件沿用 [TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt)）。

- **NeoForge 1.21.1 二创、变体与扩展开发**：Asutoroko (iku)
- **原模组灵感与 MIT 源码**：[Luke Graham Landry](https://github.com/LukeGrahamLandry/mimic-mod)
- **原版 MIT 基础箱子模型、动画与贴图资源**：Redrix & EpicNecromancer1
