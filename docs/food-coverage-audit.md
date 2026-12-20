# 默认食物固定词条覆盖审计

统计环境：Minecraft 1.21.1 + NeoForge 21.1.268，并加载仓库 `libs/` 中用于开发验证的农夫乐事 1.3.2、森罗物语 1.7.0、森罗物语酒馆 1.2.0、Crockpot 1.1.1、TACZ 1.2.0-hotfix2 及其依赖。仅统计物品栈带有原版食物组件（可食用）的物品；TACZ 枪械/弹药不属于食物，不在统计内。

这里只审计**固定食物表**（标签/物品/正则）是否给该物品安排了词条。加工出的菜品即使不在固定表中，仍会由合成/烹饪适配器从实际投入的食材写入动态快照。

## 汇总

- 有专门或具体类别词条：74 项。
- 只有通用类别词条：0 项。
- 固定表没有条目：224 项（原版 10，农夫乐事 58，森罗物语 91，Crockpot 65）。多数是加工菜品，可由受支持的烹饪/合成动态获得数据。

## 固定表没有条目的可食用物品（224 项）

这些物品的固定词条为空。**不等于一定没有词条**：由受支持的烹饪/合成配方制成的成品会在物品栈上带动态数据；从创造模式直接拿出的未登记成品或中性食材则没有词条。

“只有通用词条”现在为 0：新增了骨头(体质2)、所有花(感知1)、蜂蜜(糖类魔力3)、Crockpot 新作物词条以及 `forge:` 通用蔬菜/水果覆盖。

### 原版 Minecraft（10 项）

- `minecraft:baked_potato`
- `minecraft:beetroot_soup`
- `minecraft:bread`
- `minecraft:cookie`
- `minecraft:mushroom_stew`
- `minecraft:ominous_bottle`
- `minecraft:poisonous_potato`
- `minecraft:pumpkin_pie`
- `minecraft:rabbit_stew`
- `minecraft:suspicious_stew`

### 农夫乐事 Farmer's Delight（58 项）

- `farmersdelight:apple_cider` — 苹果酒
- `farmersdelight:apple_pie_slice` — 苹果派切片
- `farmersdelight:bacon_and_eggs` — 培根蛋
- `farmersdelight:bacon_sandwich` — 培根三明治
- `farmersdelight:baked_cod_stew` — 烘焙鳕鱼炖
- `farmersdelight:barbecue_stick` — 烧烤串
- `farmersdelight:beef_stew` — 牛肉炖
- `farmersdelight:bone_broth` — 大骨汤
- `farmersdelight:cabbage_rolls` — 卷心菜卷
- `farmersdelight:cake_slice` — 蛋糕切片
- `farmersdelight:chicken_sandwich` — 鸡肉三明治
- `farmersdelight:chicken_soup` — 鸡肉汤
- `farmersdelight:chocolate_pie_slice` — 巧克力派切片
- `farmersdelight:cod_roll` — 鳕鱼寿司
- `farmersdelight:cooked_rice` — 米饭
- `farmersdelight:dog_food` — 狗粮
- `farmersdelight:dumplings` — 饺子
- `farmersdelight:egg_sandwich` — 夹蛋三明治
- `farmersdelight:fish_stew` — 鱼肉炖
- `farmersdelight:fried_rice` — 炒饭
- `farmersdelight:fruit_salad` — 水果沙拉
- `farmersdelight:gleaming_salad` — 碗装闪亮沙拉
- `farmersdelight:glow_berry_custard` — 发光浆果蛋奶沙司
- `farmersdelight:grilled_salmon` — 香烤鲑鱼
- `farmersdelight:ham` — 火腿
- `farmersdelight:hamburger` — 汉堡包
- `farmersdelight:honey_cookie` — 蜂蜜曲奇
- `farmersdelight:honey_glazed_ham` — 盘装蜜汁火腿
- `farmersdelight:kelp_roll` — 海带寿司卷
- `farmersdelight:kelp_roll_slice` — 海带寿司
- `farmersdelight:melon_popsicle` — 西瓜冰棍
- `farmersdelight:mixed_salad` — 混合沙拉
- `farmersdelight:mushroom_rice` — 蘑菇饭
- `farmersdelight:mutton_wrap` — 羊肉卷饼
- `farmersdelight:nether_salad` — 下界沙拉
- `farmersdelight:noodle_soup` — 面条汤
- `farmersdelight:onion_soup` — 洋葱汤
- `farmersdelight:pasta_with_meatballs` — 肉丸意面
- `farmersdelight:pasta_with_mutton_chop` — 羊排意面
- `farmersdelight:pie_crust` — 馅饼酥皮
- `farmersdelight:pumpkin_pie_slice` — 南瓜派切片
- `farmersdelight:pumpkin_soup` — 南瓜汤
- `farmersdelight:ratatouille` — 蔬菜杂烩
- `farmersdelight:raw_pasta` — 生意面
- `farmersdelight:roast_chicken` — 盘装烤鸡
- `farmersdelight:roasted_mutton_chops` — 烤羊排
- `farmersdelight:salmon_roll` — 鲑鱼寿司
- `farmersdelight:shepherds_pie` — 盘装牧羊人派
- `farmersdelight:smoked_ham` — 烟熏火腿
- `farmersdelight:squid_ink_pasta` — 鱿鱼墨面
- `farmersdelight:steak_and_potatoes` — 牛排配马铃薯
- `farmersdelight:stuffed_potato` — 填馅马铃薯
- `farmersdelight:stuffed_pumpkin` — 碗装填馅南瓜
- `farmersdelight:sweet_berry_cheesecake_slice` — 甜浆果芝士派切片
- `farmersdelight:sweet_berry_cookie` — 甜浆果曲奇
- `farmersdelight:tomato_sauce` — 番茄酱
- `farmersdelight:vegetable_noodles` — 蔬菜面
- `farmersdelight:vegetable_soup` — 蔬菜汤

