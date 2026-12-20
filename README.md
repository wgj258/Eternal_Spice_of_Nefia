# 奈菲亚永恒调味

把 Elin 的“食物长期养成属性”带进《我的世界》的 **1.21.1 NeoForge** 模组。

> 名称致敬两个作品：
> **Eternal League of Nefia**（Elona 的全称，八项食养属性即沿用其属性体系）
> 与 **The Spice of Life**（生活调味料，以饮食多样性为核心机制的模组）。

- 运行环境：Minecraft **1.21.1** + NeoForge **21.1.268**（JDK 21）
- 许可证：**MIT**（见 [LICENSE](LICENSE)）
- 作者：WGJ_258, deepseek
- 模组封面使用 `logo.png`（在 `META-INF/neoforge.mods.toml` 的 `logoFile` 中声明）。

同仓库另有 **1.20.1 Forge** 移植版，位于 `neoforge-1.21.1` 之外的 `main` 分支。
两个版本分别维护、互不覆盖。

## 已实现内容

- 八项独立食养属性：力量、体质、灵巧、感知、学习、意志、魔力、魅力。
- 轻微、有上限的被动成长；每项默认 20 级、每级 10000 食养点。平时不会自然衰减，但负面词条会扣减食养点并可能降级。
- 数据驱动的食物词条表：标签、单个物品 ID、完整物品 ID 正则；同一属性取最高值，不因多个标签叠级，不同属性可来自不同标签。
- 食养点默认由 `V(n)=110×n×1.1^(n-1)` 自动生成到当前词条上限（默认 Lv15）并配合饱食度效率表；结算按本次**实际恢复的饥饿值** `Δh`，不用饱和度。负数词条按 `V(|等级|) × 效率` 扣减，食养点最低为 0。
- 动态成品菜：结果物品仍是原模组物品，只在原物品栈上附加自定义 Data Component `eternal_spice_of_nefia:food_natures`。
- 固定食材永远优先，且固定食材不会写入动态数据；未登记食材的食物按中性处理，不猜测、不报错。
- 多食材逐属性加等级，单项绝对值默认封顶 Lv15；按最终等级重查 `V(n)`，没有额外 ×1.10 乘区。单个可食用输入不升阶。
- 负面词条、腐肉导致的 8 分钟厌食症，以及只在动作栏显示的低饱食度着色提示（不进入聊天栏、不弹标题）。
- 食养指南道具“奈菲亚永恒调味”：右键或按默认快捷键 `G` 打开七页中世纪书籍界面。目录按“食养 / 成长 / 其他”分组并加粗小标题，可点击条目跳转；悬停条目会变色并在前面显示原版羽毛贴图；箭头按钮翻页，左上弯曲箭头返回目录，右上火漆封蜡叉号关闭。七页为目录、食养进度、词条点数与饱食效率、每级加成·一、每级加成·二、美食家成长、模组设置。原“核心规则”和“负面词条与提示”页已整体删除。
- “模组设置”页允许单人/LAN 主机在游戏内开关 Elin 描述、附加直观属性名、美食家系统并 ±1 调整食物词条上限；改动立即写入配置并同步给所有在线玩家。远程客户端只读。页面上的“编辑食材词条”还能搜索物品 ID 或 `#标签`，直接编辑 `foods.toml` 中包括默认规则在内的八项词条；支持修改原规则、给某物品新建最高优先级规则，也支持新建标签规则。
- 教程书生存获得方式：无序合成 **书 + 面包**。快捷键可在原版按键设置中重绑定，无需持有实体书即可打开。
- 服务端权威配置 + 自定义网络同步：客户端界面和提示使用服务器下发的当前快照。
- 食物词条逐条分行显示为 `[魔力Lv1]` 这类方括号标签，八项属性各有独立颜色；达到配置中食物词条上限（默认 Lv15）的词条会变为实时流动的彩虹渐变色，等级上限改为多少就在多少级触发。
- 描述风格可在配置选择：默认 Elin 形态描述（如 `[Lv9 丝般口感]`），可同时附直观属性名（如 `[Lv9 丝般口感(力量)]`）；关闭 Elin 后显示直观描述（如 `[力量Lv9]`）。创造模式玩家始终看到直观描述。
- 美食家成长：按不同食物物品 ID 计数，吃第 1/5/10/15 种各解锁前 1/2/3/全部特性；15 种后强制叠加直观词。称号依次为无名者、贪食者、料理人、美食家、美食猎人；进度可在教程书查看，关闭美食家系统时所有特性直接可见。生存模式且美食家尚未完全解锁时，提示末尾会写明“还有 N 条未知特性”；玩家属性升级和美食家称号提升会播放原版经验升级音效。
- 作弊指令：`/spice attribute <players> set|add <属性> <数值>`、`... reset [属性]`、`... get <属性>` 和 `/spice gourmet <players> set <已吃种数>`（均需权限 2）。可精确设置测试用的食养属性等级或美食家进度。
- 可选联动：铁魔法（最大魔力、全法术强度）、新生魔艺（最大魔力）、TACZ（感知的远程伤害加成同样作用于枪械直接命中）、Crockpot 1.1.1（炖锅四格输入动态快照与作物词条）；缺失时其余功能照常工作。

