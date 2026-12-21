# 奈菲亚永恒调味

把「艾琳的食物长期养成」带进《我的世界》：用食材词条、动态成品与永久食养成长，
让每一次烹饪和进食都有长期意义。

> 名称致敬两个作品：
> **Eternal League of Nefia**（Elona 的全称，八项食养属性即沿用其属性体系）
> 与 **The Spice of Life**（生活调味料，以饮食多样性为核心机制的模组）。

- 运行环境：Minecraft **1.21.1** + NeoForge **21.1.268**（JDK 21）
- 许可证：**MIT**（见 [LICENSE](LICENSE)）
- 作者：WGJ_258, deepseek

> **关于维护**
> 兴趣作品，功能完成即停止开发。不承诺维护、Bug 修复或版本跟进。
> 代码以 MIT 协议开放，欢迎自行复制或 Fork 继续开发，不必等作者。

> **关于 AI 生成**
> 本模组的代码与文档均由 AI（DeepSeek）编写，作者负责提出设计思路、审阅与测试验证。
> 在此明确说明，供对 AI 生成内容有顾虑的玩家自行判断是否使用。

同仓库另有 1.20.1 Forge 移植版，位于 `main` 分支，两版分别维护、互不覆盖。

## 已实现内容

- 八项独立食养属性：力量、体质、灵巧、感知、学习、意志、魔力、魅力；每项默认 20 级、每级 10000 食养点。
- 数据驱动的食物词条表：标签、单个物品 ID、完整物品 ID 正则；同一属性取最高值，不同属性可来自不同标签。
- 食养点按 `V(n)=110×n×1.1^(n-1)` 生成，结算用本次**实际恢复的饥饿值**而非饱和度；负面词条按同式扣减，最低为 0。
- 动态成品菜：结果仍是原模组物品，只在物品栈上附加 Data Component `eternal_spice_of_nefia:food_natures`；固定食材优先，未登记食材按中性处理。
- 多食材逐属性加等级，单项绝对值默认封顶 Lv15；按最终等级重查 `V(n)`，单个可食用输入不升阶。
- 负面词条、腐肉导致的 8 分钟厌食症，以及只在动作栏显示的低饱食度着色提示。
- 食养指南道具：右键或按 `G` 打开七页中世纪书籍界面；“模组设置”页允许单人/LAN 主机在游戏内开关显示选项、调整词条上限，并直接编辑 `foods.toml` 规则，改动立即写盘并同步所有在线玩家，远程客户端只读。教程书由**书 + 面包**无序合成，快捷键可重绑定。
- 美食家成长：按不同食物物品 ID 计数，吃第 1/5/10/15 种各解锁前 1/2/3/全部特性；称号依次为无名者、贪食者、料理人、美食家、美食猎人。
- 作弊指令 `/spice`（权限 2），可精确设置食养等级与美食家进度。

## 构建

需要 **JDK 21**，使用 Gradle 8.9 wrapper：

```powershell
./gradlew.bat build
```

产物在 `build/libs/eternal_spice_of_nefia-0.2.1.jar`。

## 联动模组

以下模组均为**软兼容**，只是 `compileOnly` 编译依赖，**不会打进发布 jar**，
也**不随本仓库分发**（版权归各自作者）；`build.gradle` 首次编译时自动从
Modrinth Maven / CurseMaven 下载（约 76 MB，TACZ 单个约 65 MB），之后走缓存可离线构建。

| 模组 | 版本 | 来源 | 适配内容 |
| --- | --- | --- | --- |
| 农夫乐事 Farmer's Delight | 1.21.1-1.3.2 | Modrinth | 烹饪锅、砧板、派/大餐分食 |
| 森罗物语：厨房 Kaleidoscope Cookery | 1.7.0-neoforge+mc1.21.1 | Modrinth | 炒锅/汤锅/茶壶/蒸笼/砧板/石磨/摆放食物 |
| 森罗物语：酒馆 Kaleidoscope Tavern | 1.2.0-neoforge+mc1.21.1 | Modrinth | 木桶、调酒器、压榨桶 |
| CrockPot Continued | 1.1.1 | CurseMaven（CF 1839321 / 10229893） | 炖锅四格食材动态合并及作物词条 |
| TACZ | 1.2.0-hotfix2 | CurseMaven（CF 1028108 / 10115790） | 枪械直接命中感知倍率 |
| 铁魔法 irons_spellbooks | — | 不编译，运行时按属性 ID 查找 | 最大魔力、全法术强度 |
| 新生魔艺 ars_nouveau | — | 不编译，运行时按属性 ID 查找 | 最大魔力 |

后两个模组只通过属性注册表做软兼容，缺失时静默跳过，下表是魔力属性的具体作用对象：

| 属性 ID | 运算 | 每级默认 | 效果 |
| --- | --- | --- | --- |
| `irons_spellbooks:max_mana` | `ADD_MULTIPLIED_TOTAL` | +2.5% | 最大魔力 |
| `irons_spellbooks:spell_power` | `ADD_MULTIPLIED_TOTAL` | +0.5% | 全法术强度 |
| `ars_nouveau:perk.max_mana` | `ADD_MULTIPLIED_TOTAL` | +2.5% | 最大魔力，参与新生魔艺最终数值计算 |

满级（默认 Lv20）时：最大魔力 +50%、铁魔法全法术强度 +10%。

注意：**只加临时属性修正**，不改基础值，玩家死亡重生/切换维度/配置重载后重新应用。
两个模组共用同一个 `max_mana_percent`，同时安装时都会获得加成——这是刻意设计
（魔力属性对两种施法体系都该有效），不是重复计算。属性 ID 动态查找，模组升级只要 ID 不变就继续生效，
属性不存在时旧修正会被清掉、不残留。

## 配置

首次启动生成 `config/eternal_spice_of_nefia/`，四个带中文注释的 TOML：

- `settings.toml`：`schema = 6`；`[general]` 词条上限与最少食材数，`[display]` 三个显示开关。
- `values.toml`：食养点公式参数，自动生成 0 级到上限的所有值。
- `growth.toml`：八项属性的 `max_level`、`points_per_level` 与每级加成。
- `foods.toml`：`[[foods]]` 的 `tag` / `item` / `regex` + `levels`，可选 `priority`，以及 `[[blacklist]]`。

改完执行 `/spice reload`（需 OP）重新读取并广播。优先级：标签 0、正则 10、单个物品 100，
同一属性先比优先级再看等级。也支持数据包规则：`data/<命名空间>/eternal_spice_of_nefia/foods/` 下放 JSON，
执行原版 `/reload` 生效。

## 属性接入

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

## 当前未包含

- 1.20.1 Forge 实现（见 `main` 分支）。
- 竹托盘适配、流浪商人魅力价格适配。
