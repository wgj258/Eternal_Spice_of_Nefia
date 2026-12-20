# 奈菲亚永恒调味 — Minecraft 1.20.1 Forge

把「艾琳的食物长期养成」带进《我的世界》：用食材词条、动态成品与永久食养成长，
让每一次烹饪和进食都有长期意义。

> 名称致敬两个作品：
> **Eternal League of Nefia**（Elona 的全称，八项食养属性即沿用其属性体系）
> 与 **The Spice of Life**（生活调味料，以饮食多样性为核心机制的模组）。

- 运行环境：Minecraft **1.20.1** + Forge **47.4.28**（Java 17）
- 许可证：**MIT**（见 [LICENSE](LICENSE)）
- 作者：WGJ_258, deepseek

本项目是 1.21.1 NeoForge 版的独立 1.20.1 Forge 移植版，两个版本分别维护、互不覆盖。

## 构建

环境：Minecraft **1.20.1**、Forge **47.4.28**、Java 17 字节码、ForgeGradle 6。

```powershell
./gradlew.bat build
```

产物：`build/libs/eternal_spice_of_nefia-0.1.0-forge+mc1.20.1.jar`

### 可选联动模组（自动下载，无需手动准备）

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
已实测：清空 Gradle 缓存且删除 `libs/` 的全新环境下，`compileJava` 约 7 分钟可完成。

如果你有本地副本，放进 `libs/` 即可，本地 jar 与远程坐标同时参与编译，互不冲突。
若你完全不需要兼容层，可以删除 `src/main/java/com/nefia/eternalspice/mixin/compat/`、
`compat/CompatSelfCheck.java`、`compat/tacz/`，并从两个 mixin 配置里移除对应条目，
再删掉 `build.gradle` 里的 `compatMods` 列表即可完全离线构建。

`third_party_src/` 只是本地阅读用的第三方源码参考，同样不随仓库分发。

## 已移植内容

- 八项食养属性、FoodData 有符号词条、动态成品菜、衰减/厌食、美食家进度与提示。
- schema 6 的四文件配置文件夹、旧版配置迁移、值表/成长/效率表、`eternal_spice_of_nefia:foods/*` 数据包规则。
- 教程书 7 页、游戏内编辑食材词条、设置页、作弊指令：
  `/spice attribute <players> set|add|reset|get ...`、`/spice gourmet <players> set <count>`。
- 食养属性/附魔/村民折扣等接入与动态成品菜预览、吃下/放置/取出/掉落流程。
- **1.21.1 Data Components → 1.20.1 ItemStack NBT**：原 `ModComponents` 组件改为集中 NBT 读写适配器，
  数据随物品栈持久化、同步和复制，不依赖组件注册。
- **NeoForge payload → Forge SimpleChannel**：同步规则、进度、美食家、设置编辑和词条编辑五个消息。
- 1.20.1 Forge 事件：`TickEvent`、`LivingHurtEvent`、`AddReloadListenerEvent`、`OnDatapackSyncEvent` 等。
- 1.20.1 Forge `SavedData`、`AttributeModifier`（UUID）以及 Forge 物品/能力包装器。
- 1.21.1 的 `BlockDropsEvent` 在 Forge 1.20.1 不存在，改为 `Block.dropResources` Mixin 还原放置食物掉落。
- **网络同步判空**：GameTest 与部分集成环境会构造没有 Netty 通道的 `ServerPlayer`（测试替身、
  尚未完成握手的连接）。`Network` 的四条同步路径现在统一用 `canReceive(player)` 检查
  `connection`、`connection.connection` 与 `channel()`，无通道时静默跳过，
  不再抛出 `Channel.pipeline()` NPE。

## 联动模组（1.20.1 Forge）