## 构建

需要 **JDK 21**。本项目使用 Gradle 8.9 wrapper：

```powershell
./gradlew.bat build
```

产物在 `build/libs/eternal_spice_of_nefia-0.1.0.jar`。

### 可选联动模组（自动下载，无需手动准备）

本模组对以下模组做**软兼容**。它们只是 `compileOnly` 编译依赖，**不会打进发布 jar**，
也**不随本仓库分发**（版权归各自作者）；`build.gradle` 会在首次编译时自动从
Modrinth Maven / CurseMaven 下载：

| 模组 | 版本 | 来源 |
| --- | --- | --- |
| 农夫乐事 Farmer's Delight | 1.21.1-1.3.2 | Modrinth |
| 森罗物语：厨房 Kaleidoscope Cookery | 1.7.0-neoforge+mc1.21.1 | Modrinth |
| 森罗物语：酒馆 Kaleidoscope Tavern | 1.2.0-neoforge+mc1.21.1 | Modrinth |
| CrockPot Continued | 1.1.1 | CurseMaven（CF 1839321 / 10229893） |
| TACZ Timeless and Classics Zero | 1.2.0-hotfix2 | CurseMaven（CF 1028108 / 10115790） |

首次构建需要联网（约 76 MB，TACZ 单个约 65 MB），之后走 Gradle 缓存可离线构建。
已实测：删除 `libs/` 后 `compileModWithEcj` 仍可完成。

如果你有本地副本，放进 `libs/` 即可，本地 jar 与远程坐标同时参与编译，互不冲突。

说明：

- 当前构建机的 `javac` 在重编译一个 Minecraft `package-info` 时失败，因此 `build.gradle` 让 ModDevGradle 和项目源码都使用 Eclipse ECJ；`compileJava` 被禁用，实际编译任务是 `compileModWithEcj`。这不影响产出的模组 jar。
- `devruntime/farmersdelight-1.3.2-devfix.jar` 只用于本机开发验证：它移除了农夫乐事一个无关的 datafix mixin（其 lambda 名在 ECJ 重编译的 Minecraft 工件中不同）。正式发布的模组不包含该 jar，也不是运行时依赖。
- 模组名称/描述在 `gradle.properties` 中以 Unicode 转义保存，构建产物 `META-INF/neoforge.mods.toml` 因而是正确 UTF-8，修复启动器把中文显示成乱码的问题。

## 配置

首次启动会生成 `config/eternal_spice_of_nefia/` 文件夹（服务器目录下的 `config/`，开发环境为 `run/config/`）。
配置按用途分成四个带中文注释的 TOML 文件：

- `settings.toml`：`schema = 6`；`[general] food_level_cap = 15`、`min_food_inputs = 2`；`[display]` 的 `elin_description`、`show_intuitive_description`、`gourmet_system` 三个开关。
- `values.toml`：`[food_values]` 的 `base = 110.0`、`growth = 1.1`、`round_digits = 2`；按 `V(n) = base × n × growth^(n-1)` 自动生成 0 级到词条上限的所有值，改 `food_level_cap` 无需手填表。`[efficiency]` 仍用清晰注释解释本次实际恢复的饥饿点数和倍率分档。
- `growth.toml`：八项玩家属性的 `max_level`、`points_per_level` 与 `[growth.<属性>.bonuses]` 每级加成。
- `foods.toml`：`[[foods]]` 的 `tag` / `item` / `regex` + `levels`，可选 `priority`，以及 `[[blacklist]]`。

### 教程书内编辑设置

教程书目录的“其他 → 模组设置”新增设置页。**只有单人世界或局域网主机能修改**：可以开关 Elin 描述、附加直观属性名、美食家系统，并微调食物词条等级上限（每次 ±1，上限硬限制 127）。
设置修改会立即写回 `settings.toml`、重新加载规则并同步给该世界的所有在线玩家；远程联机客户端会看到同样的页面但按钮不可用，只能由主机修改。其余数值仍请编辑配置文件夹后执行 `/spice reload`。

