# BetterHotbar

[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-orange.svg)](https://www.minecraft.net/)
[![NeoForge](https://img.shields.io/badge/NeoForge-21.1.x-blue.svg)](https://neoforged.net/)

一个受《星露谷物语》和夸克（Quark）模组启发的 Minecraft 模组，让你无需打开背包就能快捷整理物品栏。

A Minecraft mod inspired by Stardew Valley and Quark that lets you rearrange your inventory rows without opening the inventory screen.

## 功能 / Features

### 背包预览叠加层 / Backpack Preview Overlay

按住 **Alt**（默认）时，在原版快捷栏上方额外显示三行半透明预览，与背包中的三行一一对应。支持两种显示模式：

| 模式 | 行为 |
|------|------|
| **HOLD**（默认） | 按住修饰键时显示，松开后淡出消失 |
| **TOGGLE** | 按一下修饰键持续显示，再按一下消失 |

### 滚轮移位 / Mouse Wheel Shifting

| 操作 | 效果 |
|------|------|
| 修饰键激活 + 滚轮 | 四行物品栏整行循环移位 |
| 修饰键激活 + 按住 **Ctrl** + 滚轮 | 仅当前选中列循环移位 |

### 快捷键交换 / Hotkey Row Swapping

修饰键激活时，按数字键交换物品：

| 操作 | 效果 |
|------|------|
| 按 **1** / **2** / **3** | 将对应背包行与快捷栏**整行交换** |
| **Ctrl** + 按 **1** / **2** / **3** | 仅交换该行**高亮列**的单格物品与快捷栏对应格 |

### 列高亮 / Column Highlight

按住 **Ctrl** 时，当前选中列会以原版选中框精灵图高亮显示，视觉上与官方快捷栏风格保持一致。

## 按键绑定 / Key Bindings

| 按键 | 功能 | 默认键 |
|------|------|--------|
| 修饰键（Scroll Modifier） | 激活模组功能 | `Left Alt` |
| 列模式键（Column Modifier） | 启用单列模式 | `Left Ctrl` |

可在 `设置 → 按键设置 → BetterHotbar` 中自定义。

## 配置 / Configuration

配置文件位于 `config/betterhotbar-client.toml`：

### 通用设置 / General

| 配置项 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| `invertScroll` | bool | `false` | 反转滚轮方向 |
| `enableRowMode` | bool | `true` | 启用整行移位 |
| `enableColumnMode` | bool | `true` | 启用单列移位 |
| `disableInContainer` | bool | `true` | 打开容器界面时禁用模组 |

### 叠加层设置 / Overlay

| 配置项 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| `displayMode` | enum | `"HOLD"` | 显示方式：`HOLD` 按住显示 / `TOGGLE` 按一下切换 |
| `showOverlay` | bool | `true` | 显示背包预览叠加层 |
| `opacityRow1` | int | `80` | 最远行透明度（0-100） |
| `opacityRow2` | int | `80` | 中间行透明度（0-100） |
| `opacityRow3` | int | `80` | 最近行透明度（0-100） |

## 构建 / Build

```bash
./gradlew build
```

JAR 文件输出至 `build/libs/betterhotbar-{version}.jar`。

## 依赖 / Dependencies

- Minecraft **1.21.1**
- NeoForge **21.1.x**

## 致谢 / Credits

- 灵感来源：[Stardew Valley](https://www.stardewvalley.net/) 的物品栏整理机制
- 灵感来源：[Quark](https://quarkmod.net/) 的背包行切换功能

## 开源协议 / License

MIT © 2026 ink091411