- 农夫乐事 **1.3.4**：烹饪锅、砧板、派/大餐分食。
- 森罗物语：厨房 **1.7.0-forge+mc1.20.1**：炒锅/汤锅/茶壶/蒸笼/砧板/石磨/摆放食物。
- 森罗物语：酒馆 **1.2.0-forge+mc1.20.1**：木桶、调酒器、压榨桶。
- Crockpot **1.1.1 (mc1.20.1 release)**：炖锅四格食材动态合并及 1.20.1 作物词条。
- TACZ **1.2.0-hotfix2 forge-1.20.1**：枪械直接命中感知倍率。
- 铁魔法 **irons_spellbooks**：魔力属性驱动最大魔力与全法术强度。
- 新生魔艺 **ars_nouveau**：魔力属性驱动最大魔力。

### 铁魔法与新生魔艺（魔力属性的作用对象）

这两个模组**不参与编译**，也没有任何 Mixin 或硬引用。实现方式是
`NutrientEffects.updateOptional()` 按属性注册表查找属性 ID，找不到就静默跳过：

```java
Optional<Attribute> attribute = BuiltInRegistries.ATTRIBUTE.getOptional(attrId);
if (attribute.isEmpty()) return;   // 模组不在，直接跳过
```

因此两者都是纯粹的软兼容：**不装不影响任何功能，装了才生效**，也不会因为它们缺席而报错。

魔力等级带来的加成（默认每级，可在 `growth.toml` 的 `[growth.magic.bonuses]` 调整）：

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

所有 AttributeModifier 都只加在临时修正上，不直接改基础属性；玩家死亡重生/切换维度/配置重载后重新应用。

森罗物语 1.20.1 仍使用 `forge:` 标签名；本模组的语义标签同时包含 `c:` 与 `forge:` 的可选引用，
数据包目录使用 1.20.1 的 `tags/items`（复数）路径。

**纯原版环境词条修复**：`foods/vegetable.json` 原先只引用 `#c:*` / `#forge:vegetables`，
在没有 CrockPot / 农夫乐事的纯原版环境里，原版胡萝卜等蔬菜拿不到任何词条。现在该标签直接列出
`minecraft:carrot / golden_carrot / potato / beetroot`，并保留可选 `#forge:crops`、
`#forge:vegetables`、`#forge:vegetables/{carrot,potato,beetroot}`、`#forge:crops/cabbage` 引用，
兼容环境行为不变。

森罗物语 1.20.1 的 `BaseRecipe` 是接口，Mixin 0.8.5 不能直接向接口方法注入；兼容 Mixin 改为给
`PotRecipe / FlexPotRecipe / StockpotRecipe / FlexStockpotRecipe` 四个具体配方类添加 `m_5874_` 覆盖，
在返回前按实际容器格/牛奶汤底写入动态快照。可选模组 Mixin 使用生产映射（`remap=false`），
与对应的 1.20.1 Forge 生产 jar 匹配。

## 验证记录

- `production-selfcheck.log`：在实际 **Forge 1.20.1-47.4.28 生产环境**（Axolotl 1.20.1 测试实例）中，
  24 个可选目标类全部加载并成功应用 Mixin；食养、配方、牛奶汤底、裹糖串、摆放食物、KSC 盘装按份数据、
  TACZ 20 级 +30% 倍率、Crockpot 作物与四格配方、农夫乐事/厨房/酒馆配方富化检查全部通过。
  另外针对“放下后食用”增加了实际交互回归：真实煎锅配方产出的填馅南瓜方块、KSC 一盘包子经 `useOn`
  放置后，取份、吃下均通过；回归同时覆盖 **生存与创造模式**。
  `production-selfcheck-persistence.log` 另记录了一次完整保存/重进世界后放置快照仍能正确取份、吃下的验证。
  旧存档中如果物品本身已经没有 `nefia_food_natures`（例如修复前做出的 5 个包子和无词条填馅南瓜方块），
  说明它从未带过动态数据；这类旧物品需要重新烹饪/制作，不能凭放置恢复。