### 游戏内编辑食材词条

设置页的“编辑食材词条”打开规则列表。搜索框可输入物品 ID、标签 `#namespace:path`，或不完整的路径关键词：

- 输入物品 ID（如 `minecraft:apple`、`crockpot:pepper`）会列出所有能匹配该物品的规则：物品专属规则、蔬菜/水果等通用标签、具体作物标签和正则规则。
- 也可直接输入 `#标签` 搜索标签规则；输入关键词可按规则表达式筛选。
- 点击任意规则进入编辑页，八项属性各有 `-`/`+`，可按当前 `food_level_cap` 的正负范围调整；`0` 表示该项没有词条。保存直接改 `foods.toml` 中那条规则（默认 48 条规则全部可编辑），保留注释和其他规则；直接编辑某条默认规则时，把某项改为 0 就会从这条规则里移除该词条。
- 若输入了有效的物品 ID 但想给它单独指定一套词条，点“新增物品规则”会建一条默认优先级 100 的物品专属规则，并列出该物品的全部当前匹配规则供参考；若已有相同物品规则则打开它。注意这是新增高优先级规则而不是复制整份默认数据：其他属性仍可来自较低优先级的通用标签，想完全替换可编辑对应的默认规则。
- 输入有效 `#标签` 后可点“新增标签规则”创建新的标签规则（默认优先级 0）。
- 与设置页相同：仅单人/LAN 主机可保存；写入后立即重载并广播新规则。其他联机客户端只能查看。

### 测试/作弊指令

需要权限等级 2（单机需开启作弊）：

```text
/spice attribute <targets> set <attribute> <level>
/spice attribute <targets> add <attribute> <delta>
/spice attribute <targets> reset [attribute]
/spice attribute <targets> get <attribute>
/spice gourmet <targets> set <distinct_count>
```

`attribute` 是 `strength / constitution / dexterity / perception / learning / willpower / magic / charisma`。`set` 会换成对应的食养点，等级会限制在 0 到该属性的 `max_level`；`add` 在当前等级上增减并截断。`gourmet` 设置已品尝食物种数，用于测试 1/5/10/15 阈值及美食家称号。

首次升级到本版本时，旧的 `config/eternal_spice_of_nefia.toml` 会自动拆分成上述四个文件：旧单文件保留为 `eternal_spice_of_nefia.toml.v4.bak`，之前版本的 `.v1/.v2/.v3.bak` 也保留；旧默认 `food_level_cap=9` 会升为新的默认 `15`，旧默认等级表改由公式生成，用户自定义的等级/成长/词条值会保留。已经在使用上一版 schema5 配置文件夹的，会自动追加本轮新增的 6 条默认规则并把 `settings.toml` 的 schema 升到 6；`settings.toml`/`foods.toml` 的旧版本分别留为 `.v5.bak`。`schema` 现在为 6。

默认优先级：标签 0、正则 10、单个物品 100。同一属性先比优先级，再看等级；高优先级规则可以覆盖低优先级结果。
`regex` 对完整物品 ID 做 `matches()`（整个 ID 匹配）。例如：

```toml
[[foods]]
regex = '^mymod:.*_stew$'
levels = { constitution = 3, strength = 2 }

[[foods]]
item = 'minecraft:baked_potato'
levels = { magic = 7 }
priority = 100
```

改完配置后在游戏内执行（需要 OP 权限）：

```text
/spice reload
```

它重新读取 TOML、刷新所有在线玩家的属性修正，并广播新的规则/进度快照。
提示会发到命令执行者；其他客户端静默更新数值，不需要改本地文件。

迁移旧 `schema = 1/2/3` 时仍会先补齐缺失的新默认规则、把旧的默认作物 Lv2 降为 Lv1，并补上 `[display]`；再拆分为新文件夹。`/spice reload` 也会触发检查。

### 数据包规则

在任意已启用数据包的
`data/<命名空间>/eternal_spice_of_nefia/foods/` 下放 JSON：

```json
{
  "foods": [
    { "tag": "eternal_spice_of_nefia:foods/fruit", "levels": { "charisma": 2 } },
    { "regex": "^mymod:.*_stew$", "levels": { "constitution": 3 } }
  ],
  "blacklist": [
    { "item": "minecraft:rotten_flesh" }
  ]
}
```

执行原版 `/reload`（或重启）会重新读取数据包规则并重新同步。数据包规则与 TOML 默认规则合并；
按上面的优先级规则覆盖。默认语义标签位于 jar 内
`data/eternal_spice_of_nefia/tags/item/foods/`，可以检查或由数据包继续扩展。

