<div align="center">

# Asutoroko's Mimic Mod

**A stealthy chest-mimic monster mod for Minecraft NeoForge 1.21.1**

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

**Asutoroko's Mimic Mod** (`asutorokos_mimic`) is a **Minecraft 1.21.1 (NeoForge)** mod that brings classic RPG **Mimics**—deadly monsters disguised as ordinary treasure chests—into Minecraft's dungeon and structure exploration loop.

> [!NOTE]
> **Inspiration & Derivative Work Notice**
>
> This project is an **unofficial derivative work and modern 1.21.1 re-implementation** inspired by [LukeGrahamLandry/mimic-mod](https://github.com/LukeGrahamLandry/mimic-mod) (originally released under the MIT License).
> It reuses and adapts the original MIT-licensed GeckoLib model, animations, and pixel-art textures created by **Redrix** and **EpicNecromancer1**, while completely rewriting the codebase for **NeoForge 1.21.1** and **GeckoLib 4** with bug fixes, expanded configuration, and stealth anti-spoiler enhancements.

---

### What Does This Mod Do?

#### The Mimic
- **Natural Structure Spawning**: Rarely replaces single treasure chests during world generation across **8 classic structures** (configurable via loot-table allowlist):
  - Igloo · Stronghold · Nether Fortress · End City · Jungle Temple · Dungeon (Monster Room) · Desert Pyramid · Woodland Mansion
- **Stealth Ambush**: Disguised Mimics remain motionless like normal chests. Opening a wild Mimic briefly reveals a **bloody chest GUI** before it slams shut, knocks you back, stands up, and attacks for heavy damage.
- **Weakness to Axes**: Hitting a Mimic with any axe deals **2x damage** (configurable) with crisp wood-impact feedback.
- **Loot & Persistence**: Naturally spawned Mimics absorb the original structure chest's loot and will not despawn until completely emptied or killed. Mimics without eaten-chest items generate loot from the datapack-overridable table `asutorokos_mimic:default_mimic_loot`.
- **Chest-Eating Behavior**: Wild Mimics spawned freely wander in search of nearby single chests, devour their contents, and snap into their exact position and facing.

#### Items & Mechanics

| Item | ID | Recipe | Usage |
| :--- | :--- | :--- | :--- |
| **Mimic Lock** | `asutorokos_mimic:mimic_lock` | `Gold Ingot` + `Chain` (shapeless) | Right-click a wild Mimic to padlock its mouth shut so you can safely loot it. Taking items has a configurable chance (default 33%) to make it panic and flee! Locked Mimics cannot be tamed. |
| **Mimic Key** | `asutorokos_mimic:mimic_key` | `Netherite Scrap` + `2× Gold Ingot` | Right-click an unlocked wild Mimic to tame it into a loyal companion. Tamed Mimics follow you, teleport when >16 blocks away, use a clean chest GUI, and toggle sit/stand with `Shift + Right-click` (can only be opened while sitting). |
| **Mimic Heart** | `asutorokos_mimic:mimic_heart` | Chest surrounded by Iron/Gold Blocks, Fermented Spider Eye, Nether Wart, Blaze Powder, Ender Pearl, Diamond & Gold Ores | `Shift + Right-click` any single chest to awaken it into a Mimic after **4 seconds** (with heartbeat cues & particles). Empty chests roll the configurable default Mimic loot table. |
| **Mimic Spawn Egg** | `asutorokos_mimic:mimic_spawn_egg` | Creative only | Spawns a wild Mimic directly. |

---

### Highlights & Key Features

- **Anti-Spoiler Stealth Engineering**
  - **Perfect Grid & Facing Alignment**: Disguised Mimics lock to exact block centers and cardinal directions (`N/S/E/W`) with zero head-twitching toward nearby players.
  - **Solid Chest-Like Collision**: Players collide with and can stand on disguised Mimics just like real chest blocks (configurable).
  - **No Visual Giveaways**: Hides circular mob ground shadows and floating nameplates while stealthed; wild container header reads *"Chest"*.
  - **Desert Temple Safe**: Ignores pressure plates and tripwires (`isIgnoringBlockTriggers`), so Mimics never accidentally detonate Desert Pyramid TNT traps.
  - **Built-In Jade (WAILA) Disguise**: When [Jade](https://modrinth.com/mod/jade) is installed, hovering over a stealthed wild Mimic displays it as an ordinary vanilla **Chest** with zero health bar or spoiler. Once revealed, locked, or tamed, Jade shows the real Mimic.
- **Modern NeoForge 1.21.1 Architecture**
  - Clean 100% dedicated-server-safe codebase (no client class leaks).
  - Full GeckoLib 4 animation state machine with smooth transitions for hiding, peeking, slamming, padlocking, biting, walking, running, sitting, and standing up.
  - 1.21.1-native datapack recipes (using `#minecraft:diamond_ores` & `#minecraft:gold_ores` tags for deepslate support) and loot tables (`data/asutorokos_mimic/loot_table/default_mimic_loot.json`).
  - Extensive server & client TOML configuration (`asutorokos_mimic-server.toml` & `asutorokos_mimic-client.toml`).
  - Full English (`en_us`) and Simplified Chinese (`zh_cn`) localization.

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

### What May Still Be Needed (Roadmap & Future Improvements)

This mod is compiled and verified, and the following items are great candidates for further polish and expansion:

- [ ] **In-Game Playtesting & Balance Pass**: Live client/server testing across all 8 structures, multiplayer edge cases, combat feel, and spawn frequency tuning.
- [ ] **Persistent Mimic Heart Conversions**: Persist active 4-second `Mimic Heart` countdowns in World `SavedData` so server restarts mid-countdown finish transforming the chest instead of canceling.
- [ ] **More 1.21.1 Structures & Modded Compat**: Optional presets for Ancient Cities, Trial Chambers, Bastion Remnants, Shipwrecks, or modded chest blocks (e.g., Quark/Sophisticated Storage variants).
- [ ] **Additional Mimic Variants**: Barrel, Trapped Chest, or Ender Chest Mimics with distinct textures and behaviors.
- [ ] **Custom Audio, Advancements & Polish**: Dedicated custom mimic bite/growl/heartbeat sound assets, mod advancements, a `logoFile` icon for the NeoForge Mods menu, and optional WTHIT / Neat / EMI / JEI info integration.
- [ ] **Automated GameTests**: Add NeoForge GameTests covering chest consumption, locking, fleeing, taming, and Mimic Heart transformation.

---

### License & Credits

This project is open-source under the **[MIT License](LICENSE)** (NeoForge MDK template files remain under [TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt)).

- **Mod Development (NeoForge 1.21.1 Re-implementation)**: Asutoroko (iku)
- **Original Inspiration & MIT Codebase**: [Luke Graham Landry](https://github.com/LukeGrahamLandry/mimic-mod)
- **Original MIT Model, Animation & Texture Assets**: Redrix & EpicNecromancer1

---
---

<a id="简体中文"></a>

## 简体中文

### 这是什么项目？

**Asutoroko's Mimic Mod（`asutorokos_mimic`）** 是一款面向 **Minecraft 1.21.1（NeoForge）** 的宝箱怪模组，为地牢与遗迹探索加入极具压迫感与趣味性的伪装怪物——**模仿者（Mimic）**。

> [!NOTE]
> **灵感来源与二次创作声明**
>
> 本项目是基于 MIT 开源协议模组 [LukeGrahamLandry/mimic-mod](https://github.com/LukeGrahamLandry/mimic-mod) 进行启发与重构的**非官方 NeoForge 1.21.1 二创移植版**。
> 本项目在严格遵循 MIT 开源协议的前提下，沿用并适配了原作者 **Luke Graham Landry** 的核心创意与 **Redrix**、**EpicNecromancer1** 制作的模型、动画与贴图资源；同时针对 **NeoForge 1.21.1** 与 **GeckoLib 4** 完全重写了代码，修复了原版多项缺陷，并加入了完善的配置系统与防穿帮潜伏优化。

---

### 这个 Mod 做了什么？

#### 模仿者 / 宝箱怪（Mimic）
- **结构宝箱自然生成**：在世界生成时罕见地替换 **8 种经典原版结构** 中的单格宝箱（均可通过配置白名单增删）：
  - 雪屋 · 要塞 · 下界要塞 · 末地城 · 丛林神庙 · 地牢（刷怪笼房间） · 沙漠神殿 · 林地府邸
- **潜伏伏击机制**：被打开或受击前始终伪装为静止的普通箱子；玩家打开野生模仿者时，会先看到带有血迹的**血腥箱子界面**，短暂延迟后箱子猛然合拢、击退玩家并起身发起高额攻击。
- **斧头克制**：使用任意斧类武器攻击模仿者可造成 **2 倍额外伤害**（可配置），并带有木质劈裂音效反馈。
- **战利品与留存规则**：取代结构宝箱生成的模仿者会保留原宝箱内全部战利品，在所有物品被拿空或自身被击杀前不会因距离过远而自然消失；未吞噬过箱子的模仿者会使用数据包可覆盖的默认战利品表 `asutorokos_mimic:default_mimic_loot`。
- **游荡与吞噬箱子**：自由召唤出的野生模仿者会四处游荡寻找附近的单格箱子，将其吞噬（吸纳内部物品并取代位置与朝向）；遇到附近 10 格内的生存玩家或游荡一段时间后也会自动坐下伪装。

#### 道具与交互一览

| 物品 | 注册 ID | 合成配方 | 作用说明 |
| :--- | :--- | :--- | :--- |
| **模仿者之锁** | `asutorokos_mimic:mimic_lock` | `金锭` + `锁链`（无序） | 右键野生模仿者锁住它的嘴（外观切换挂锁）以安全取物；取物时每次有几率（默认 33%）惊慌起身逃跑，逼你追杀。锁定状态的模仿者无法被驯服。 |
| **模仿者钥匙** | `asutorokos_mimic:mimic_key` | `下界合金碎片` + `2× 金锭` | 右键未锁定的野生模仿者即可驯服。驯服后外观与界面变为普通友好样式，可跟随主人、超过 16 格自动瞬移，潜行右键切换坐下伪装与起身跟随，坐下时可作为便携箱子打开。 |
| **模仿者之心** | `asutorokos_mimic:mimic_heart` | 箱子周围环绕铁块、金块、发酵蛛眼、下界疣、烈焰粉、末影珍珠、钻石矿石与金矿石 | 对任意单格箱子 `Shift + 右键`，**4 秒后**伴随诡异心跳声与粒子效果将其转化为模仿者（空箱子自动挂载数据包可配置的随机战利品表）。 |
| **模仿者刷怪蛋** | `asutorokos_mimic:mimic_spawn_egg` | 仅创造模式 | 直接生成一只野生模仿者。 |

---

### 这个 Mod 的特色

- **深度防穿帮潜伏体验**
  - **像素级方块网格对齐**：潜伏时自动对齐方块中心与东南西北标准朝向，彻底锁定头部/身体角度，不会偷偷转头看玩家。
  - **实体箱子碰撞感**：潜伏时具备与真实箱子一致的实心碰撞体，玩家可像踩踏普通箱子一样站在上方而不会穿模（可配置）。
  - **隐藏生物破绽**：潜伏时自动隐藏地面圆形阴影与悬浮名牌；野生模仿者打开界面标题也伪装为“箱子”。
  - **沙漠神殿防引爆**：免疫压力板与绊线触发（`isIgnoringBlockTriggers`），不会踩爆沙漠神殿藏宝室的 TNT。
  - **原生 Jade（WAILA）伪装**：安装 [Jade](https://modrinth.com/mod/jade) 时，准星指向潜伏中的野生模仿者会直接显示为原版普通**箱子**（无血条、无生物信息）；一旦现形、被锁或被驯服即恢复显示真实模仿者信息。
- **现代化 NeoForge 1.21.1 架构**
  - 彻底清除原版服务端混用客户端类的崩溃隐患，100% 兼容独立服务器与多人联机。
  - 完整适配 **GeckoLib 4** 动画状态机（包含潜伏、开箱、关箱、上锁、坐下、起身、行走、狂奔、咬合等全部状态过渡）。
  - 原生支持 1.21.1 配方与战利品表格式（矿石配方采用 `#minecraft:diamond_ores` / `#minecraft:gold_ores` 标签，同时兼容深板岩矿石）。
  - 提供全面的服务端与客户端配置文件（`asutorokos_mimic-server.toml` 与 `asutorokos_mimic-client.toml`），血量、攻击力、生成概率、允许生成结构、斧头倍率、逃跑概率、伪装开关均可按需微调。
  - 内置完整的中文（`zh_cn`）与英文（`en_us`）本地化。

---

### 运行环境与构建方式

| 依赖项 | 版本要求 | 说明 |
| :--- | :--- | :--- |
| Minecraft | `1.21.1` | 必需 |
| NeoForge | `>= 21.1` | 必需 |
| [GeckoLib 4](https://modrinth.com/mod/geckolib) | `>= 4.7`（NeoForge 1.21.1） | **必需前置** |
| [Jade](https://modrinth.com/mod/jade) | `>= 15.0`（NeoForge 1.21.1） | 可选（启用伪装提示） |

```bash
# 编译打包模组 JAR（需 JDK 21）
./gradlew build

# 启动开发环境客户端测试
./gradlew runClient
```

---

### 可能还需要做什么（后续完善方向）

当前模组已完成核心功能开发、潜在问题排查与完整编译打包，后续可按需继续完善以下方向：

- [ ] **实机全面测试与数值微调**：在客户端与独立服务器中实地验证 8 种结构的生成频率、多人联机交互表现、战斗强度与动画衔接手感。
- [ ] **模仿者之心倒计时持久化**：目前 4 秒转化队列保存在内存中（中途退服/关服会取消本次转化并保留原箱子），后续可接入世界 `SavedData` 实现跨重启续跑。
- [ ] **更多 1.21.1 结构与第三方容器兼容**：可选扩展远古城市、试炼密室、堡垒遗迹、沉船等新版本结构，或适配其他模组（如 Quark 等）的变体箱子。
- [ ] **更多宝箱怪变体**：例如木桶怪、陷阱箱怪、末影箱怪等具有独特外观与机制的新变种。
- [ ] **专属音效、进度与发布素材**：制作原创的咬合/嘶吼音效、进度成就（Advancements）、模组列表图标（`logoFile`），以及补充 WTHIT / Neat / JEI / EMI 信息页联动。
- [ ] **自动化 GameTest 测试**：编写 NeoForge GameTest 自动化回归测试，覆盖吞箱子、上锁逃跑、驯服跟随与模仿者之心转化等核心流程。

---

### 开源协议与致谢

本项目基于 **[MIT License](LICENSE)** 开源（NeoForge MDK 模板文件沿用 [TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt)）。

- **NeoForge 1.21.1 二创与开发**：Asutoroko (iku)
- **原模组灵感与 MIT 源码**：[Luke Graham Landry](https://github.com/LukeGrahamLandry/mimic-mod)
- **原版 MIT 模型、动画与美术资源**：Redrix & EpicNecromancer1
