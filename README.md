# 奈菲亚永恒调味 — Minecraft 1.20.1 Forge

把「艾琳的食物长期养成」带进《我的世界》：用食材词条、动态成品与永久食养成长，
让每一次烹饪和进食都有长期意义。

- 运行环境：Minecraft **1.20.1** + Forge **47.4.28**（Java 17）
- 许可证：**MIT**（见 [LICENSE](LICENSE)）
- 作者：WGJ_258, deepseek

> **关于维护**
> 兴趣作品，功能完成即停止开发。不承诺维护、Bug 修复或版本跟进。
> 代码以 MIT 协议开放，欢迎自行复制或 Fork 继续开发，不必等作者。

> **关于 AI 生成**
> 本模组的代码与文档均由 AI（DeepSeek）编写，作者负责提出设计思路、审阅与测试验证。
> 在此明确说明，供对 AI 生成内容有顾虑的玩家自行判断是否使用。

本项目是 1.21.1 NeoForge 版的独立 1.20.1 Forge 移植版，两个版本分别维护、互不覆盖。

## 构建

环境：Minecraft **1.20.1**、Forge **47.4.28**、Java 17 字节码、ForgeGradle 6。

```powershell
./gradlew.bat build
```

产物：`build/libs/eternal_spice_of_nefia-0.2.1-forge+mc1.20.1.jar`

### 可选联动模组

本模组对以下模组做**软兼容**。它们只是 `compileOnly` 编译依赖，**不会打进发布 jar**，
也**不随本仓库分发**（版权归各自作者）；`build.gradle` 会在首次编译时自动从
Modrinth Maven / CurseMaven 下载：

| 模组 | 版本 | 来源 |
| --- | --- | --- |
| 农夫乐事 Farmer's Delight | 1.20.1-1.3.4 | Modrinth |
| 森罗物语：厨房 Kaleidoscope Cookery | 1.7.0-forge+mc1.20.1 | Modrinth |
| 森罗物语：酒馆 Kaleidoscope Tavern | 1.2.0-forge+mc1.20.1 | Modrinth |
| CrockPot | 1.20.1-1.1.1 | CurseMaven（CF 404523 / 6681767） |
| TACZ Timeless and Classics Zero | 1.2.0-hotfix2 | CurseMaven（CF 1028108 / 10115732） |

首次构建需要联网，约下载 76 MB（TACZ 单个 65 MB）。之后走 Gradle 缓存，可离线构建。

## 联动模组（1.20.1 Forge）

- 农夫乐事 **1.3.4**：烹饪锅、砧板、派/大餐分食。
- 森罗物语：厨房 **1.7.0-forge+mc1.20.1**：炒锅/汤锅/茶壶/蒸笼/砧板/石磨/摆放食物。
- 森罗物语：酒馆 **1.2.0-forge+mc1.20.1**：木桶、调酒器、压榨桶。
- Crockpot **1.1.1 (mc1.20.1 release)**：炖锅四格食材动态合并及 1.20.1 作物词条。
- TACZ **1.2.0-hotfix2 forge-1.20.1**：枪械直接命中感知倍率。
- 铁魔法 **irons_spellbooks**：魔力属性驱动最大魔力与全法术强度。
- 新生魔艺 **ars_nouveau**：魔力属性驱动最大魔力。

| 属性 ID | 运算 | 每级默认 | 效果 |
| --- | --- | --- | --- |
| `irons_spellbooks:max_mana` | `ADD_MULTIPLIED_TOTAL` | +2.5% | 最大魔力 |
| `irons_spellbooks:spell_power` | `ADD_MULTIPLIED_TOTAL` | +0.5% | 全法术强度 |
| `ars_nouveau:perk.max_mana` | `ADD_MULTIPLIED_TOTAL` | +2.5% | 最大魔力，参与新生魔艺最终数值计算 |

满级（默认 Lv20）时：最大魔力 +50%、铁魔法全法术强度 +10%。

注意几点：

- **只加临时属性修正**，不改基础值。玩家死亡重生、切换维度、配置重载后都会重新应用。
- 两个模组共用同一个 `max_mana_percent` 配置项，所以同时安装时两者都会获得最大魔力加成，
  这是刻意设计（魔力属性对两种施法体系都该有效），不是重复计算 bug。
- 属性 ID 用 `BuiltInRegistries.ATTRIBUTE` 动态查找而非编译期常量，所以模组改名或换版本时
  只要属性 ID 不变就继续生效；属性不存在时旧修正会被清掉，不会残留。
- 除魔力外，铁魔法的「法术强度」同样按倍率作用于其伤害计算；新生魔艺只吃最大魔力一项。

## 属性接入（全部八项）

- 力量：`minecraft:attack_damage` 上的临时 `ADD_MULTIPLIED_TOTAL` 修正。
- 体质：`minecraft:armor_toughness` 上的临时 `ADD_VALUE` 修正。
- 灵巧：`minecraft:movement_speed` 上的临时 `ADD_MULTIPLIED_TOTAL` 修正。
- 感知：玩家拥有的箭、弩箭、投掷三叉戟（`AbstractArrow`）命中时按倍率增加伤害；法术/火焰弹等不算。
  安装 TACZ 时，通过 `EntityHurtByGunEvent.Pre` 对玩家枪械直接命中套用同一倍率（满级默认 +30%），
  爆头倍率在其后相乘，不额外放大爆炸溅射；箭类与枪械不会重复计算。
- 学习：`PlayerXpEvent.XpChange`，只乘原版经验值，不影响食养点。
- 意志：`LivingHealEvent`，只作用于实际治疗；伤害吸收不经过治疗事件。
- 魔力：见上表；另有附魔台接入 —— 在 `EnchantmentMenu` 计算费用和实际抽取附魔时，
  把玩家等级对应的附魔能力并入物品附魔能力；满级 +15（钻石基础 10 → 25）。
  附魔能力是整数，每级 0.75 四舍五入到整数（满级正好 15）。
- 魅力：村民 `startTrading` 后对本次购买主成本按配置折扣调价；停止交易时原版会重置价格。
  当前适配普通村民；流浪商人价格机制不同，未在本次范围。

森罗物语 1.20.1 仍使用 `forge:` 标签名；本模组的语义标签同时包含 `c:` 与 `forge:` 的可选引用，
数据包目录使用 1.20.1 的 `tags/items`（复数）路径。