## 默认食物表

默认数值完全按已确认设计实现：鸡肉/兔肉（灵巧3、力量1、体质1）、鱼肉（感知3、灵巧1、学习1）、
蛋（力量2、体质2、学习1）、猪肉（力量2、体质3）、牛肉（力量3、体质2）、羊肉（体质3、学习1、力量1）、
蔬菜（学习1）、水果（魅力1）、胡萝卜（感知1）、马铃薯（意志1）、甜菜（魔力1）、小麦（体质1）、
南瓜（力量1）、甘蔗（魔力1）、西瓜片/西瓜（魔力1）、苹果（魔力1）、甜浆果/发光浆果（魔力1）、
可可豆（魔力3）、蘑菇（魔力1）、红蘑菇（灵巧3）、棕蘑菇（感知3）、
牛奶（除意志外其余七项各1）、仙人掌（意志3）、海带（感知1）、下界疣（学习3）、
绯红菌（力量3）、诡异菌（灵巧3）、紫颂果（感知3）。

新增细分与特殊词条：

- 卷心菜类（含卷心菜叶）：感知1（并保留通用蔬菜学习1）
- 洋葱类：力量1（并保留通用蔬菜学习1）
- 番茄类：学习3（专属规则 priority 1，覆盖通用蔬菜学习1）
- 辣椒：魔力1（并保留通用蔬菜学习1）
- 葡萄类：魔力1（并保留通用水果的魅力1）
- 生菜：感知1（并保留通用蔬菜学习1）
- 猪儿虫（`kaleidoscope_cookery:caterpillar`）：力量9、体质6
- 糖：魔力3；黏液球：魅力3（两者是非可食用成品，但作为食材贡献词条）
- 鱼肉语义标签额外包含 `kaleidoscope_cookery:sashimi`（刺身），获得鱼肉全词条
- 腐肉：灵巧-2、感知-2、魔力-2、意志+4
- 蜘蛛眼：魔力-2、学习-2、灵巧-2、感知+4

本轮平衡性调整把 11 条原作物专属 Lv2 降为 Lv1：胡萝卜、马铃薯、甜菜根、南瓜、甘蔗、苹果、
甜浆果、发光浆果、卷心菜、辣椒、葡萄。番茄的学习 Lv3 与糖、黏液球、可可豆、蘑菇等其他 Lv3 不变。

新增继承词条：

- 稻米类：感知1（`foods/grain/rice` 引用 `#c:crops/rice`、`#c:grain/rice`，覆盖森罗物语与农夫乐事的 `rice`）
- `farmersdelight:pumpkin_slice`：加入 `foods/pumpkin`，继承南瓜（力量1）
- 小麦加工品：`foods/wheat` 现在引用 `#c:dough`、`#c:foods/dough`、`#c:foods/dough/wheat`、`#c:flours/wheat`，
  并补入没有现成标签的 `kaleidoscope_cookery:raw_noodles`；因此 `raw_dough`、农夫乐事 `wheat_dough`、`flour`、`raw_noodles` 都继承小麦的体质1

负面/正面混合词条逐属性分别结算；例如腐肉的负面四项按 `V(2) × f(Δh)` 扣减，
正面的意志+4按 `V(4) × f(Δh)` 增加。负数同样按四舍五入取整；点数最低为 0，
跨过升级线时会降级，对应被动加成由刷新逻辑同步降低（可能降为 0）。

标签是稳定的语义层，例如 `foods/vegetable`、`foods/fruit`、`foods/meat/beef`；
标签内部引用原版物品和 `c:` / `forge:` 通用标签。金胡萝卜同时属于胡萝卜和蔬菜，
因此不会只得到蔬菜学习1而丢掉胡萝卜感知1；水果也会把甜浆果、发光浆果、金苹果等包含在内。
牛奶通过 `c:drinks/milk` 同时覆盖农夫乐事奶瓶等同类物品。

蔬菜语义标签引用 `#c:foods/vegetable`、`#c:foods/vegetables` 和 `#c:vegetables`：
最后一个是森罗物语实际提供的蔬菜语义标签，覆盖生菜、番茄、红辣椒、青辣椒（并可选带入卷心菜）。
默认不会引用更宽的 `#c:crops`，因为它还包含水稻、小麦、可可豆、甘蔗等谷物/工业作物。
稻米使用单独的 `foods/grain/rice` 语义标签（`#c:crops/rice` + `#c:grain/rice`）获得感知1，不继承蔬菜。

