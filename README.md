# Infinite Magic Cookie | 无限魔法曲奇

**[最新版本 · Latest release](https://github.com/CatSeed/InfiniteMagicCookie/releases/latest)** · [所有版本 · Releases](https://github.com/CatSeed/InfiniteMagicCookie/releases) · [使用许可 · License](LICENSE)

Minecraft Java Edition 1.21.1 · NeoForge 21.1.268+ · Java 21

一块永远吃不完的曲奇。每升级一次，吃得就更快，从 LV0 的 1.6 秒到满级的 **0.3 秒**。11 个等级各有一套动态贴图，满级曲奇会流动变色，彩色粒子会向上飘。

A cookie that never runs out. Each upgrade cuts the time it takes to eat, from 1.6 seconds at LV0 to **0.3 seconds** at the highest level. Each of the 11 levels has its own animated texture. At the highest level, rainbow colors flow across the cookie and sparks drift upward.

## 安装 · Installation

把下载的 JAR 放进游戏实例的 `mods` 文件夹，用 NeoForge 启动游戏。联机时，服务端和每位玩家的客户端都要安装。

Place the JAR in your Minecraft instance’s `mods` folder and launch with NeoForge. For multiplayer, install the mod on the server and on every player’s client.

## 合成与升级 · Crafting & upgrades

在工作台上用 4 个可可豆、4 个金锭和 1 块普通曲奇，合成**无限曲奇 LV0**。

Craft an **Infinite Cookie LV0** at a crafting table with 4 cocoa beans, 4 gold ingots and 1 regular cookie.

| 可可豆 · Cocoa Beans | 金锭 · Gold Ingot | 可可豆 · Cocoa Beans |
| :---: | :---: | :---: |
| 金锭 · Gold Ingot | **曲奇 · Cookie** | 金锭 · Gold Ingot |
| 可可豆 · Cocoa Beans | 金锭 · Gold Ingot | 可可豆 · Cocoa Beans |

升级时，把中心的曲奇换成上一等级的无限曲奇，周围的材料保持不变。每次升级都会消耗旧曲奇和周围的材料。升级 10 次，就能获得**无限魔法曲奇**。

To upgrade, place your current Infinite Cookie in the center and use the same ingredients around it. Each upgrade consumes the old cookie and the surrounding ingredients. After 10 upgrades, you’ll have the **Infinite Magic Cookie**.

## 食用 · Eating

用主手或副手都能吃，吃完曲奇还在。每次恢复 4 点饥饿值和最多 6.4 点饱和度，吃饱了也能继续吃。

Eat from either hand and keep the cookie. Each bite restores 4 hunger points and up to 6.4 saturation. You can eat even when your hunger bar is full.

## 创造模式 · Creative mode

在「无限曲奇组件」标签页可以找到全部 11 个等级。有命令权限时，也可以用下方指令直接获得满级曲奇。

Find all 11 cookies in the **Infinite Cookies** tab. If you have permission to use `/give`, this command gives you the highest-level cookie.

```mcfunction
/give @s infinitemagiccookie:cookie_10
```