### 森罗物语 Kaleidoscope Cookery（91 项）

- `kaleidoscope_cookery:apple_skewer` — 苹果串
- `kaleidoscope_cookery:bamboo_tube_rice` — 熟竹筒饭
- `kaleidoscope_cookery:baozi` — 包子
- `kaleidoscope_cookery:beef_meatball_soup` — 牛丸汤
- `kaleidoscope_cookery:beef_noodle` — 牛肉面
- `kaleidoscope_cookery:blaze_lamb_chop` — 烈焰羊排
- `kaleidoscope_cookery:borscht` — 罗宋汤
- `kaleidoscope_cookery:braised_beef` — 红烧牛肉
- `kaleidoscope_cookery:braised_beef_rice_bowl` — 红烧牛肉盖饭
- `kaleidoscope_cookery:braised_beef_with_potatoes` — 土豆炖牛肉
- `kaleidoscope_cookery:braised_pork_ribs` — 红烧排骨
- `kaleidoscope_cookery:brown_mushroom_pot_soup` — 棕蘑菇瓦罐汤
- `kaleidoscope_cookery:buddha_jumps_over_the_wall` — 佛跳墙
- `kaleidoscope_cookery:candied_apple_skewer` — 裹糖苹果串
- `kaleidoscope_cookery:candied_caterpillar_skewer` — 裹糖猪儿虫串
- `kaleidoscope_cookery:candied_chorus_fruit_skewer` — 裹糖紫颂果串
- `kaleidoscope_cookery:candied_glow_berry_skewer` — 裹糖发光浆果串
- `kaleidoscope_cookery:candied_potato` — 拔丝土豆
- `kaleidoscope_cookery:candied_sweet_berry_skewer` — 裹糖甜浆果串
- `kaleidoscope_cookery:caterpillar_skewer` — 猪儿虫串
- `kaleidoscope_cookery:chicken_and_mushroom_stew` — 小鸡炖蘑菇
- `kaleidoscope_cookery:chorus_fried_egg` — 荷包紫颂烧
- `kaleidoscope_cookery:chorus_fruit_skewer` — 紫颂果串
- `kaleidoscope_cookery:cold_roasted_meat` — 冷肉炙
- `kaleidoscope_cookery:cold_style_sashimi` — 寒带风味刺身
- `kaleidoscope_cookery:cooked_cut_small_meats` — 熟切制小肉
- `kaleidoscope_cookery:cooked_meatball` — 熟丸子
- `kaleidoscope_cookery:cooked_rice` — 米饭
- `kaleidoscope_cookery:crimson_fungus_pot_soup` — 绯红菌瓦罐汤
- `kaleidoscope_cookery:crystal_lamb_chop` — 水晶羊排
- `kaleidoscope_cookery:dark_cuisine` — 黑暗料理
- `kaleidoscope_cookery:desert_style_sashimi` — 沙漠风味刺身
- `kaleidoscope_cookery:dongpo_pork` — 东坡肉
- `kaleidoscope_cookery:donkey_burger` — 驴肉火烧
- `kaleidoscope_cookery:dough_drop_soup` — 疙瘩汤
- `kaleidoscope_cookery:dumpling` — 饺子
- `kaleidoscope_cookery:egg_fried_rice` — 蛋炒饭
- `kaleidoscope_cookery:end_style_sashimi` — 末地风味刺身
- `kaleidoscope_cookery:fearsome_thick_soup` — 恐惧浓汤
- `kaleidoscope_cookery:fish_flavored_shredded_pork` — 鱼香肉丝
- `kaleidoscope_cookery:fish_flavored_shredded_pork_rice_bowl` — 鱼香肉丝盖饭
- `kaleidoscope_cookery:fondant_pie` — 翻糖派
- `kaleidoscope_cookery:fondant_spider_eye` — 翻糖蛛眼
- `kaleidoscope_cookery:four_joy_meatball_soup` — 四喜丸子汤
- `kaleidoscope_cookery:fried_caterpillar` — 油炸猪儿虫
- `kaleidoscope_cookery:fried_spring_roll` — 炸春卷
- `kaleidoscope_cookery:frost_lamb_chop` — 凛冬羊排
- `kaleidoscope_cookery:glow_berry_skewer` — 发光浆果串
- `kaleidoscope_cookery:golden_salad` — 黄金沙拉
- `kaleidoscope_cookery:hot_dry_noodles` — 热干面
- `kaleidoscope_cookery:hui_noodle` — 羊肉烩面
- `kaleidoscope_cookery:laba_congee` — 腊八粥
- `kaleidoscope_cookery:lamb_and_radish_soup` — 萝卜羊肉汤
- `kaleidoscope_cookery:mantou` — 馒头
- `kaleidoscope_cookery:meat_pie` — 馅饼
- `kaleidoscope_cookery:nether_style_sashimi` — 下界风味刺身
- `kaleidoscope_cookery:numbing_spicy_chicken` — 椒麻鸡
- `kaleidoscope_cookery:oil_splashed_fish` — 油泼鱼
- `kaleidoscope_cookery:pan_seared_knight_steak` — 香煎骑士牛排
- `kaleidoscope_cookery:pork_bone_soup` — 大骨汤
- `kaleidoscope_cookery:pufferfish_soup` — 河豚汤
- `kaleidoscope_cookery:qingtuan` — 青团
- `kaleidoscope_cookery:raw_cut_small_meats` — 生切制小肉
- `kaleidoscope_cookery:raw_meatball` — 生丸子
- `kaleidoscope_cookery:red_mushroom_pot_soup` — 红蘑菇瓦罐汤
- `kaleidoscope_cookery:samsa` — 烤包子
- `kaleidoscope_cookery:scramble_egg_with_tomatoes` — 番茄炒蛋
- `kaleidoscope_cookery:scramble_egg_with_tomatoes_rice_bowl` — 番茄炒蛋盖饭
- `kaleidoscope_cookery:seafood_miso_soup` — 海鲜味噌汤
- `kaleidoscope_cookery:shengjian_mantou` — 水煎包
- `kaleidoscope_cookery:slime_ball_meal` — 黏液饭
- `kaleidoscope_cookery:spicy_blood_stew` — 毛血旺
- `kaleidoscope_cookery:spicy_chicken` — 辣子鸡
- `kaleidoscope_cookery:spicy_rabbit_head` — 麻辣兔头
- `kaleidoscope_cookery:stargazy_pie` — 仰望星空派
- `kaleidoscope_cookery:sticky_candy` — 牛皮糖
- `kaleidoscope_cookery:sticky_rice_cake` — 糍粑
- `kaleidoscope_cookery:stir_fried_pork_with_peppers` — 青椒炒肉
- `kaleidoscope_cookery:stir_fried_pork_with_peppers_rice_bowl` — 青椒炒肉盖饭
- `kaleidoscope_cookery:stuffed_tiger_skin_pepper` — 虎皮青椒酿肉
- `kaleidoscope_cookery:suspicious_stir_fry` — 谜之炒菜
- `kaleidoscope_cookery:sweet_and_sour_ender_pearls` — 珍珠咕噜肉
- `kaleidoscope_cookery:sweet_and_sour_pork` — 糖醋里脊
- `kaleidoscope_cookery:sweet_and_sour_pork_rice_bowl` — 糖醋里脊盖饭
- `kaleidoscope_cookery:sweet_berry_skewer` — 甜浆果串
- `kaleidoscope_cookery:tea_egg` — 茶叶蛋
- `kaleidoscope_cookery:tundra_style_sashimi` — 苔原风味刺身
- `kaleidoscope_cookery:udon_noodle` — 乌冬面
- `kaleidoscope_cookery:warped_fungus_pot_soup` — 诡异菌瓦罐汤
- `kaleidoscope_cookery:wild_mushroom_rabbit_soup` — 野菌兔肉汤
- `kaleidoscope_cookery:zongzi` — 熟粽子