水果语义标签除了 `c:foods/fruit(s)`、`c:foods/berry/berries` 外，还引用酒馆的
`#c:fruits` 和更细的 `foods/fruit/grape`。葡萄语义标签引用 `#c:fruits/grapes`，
并把青葡萄、金葡萄、冰葡萄以 `required: false` 的物品 ID 补入；四种葡萄获得通用的魅力 Lv1
以及专属魔力 Lv1。细分规则使用 `foods/vegetable/cabbage`、`onion`、`tomato`、`chili`、`lettuce`、
`foods/grain/rice`、`foods/caterpillar`、`foods/fruit/grape` 等语义标签，来源是模组提供的 `c:` 标签。

固定词条的覆盖审计见 [docs/food-coverage-audit.md](docs/food-coverage-audit.md)：
当前环境下 74 项有专门或具体类别词条，0 项只有通用类别词条，224 项固定表为空（多数是加工菜品，
实际由配方动态写入数据；未登记的创造栏成品或中性食材为无词条）。

本轮新增的固定食材词条：

- 糖类加入蜂蜜瓶：`foods/sugar`（魔力3）。
- 骨头：`foods/bone`（引用 `#c:bones`、`#forge:bones` 可选；体质2）。
- 全部花：`foods/flower`（引用 `#minecraft:flowers`、可选 `#c:flowers`/`#forge:flowers`；感知1）。
- Crockpot 作物：通用蔬菜/水果标签新增可选 `#forge:vegetables`、`#forge:fruits`；洋葱/番茄/辣椒补上 `#forge:crops/...` 和 `#forge:vegetables/...` 引用。新增大蒜（力量1）、茄子（体质1）、玉米（灵巧1）、芦笋（感知1），每项同时保留通用蔬菜的学习1，专属附加均不超过 Lv1。

非可食用的已登记食材（小麦、甘蔗、可可豆、下界疣、仙人掌、西瓜方块、糖、黏液球等）也参与词条加算；
但未被 `food_carriers` 标记的普通非食物产物（碗、工具等）不会获得动态食养数据；糖等已登记食材的固定词条只在作为配料时贡献。

## 负面词条、厌食症与饥饿提示

- 负面词条沿用同一 `V(|等级|) × f(Δh)` 公式，逐属性四舍五入后扣减对应食养点；扣到 0 就不再下降。
  扣减跨过升级线会降级，属性/被动加成随 `NutrientEffects.refresh` 同步更新（例如灵巧降级会降低移动速度加成）。
- 吃下腐肉先按它自己的词条结算本次进食，然后获得 **厌食症**：持续 8 分钟（9600 tick），
  是有图标的 `HARMFUL` 药水效果。效果期间任何食物都无法获得正向食养点（不会升级），
  但负面词条仍会扣减（吃更多腐肉/蜘蛛眼不会变成免费餐），食物也仍正常恢复饥饿值；
  再次吃腐肉会刷新到 8 分钟。牛奶等原版驱散手段可以移除它。
- 厌食症期间每次实际吃下食物，都会在**动作栏**显示红字“呃，你感觉自己没法吃下任何东西”。
- 饱食度分档提示只在跨入新档位时显示一次（同一档位不重复刷屏）；回到 ≥14 时清除：

| 饱食度 | 提示文字 | 颜色 |
|---|---|---|
| `< 14` | 有点想吃东西 | 黄色 |
| `< 12` | 饿了 | 金色 |
| `< 6` | 走不动啦 | 红色 |

- 上述提示和升级提示仍只使用 `displayClientMessage(..., true)` 的动作栏，不写聊天栏、不弹大标题；低饱食度提示本身不播放音效。食养属性升级和美食家称号提升时会播放原版经验升级音效。

## 词条显示、Elin 描述与美食家