- **创造模式放置修复**：1.20.1 `BlockItem.place` 在创造模式（instabuild）不会执行 `ItemStack.shrink(1)`，
  原先挂在 `shrink` 上的重定向因此从未运行，导致创造世界放置方块食物时不会保存快照。现在改为在
  `place` 的 `HEAD` 记录放置前的物品栈、在 `RETURN` 且返回动作成功时写入快照，不再依赖 `shrink`，
  生存与创造模式均生效。
- **客户端预测幽灵物品修复**：农夫乐事 `FeastBlock.use`（及 KSC 盘/堆叠/糖串、FD 派切片的客户端预测）
  在客户端也会执行取份逻辑，但客户端没有服务端放置快照；若背包已有带词条的同类食物，服务端会把新取出的
  带词条食物合并进旧堆，而客户端此前新增的无词条堆不会被覆盖，形成“幽灵物品”。现在这些取份/弹出/切片
  动作在客户端只做方块状态预测，不再本地发放物品；物品由服务端权威发放并同步，避免多出无词条堆。
- 另在无联动的 Forge 1.20.1 开发专用服务器上完成启动冒烟测试，加载 48 条默认食物规则、cap=15。

## Forge 1.20.1 GameTest 底座

1.21.1 的 NeoForge GameTest 已移植为 Forge 1.20.1 GameTest，共 **16 个测试**，在
`runGameTestServer` 下全部通过（`All 16 required tests passed`，见 `verification/gametest-run.log`）：

```powershell
./gradlew.bat runGameTestServer
```

搭建要点（1.20.1 与 1.21.1 的差异）：

- GameTest 模板目录是 **`data/<ns>/structures/simple.nbt`**（复数）；1.21 的单数 `structure/` 不会被读取。
  该 nbt 必须是完整结构（3×5×5 stone、DataVersion 3465），只有 DataVersion 的空文件会导致模板加载失败。
- `gameTestServer` run 只需 `forge.enabledGameTestNamespaces` 和 `forge.enableGameTest`，
  **不要**再设置 `main`（默认 launch target `forgegametestserveruserdev` 才正确）。
- 配方数据目录是 **`recipes/`**（复数）且 result 用 `"item"`；1.21 的 `recipe/` + `"id"` 在 1.20.1 完全不会加载。
- 结构文件与 GameTest 类在 `jar` 任务里排除，不进入发布 jar。

测试覆盖：默认规则/标签并集、公式与设置往返、同优先级取最高、动态成品菜求和与上限、
效率与取整表、schema 迁移、吃下按实际饥饿差值给点、教程书配方与 Elin 描述表、
美食家计数与称号、合成预览与 Shift 合成堆叠、负面词条与厌食、放置食物快照与食用/掉落、
**创造/生存双模式放置**、**取份与已有带词条堆叠合并**、**侧车 SavedData 存档重载**、
**死亡克隆与无网络通道玩家的同步判空**。

## 客户端走查

`-PuiCheck` 启动开发客户端（`runClient -PuiCheck`，仅开发用，`--quickPlaySingleplayer nefia_ui_test`）
自动渲染教程书 7 页、食材词条编辑器、真实 tooltip 路径与宿主设置回写，并逐页截图。
本轮 7 页 + 编辑器 + tooltip 全部正常，截图见 `verification/nefia_guide_page_*.png`、
`verification/nefia_food_editor.png`，日志见 `verification/client-uicheck.log`。

测试实例中的 `nefia_port_check` 是重新创建的测试世界。为让现有 1.20.1 测试实例能加载 Crockpot 1.1.1，
测试环境额外安装了 JEI/JEED/MezzConfig，并移除了测试副本 Crockpot jar 中无用的 Create 标签条目；
同时为避免现有 Oculus 与 Java 21 的启动崩溃，测试实例中 Oculus 暂时处于 `.disabled` 状态。
发布 jar 本身不包含上述测试环境修补。