### Crockpot 1.1.1（65 项）

- `crockpot:asparagus_soup` — 芦笋汤
- `crockpot:avaj` — Avaj
- `crockpot:bacon_eggs` — 培根煎蛋
- `crockpot:bone_soup` — 骨头汤
- `crockpot:bone_stew` — 炖肉汤
- `crockpot:breakfast_skillet` — 早餐锅
- `crockpot:bunny_stew` — 炖兔子
- `crockpot:california_roll` — 加州卷
- `crockpot:candy` — 糖果
- `crockpot:ceviche` — 酸橘汁腌鱼
- `crockpot:cooked_egg` — 煎蛋
- `crockpot:cooked_eggplant` — 红烧茄子
- `crockpot:cooked_frog_legs` — 熟蛙腿
- `crockpot:cooked_hoglin_nose` — 炭烤鼻孔
- `crockpot:fish_sticks` — 炸鱼条
- `crockpot:fish_tacos` — 鱼塔可
- `crockpot:flower_salad` — 花沙拉
- `crockpot:frog_legs` — 蛙腿
- `crockpot:froggle_bunwich` — 蛙腿三明治
- `crockpot:fruit_medley` — 水果圣代
- `crockpot:gazpacho` — 芦笋冷汤
- `crockpot:glow_berry_mousse` — 发光浆果慕斯
- `crockpot:gummy_cake` — 软糖蛋糕
- `crockpot:hoglin_nose` — 裸露鼻孔
- `crockpot:honey_ham` — 蜜汁火腿
- `crockpot:honey_nuggets` — 蜜汁卤肉
- `crockpot:hot_chili` — 辣炖肉
- `crockpot:hot_cocoa` — 热可可
- `crockpot:ice_cream` — 冰淇淋
- `crockpot:iced_tea` — 冰茶
- `crockpot:jammy_preserves` — 果酱蜜饯
- `crockpot:kabobs` — 烤肉串
- `crockpot:mashed_potatoes` — 奶油土豆泥
- `crockpot:meat_balls` — 肉丸
- `crockpot:milk_bottle` — 牛奶瓶
- `crockpot:monster_lasagna` — 怪物千层饼
- `crockpot:monster_tartare` — 怪物鞑靼
- `crockpot:moqueca` — 海鲜杂烩
- `crockpot:mushy_cake` — 蘑菇蛋糕
- `crockpot:pepper_popper` — 爆炒填馅辣椒
- `crockpot:perogies` — 波兰水饺
- `crockpot:plain_omelette` — 普通煎蛋
- `crockpot:popcorn` — 爆米花
- `crockpot:potato_souffle` — 蓬松土豆蛋奶酥
- `crockpot:potato_tornado` — 花式回旋块茎
- `crockpot:pow_cake` — 粉末蛋糕
- `crockpot:pumpkin_cookie` — 南瓜曲奇
- `crockpot:ratatouille` — 蔬菜杂烩
- `crockpot:salmon_sushi` — 鲑鱼寿司
- `crockpot:salsa` — 莎莎酱
- `crockpot:scotch_egg` — 苏格兰海龟蛋
- `crockpot:seafood_gumbo` — 海鲜秋葵汤
- `crockpot:snake_bone_soup` — 蛇骨汤
- `crockpot:steamed_ham_sandwich` — 蒸火腿三明治
- `crockpot:stuffed_eggplant` — 酿茄子
- `crockpot:surf_n_turf` — 海鲜牛排
- `crockpot:syrup` — 糖浆
- `crockpot:taffy` — 太妃糖
- `crockpot:tea` — 茶
- `crockpot:tropical_bouillabaisse` — 热带鱼汤
- `crockpot:turkey_dinner` — 火鸡正餐
- `crockpot:veg_stinger` — 蔬菜鸡尾酒
- `crockpot:volt_goat_jelly` — 伏特羊肉冻
- `crockpot:watermelon_icle` — 西瓜冰棍
- `crockpot:wet_goop` — 潮湿黏糊

## 解读

- Crockpot 的 62 份炖锅料理通过 `CrockPotCookingRecipe.assemble` 按四格实际投入的食材动态合并；其作物通过 `forge:`/`c:` 标签接入：玉米(灵巧1+学习1)、茄子(体质1+学习1)、大蒜(力量1+学习1)、芦笋(感知1+学习1)、洋葱(力量1+学习1)、番茄(学习3)、辣椒(魔力1+学习1)。
- 农夫乐事/森罗物语中大量条目是菜肴、汤汁、点心、饮料及加工半成品；多数能通过已适配的锅、砧板、蒸笼、合成等方式得到动态快照，因此没有为每道菜单独写死数值。
- 生粽子、生竹筒饭、裹馅面食等非食用中间产物通过 `food_carriers` 保存动态快照；可放置食物还通过持久化位置表保存并按份/按口继承。
- 本轮新增：糖类现包含蜂蜜瓶（魔力3）；骨头为体质2；`#minecraft:flowers` 等全部花为感知1；Crockpot 作物为新规则，其附加词条均不高于 Lv1。
- 默认配置中的既有食物规则可经教程书“模组设置 → 编辑食材词条”直接修改：可搜索物品或标签，修改后写回 `foods.toml` 并热重载。