- 食物提示逐条换行显示为带方括号的词条，例如 `[魔力Lv1]`、`[魅力Lv1]`。八项词条各有独立颜色：力量红、体质金、灵巧绿、感知青、学习蓝、意志沙色、魔力紫、魅力粉；负数词条同样按对应属性着色并保留 `Lv-` 数值。
- 某条词条的等级达到配置中的 `food_level_cap`（默认 15）时，整条（含括号）变成实时流动的逐字彩虹渐变色；颜色随时间连续变化，不是静止的固定渐变色。
- 生存模式下若美食家尚未解锁全部特性，提示末尾会显示“还有 N 条未知特性”；N 为该食物非零词条总数减去当前可见数。即使尚未解锁任何词条，也会提示剩余未知数量。创造模式不显示该提示。
- Elin 形态词按等级显示为 `[Lv1 味道独特]`、`[Lv9 丝般口感]` 之类；负数用负等级词（如 `[Lv-2 清淡]`），Lv7+ 一直使用 Lv7 词。原始表有 7 个词的属性（体质、学习）逐列对应；力量、灵巧、感知、意志、魔力、魅力六行原始表只给了 6 个词，当前按顺序对应负等级、Lv1-2、Lv3、Lv4、Lv5、Lv6，Lv6 与 Lv7+ 共用最后一个词（例如力量 Lv9 为“丝般口感”）。
- 默认 `elin_description=true`、`show_intuitive_description=false`，只显示 Elin 词；开启后同时显示属性名，例如 `[Lv9 丝般口感(力量)]`。`elin_description=false` 时回退到直观词 `[力量Lv9]`。
- 创造模式玩家始终看到直观词并忽略美食家的未解锁隐藏，直接看到全部词条。
- 美食家系统按**不同物品 ID**记录吃过的食物；`nutrition > 0` 的食物吃完后计入，包括腐肉、蛋糕/派/碗装菜的直接啃食和厌食症期间吃下的食物。不同配料生成的同名菜品仍算一种食物。
- 称号与可见条数：吃 0 种为 **无名者**（0 条）；1–4 种为 **贪食者**（前 1 条）；5–9 种为 **料理人**（前 2 条）；10–14 种为 **美食家**（前 3 条）；15+ 为 **美食猎人**（全部条数，并强制附加直观词）。前 N 条按力量、体质、灵巧、感知、学习、意志、魔力、魅力顺序过滤掉 Lv0 后取最前 N 个；负数词条也参与这个顺序。
- 美食猎人阶段在 Elin 描述开启时同时显示两者，例如 `[Lv9 丝般口感(力量)]`（即使 `show_intuitive_description` 默认关闭）；若 `elin_description=false`，只显示直观词。
- `[display] gourmet_system=false` 时关闭隐藏：所有食物词条立即可见；Elin/直观风格仍按前两项配置。教程书的美食家页会写明“美食家系统已关闭，所有食物的全部特性立即可见。若要开启，请在配置文件的 [display] 中把 gourmet_system 改为 true 并重载。”把 `gourmet_system` 改回 `true` 后 `/spice reload` 即可恢复。
- 美食家进度保存在玩家持久数据中，随死亡重生保留；教程书第 6 页只显示当前称号、已吃种数、下一阶段门槛、当前可见特性数量和系统开关提示，不再显示解锁方式说明。吃下新的食物使称号从无名者晋级为贪食者、料理人、美食家或美食猎人时，播放原版经验升级音效。
- 食养进度页把属性名称加粗；“进度”和“累计”按列对齐。进度分数数值按完成比例从红色经金色渐变到绿色，满级显示绿色“MAX/已满级”。
- “词条点数与饱食效率”页不显示 `V(n)` 数值表或效率分档表，只用三句通俗说明：食物词条等级越高获得食养点越多、肚子越饿时进食获得食养点越多、多个有效食材共同烹饪才会合并词条而单个食材不升阶。

## 属性接入

- 力量：`minecraft:attack_damage` 上的临时 `ADD_MULTIPLIED_TOTAL` 修正。
- 体质：`minecraft:armor_toughness` 上的临时 `ADD_VALUE` 修正。
- 灵巧：`minecraft:movement_speed` 上的临时 `ADD_MULTIPLIED_TOTAL` 修正。
- 感知：玩家拥有的箭、弩箭、投掷三叉戟（`AbstractArrow`）命中时按倍率增加伤害；法术/火焰弹等不算。安装 TACZ 时，通过 `EntityHurtByGunEvent.Pre` 对玩家枪械直接命中套用同一倍率（玩家 20 级默认 +30%），爆头倍率在其后相乘，不额外放大爆炸溅射；箭类与枪械不会重复计算。
- 学习：`PlayerXpEvent.XpChange`，只乘原版经验值，不影响食养点。
- 意志：`LivingHealEvent`，只作用于实际治疗；伤害吸收不经过治疗事件。
- 魔力：
  - `irons_spellbooks:max_mana` 上 `ADD_MULTIPLIED_TOTAL` 每级 +2.5%；
  - `irons_spellbooks:spell_power` 上 `ADD_MULTIPLIED_TOTAL` 每级 +0.5%；
  - `ars_nouveau:perk.max_mana` 上 `ADD_MULTIPLIED_TOTAL` 每级 +2.5%，会参与新生魔艺最终最大魔力计算；
  - 附魔台：在 `EnchantmentMenu` 计算费用和实际抽取附魔时，把玩家等级对应的附魔能力并入物品附魔能力；满级 +15，钻石基础10 → 25。附魔能力是整数，每级 0.75 按四舍五入到整数（满级正好15）。

**铁魔法与新生魔艺的兼容方式**：这两个模组不参与编译，也没有 Mixin 或硬引用。
`NutrientEffects.updateOptional()` 通过 `BuiltInRegistries.ATTRIBUTE.getOptional(属性ID)` 动态查找，
找不到就静默跳过，因此不装完全不影响功能，装了才生效。

| 属性 ID | 运算 | 每级默认 | 效果 |
| --- | --- | --- | --- |
| `irons_spellbooks:max_mana` | `ADD_MULTIPLIED_TOTAL` | +2.5% | 最大魔力 |
| `irons_spellbooks:spell_power` | `ADD_MULTIPLIED_TOTAL` | +0.5% | 全法术强度 |
| `ars_nouveau:perk.max_mana` | `ADD_MULTIPLIED_TOTAL` | +2.5% | 最大魔力，参与新生魔艺最终数值计算 |

满级（默认 Lv20）时最大魔力 +50%、铁魔法全法术强度 +10%。两者共用同一个
`max_mana_percent` 配置项，同时安装时都会获得最大魔力加成——这是刻意设计
（魔力属性对两种施法体系都该有效），不是重复计算。属性 ID 动态查找的好处是模组升级后
只要 ID 不变就继续生效，属性消失时旧修正会被清掉、不残留。

- 魅力：村民 `startTrading` 后对本次交易本次购买主成本按实际配置折扣调价；停止交易时原版会重置价格。当前适配普通村民；流浪商人的价格机制不同，未在本次范围。

所有 AttributeModifier 都只加在临时修正上，不直接改基础属性；玩家死亡重生/切换维度/配置重载后重新应用。

## 配方接入

通用：

- 合成台 / 自定义合成表：`CraftingMenu.slotChangedCraftingGrid` 生成结果预览时就写入成品数据（同时覆盖 2×2 玩家合成格和 3×3 合成台），使结果预览、连续鼠标合成和 Shift 连续合成看到的物品栈组件一致；`PlayerEvent.ItemCraftedEvent` 仍负责实际取走时的最终结算。修复了只在实际取出后才写数据时，Shift 连续合成产物无词条、以及预览与已合成成品无法堆叠的问题。
- 熔炉、高炉、烟熏炉、营火、农夫乐事煎锅等：Mixin `AbstractCookingRecipe.assemble`，单输入沿用原等级。
- 所有 `SingleItemRecipe` 家族：`SingleItemRecipeMixin`（森罗物语蒸笼、压榨桶等）。

可选模组适配（仅在模组存在时由 Mixin 插件启用）：

| 模组 | 适配点 |
|---|---|
| 农夫乐事 | `CookingPotRecipe.assemble`（前 6 格输入）；`CuttingBoardRecipe.rollResults` 和 `assemble` 的每个产出 |
| 森罗物语 | `BaseRecipe.assemble`（炒锅/灵活炒锅/汤锅/灵活汤锅）；`TeapotRecipe.assemble`；`SingleItemRecipe`（蒸笼）；`ChoppingBoardBlockEntity.onPutItem` 缓存前的配料结果；`MillstoneBlockEntity` 的随机产出插入前 |
| 森罗物语酒馆 | `BarrelRecipe.assemble`；`ShakerRecipe.assemble`；`SingleItemRecipe`（压榨桶） |
| Crockpot 1.1.1 | `CrockPotCookingRecipe.assemble`：把四格实际投入食材的词条快照合并到炖锅成品；`forge:`/`c:` 作物标签接入（玉米/茄子/大蒜/芦笋/洋葱/番茄/辣椒） |
| TACZ | `EntityHurtByGunEvent.Pre`：玩家用枪械直接命中前，把基础伤害乘以现有感知远程倍率；无 Mixin，仅事件监听，TACZ 不存在时不注册 |

本轮修复的非标准路径：

- **非食用中间产物**：`FoodStacks` 现在除可食用成品外，也允许 `eternal_spice_of_nefia:food_carriers` 中的物品保存动态快照；
  该标签包含森罗物语 `stuffed_dough_food`、`raw_zongzi`、`raw_bamboo_tube_rice` 等生料，以及农夫乐事 `#feasts`/`#pies`、
  森罗物语盘装菜和原版蛋糕类载体。碗、工具等普通非食物输出仍不写入。
- **汤锅牛奶底**：`StockpotInput` 的牛奶汤底 `minecraft:milk` 会以虚拟的 `Items.MILK_BUCKET` 词条参与合并并计入有效食材单位。
- **裹糖串**：所有糖浆类出餐把已由糖生成的基础快照与被裹串的实际数据合并，而不再返回无数据的 `recipe.result()`。
- **可放置食物**：每个维度的 `PlacedFoodData`（`SavedData`）按方块位置保存食物快照，只在放置/取份/啃食/破坏时做 O(1) 读写，不逐 tick 扫描。
  覆盖原版蛋糕/蜡烛蛋糕、农夫乐事 `FeastBlock`/`PieBlock`，森罗物语 `PlateBlock`、`StackableFoodBlock`、`CandiedSkewerBlock`、
  `FoodBiteBlock`；取份、切片、破坏掉落和直接啃食都会继承原数据，吃尽或破坏后清理条目。
- **盘装菜按份保存**：`serving_plates` 标签中的森罗物语盘装菜（`baozi_plate` 等 11 种）记录的是每份平均值，而不是所有拼盘食材的总和。5 个 Lv3 包子合成的一盘包子现在显示并取回 Lv3 包子，不会变成 5 个 Lv15 包子；吃剩的盘子重新补入包子时按剩余份数做加权平均，最后一份拿完清除快照。

森罗物语竹托盘（晾晒/回潮）的直接物品替换不在当前适配范围内；它不会被误当成已覆盖。
其他未专门适配的非标准机器仍会保持原模组功能，只是不会自动附加食养快照。

## 测试与验证

本机验证记录（完整日志在仓库根目录）：

- `gradle-gametest.log`：12 个 NeoForge GameTest 通过；覆盖默认 Lv15 与自动公式值、`food_level_cap=20` 自动生成 V(0..20)、`updateInteractiveSettings` 写入设置后重载、直接编辑/新增 `foods.toml` 规则（包括把默认蛋规则某项清零）、作弊等级与美食家进度辅助方法、命令树注册、骨头/花/蜂蜜新词条和 Crockpot 新规则数量等。旧 v1/v2 单文件迁移到四文件配置、schema5 文件夹追加新默认规则也都已验证。
- `gradle-compatcheck.log`：用可选模组实际 jar 加载并转换 24 个目标类；在加载 TACZ 与 Crockpot 1.1.1 的开发环境验证了 TACZ 枪械感知倍率（玩家 20 级为 +30%）、Crockpot 七种作物词条和四格炖锅配方的动态合并。新增回归：5 个 Lv3 包子拼盘后盘装数据为 Lv3（不是 Lv15），依次取回 5 个包子仍是 Lv3，最后一份取完清空侧存；手动补盘路径也已接入加权平均。原有农夫乐事/森罗物语/酒馆配方、牛奶汤底、裹糖串、中间产物与摆放食物等检查继续通过；审计结果为 74 项具体/专门词条、0 项仅通用、224 项固定表为空。
- `gradle-uicheck.log`：真实客户端启动、规则同步、确认指南在创造页、打开指南、渲染全部 7 页并逐页保存中文截图；模组设置页标签与按钮行对齐后通过真实网络数据包把“附加直观属性名”从关切到开，确认服务端写入配置并回传同步；随后打开“编辑食材词条”规则搜索页并截图，确认编辑器可正常渲染后干净退出。

截图示例保存在 `docs/screenshots/`（界面中的进度为 UI 自检专用的合成数值，不是游戏存档进度；
七页均已渲染验证，文档收录全部七页的清晰中文截图）；另附 `food-editor.png` 为规则搜索页。

### 开发验证命令

```powershell
./gradlew.bat runGameTestServer
./gradlew.bat runCompatCheck -PwithCompatMods
./gradlew.bat runCompatCheck -PwithCompatMods -PauditFoods   # 额外把可食用物品的固定词条覆盖写入日志
./gradlew.bat runClient -PuiCheck
```

开发环境已升到 NeoForge **21.1.268**（与测试实例一致，Crockpot 需要 21.1.265+）。`-PwithCompatMods` 在开发运行时加入 `libs/` 中的可选模组（包括本轮的 TACZ/Crockpot jar；它们只是 compileOnly/开发运行依赖，不会打进发布 jar）。`-PuiCheck` 会使用 `run/saves/nefia_ui_test` 快速单人并
自动打开七页指南、保存截图后退出；运行前请先把一个可正常进入的单人存档复制到该目录（开发验证时使用
了测试实例中的存档副本）。

## 当前未包含

- 1.20.1 Forge 实现。
- 竹托盘适配、流浪商人魅力价格适配。
