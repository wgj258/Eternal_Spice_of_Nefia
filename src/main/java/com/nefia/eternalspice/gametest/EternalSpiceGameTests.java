package com.nefia.eternalspice.gametest;

import com.nefia.eternalspice.EternalSpiceOfNefia;
import com.nefia.eternalspice.config.FoodRule;
import com.nefia.eternalspice.network.Network;
import com.nefia.eternalspice.config.RuleManager;
import com.nefia.eternalspice.config.RuleLoader;
import com.nefia.eternalspice.config.Rules;
import com.nefia.eternalspice.core.FoodData;
import com.nefia.eternalspice.core.ElinDescriptions;
import com.nefia.eternalspice.core.Nutrient;
import com.nefia.eternalspice.core.EnchantmentBonusContext;
import com.nefia.eternalspice.player.ActionBarHints;
import com.nefia.eternalspice.player.PlayerNutrition;
import com.nefia.eternalspice.player.GourmetProgress;
import com.nefia.eternalspice.placed.PlacedFoodData;
import com.nefia.eternalspice.recipe.FoodStacks;
import com.nefia.eternalspice.registry.ModComponents;
import com.nefia.eternalspice.registry.ModEffects;
import com.nefia.eternalspice.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@GameTestHolder(EternalSpiceOfNefia.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EternalSpiceGameTests {
    private EternalSpiceGameTests() {
    }

    @GameTest(template = "simple")
    public static void defaultsAndTagUnions(GameTestHelper helper) {
        EternalSpiceOfNefia.LOGGER.info("GameTest start: defaultsAndTagUnions");
        Rules rules = RuleManager.current();
        helper.assertTrue(rules.foodLevelCap == 15, "default food nature cap should be 15");
        helper.assertTrue(rules.levelValues.length == rules.foodLevelCap + 1,
                "formula should generate a V value for every level up to the cap");
        helper.assertTrue(Math.abs(rules.levelValue(9) - 2122.15D) < 1.0E-6D
                        && Math.abs(rules.levelValue(15) - 6265.87D) < 1.0E-6D,
                "default formula generates V9 and V15 automatically");
        helper.assertTrue(rules.foodRules.size() == 48, "expected 48 default food rules, got " + rules.foodRules.size());

        FoodData carrot = rules.fixedFor(new ItemStack(Items.CARROT));
        helper.assertTrue(carrot.get(Nutrient.LEARNING) == 1, "carrot should get Learning 1 from vegetable");
        helper.assertTrue(carrot.get(Nutrient.PERCEPTION) == 1, "carrot should get Perception 1 after the crop balance pass");
        helper.assertTrue(carrot.get(Nutrient.STRENGTH) == 0, "carrot should not gain unrelated attributes");

        FoodData goldenCarrot = rules.fixedFor(new ItemStack(Items.GOLDEN_CARROT));
        helper.assertTrue(goldenCarrot.get(Nutrient.PERCEPTION) == 1, "golden carrot follows carrot Perception 1");
        helper.assertTrue(goldenCarrot.get(Nutrient.LEARNING) == 1, "golden carrot keeps vegetable Learning 1");

        FoodData redMushroom = rules.fixedFor(new ItemStack(Items.RED_MUSHROOM));
        helper.assertTrue(redMushroom.get(Nutrient.MAGIC) == 1, "red mushroom is a mushroom: Magic 1");
        helper.assertTrue(redMushroom.get(Nutrient.DEXTERITY) == 3, "red mushroom gets Dexterity 3");

        FoodData apple = rules.fixedFor(new ItemStack(Items.APPLE));
        helper.assertTrue(apple.get(Nutrient.MAGIC) == 1, "apple Magic 1 after the crop balance pass");
        helper.assertTrue(apple.get(Nutrient.CHARISMA) == 1, "apple is also a fruit: Charisma 1");

        FoodData sweetBerries = rules.fixedFor(new ItemStack(Items.SWEET_BERRIES));
        helper.assertTrue(sweetBerries.get(Nutrient.MAGIC) == 1, "sweet berries Magic 1 after the crop balance pass");
        helper.assertTrue(sweetBerries.get(Nutrient.CHARISMA) == 1, "berries are fruit: Charisma 1");

        FoodData milk = rules.fixedFor(new ItemStack(Items.MILK_BUCKET));
        helper.assertTrue(milk.get(Nutrient.WILLPOWER) == 0, "milk has no Willpower");
        for (Nutrient nutrient : Nutrient.ALL) {
            if (nutrient != Nutrient.WILLPOWER) {
                helper.assertTrue(milk.get(nutrient) == 1, "milk should have Lv1 " + nutrient.id());
            }
        }
        helper.assertTrue(rules.fixedFor(new ItemStack(Items.SUGAR)).get(Nutrient.MAGIC) == 3,
                "sugar is a Magic 3 ingredient");
        helper.assertTrue(rules.fixedFor(new ItemStack(Items.HONEY_BOTTLE)).get(Nutrient.MAGIC) == 3,
                "honey bottle belongs to the sugar ingredient class and contributes Magic 3");
        helper.assertTrue(rules.fixedFor(new ItemStack(Items.BONE)).get(Nutrient.CONSTITUTION) == 2,
                "bone is a Constitution 2 ingredient");
        helper.assertTrue(rules.fixedFor(new ItemStack(Items.POPPY)).get(Nutrient.PERCEPTION) == 1,
                "all flowers provide Perception 1");
        helper.assertTrue(rules.fixedFor(new ItemStack(Items.SLIME_BALL)).get(Nutrient.CHARISMA) == 3,
                "slime ball is a Charisma 3 ingredient");
        FoodData rotten = rules.fixedFor(new ItemStack(Items.ROTTEN_FLESH));
        helper.assertTrue(rotten.get(Nutrient.DEXTERITY) == -2
                        && rotten.get(Nutrient.PERCEPTION) == -2
                        && rotten.get(Nutrient.MAGIC) == -2
                        && rotten.get(Nutrient.WILLPOWER) == 4,
                "rotten flesh has Dexterity -2, Perception -2, Magic -2, Willpower +4");
        FoodData spiderEye = rules.fixedFor(new ItemStack(Items.SPIDER_EYE));
        helper.assertTrue(spiderEye.get(Nutrient.MAGIC) == -2
                        && spiderEye.get(Nutrient.LEARNING) == -2
                        && spiderEye.get(Nutrient.DEXTERITY) == -2
                        && spiderEye.get(Nutrient.PERCEPTION) == 4,
                "spider eye has Magic -2, Learning -2, Dexterity -2, Perception +4");
        helper.succeed();
    }

    @GameTest(template = "simple")
    public static void formulaAndInteractiveSettingsRoundTrip(GameTestHelper helper) {
        EternalSpiceOfNefia.LOGGER.info("GameTest start: formulaAndInteractiveSettingsRoundTrip");
        Rules generated = RuleLoader.parseToml(new StringReader("""
                [general]
                food_level_cap = 20
                min_food_inputs = 2
                [food_values]
                base = 110.0
                growth = 1.1
                round_digits = 2
                """));
        helper.assertTrue(generated.foodLevelCap == 20 && generated.levelValues.length == 21,
                "raising the cap automatically generates V(0..20) without a hand-written table");
        helper.assertTrue(Math.abs(generated.levelValue(20) - 13455.0D) < 1.0E-6D,
                "V(20) is generated from base*n*growth^(n-1)");

        Path base = null;
        try {
            base = Path.of("nefia-settings-roundtrip-" + System.nanoTime());
            Path configDir = base.resolve(RuleLoader.CONFIG_DIR_NAME);
            Rules initial = RuleLoader.loadOrCreate(configDir);
            helper.assertTrue(initial.foodLevelCap == 15, "fresh folder starts at Lv15");
            RuleLoader.updateInteractiveSettings(configDir, 20, false, true, false);
            Rules changed = RuleLoader.loadOrCreate(configDir);
            helper.assertTrue(changed.foodLevelCap == 20 && changed.levelValues.length == 21
                            && Math.abs(changed.levelValue(20) - 13455.0D) < 1.0E-6D,
                    "host settings update persists cap20 and formula-generated values");
            helper.assertTrue(!changed.elinDescription && changed.showIntuitiveDescription && !changed.gourmetSystem,
                    "interactive bool settings survive a reload");
            String settings = Files.readString(configDir.resolve(RuleLoader.SETTINGS_FILE), StandardCharsets.UTF_8);
            helper.assertTrue(settings.contains("food_level_cap = 20") && settings.contains("elin_description = false")
                            && settings.contains("show_intuitive_description = true")
                            && settings.contains("gourmet_system = false"),
                    "settings.toml was updated in place");

            // Editing a default tag rule must affect the next reload and zeroed attributes must stay zero.
            int[] eggLevels = new int[Nutrient.COUNT];
            eggLevels[Nutrient.STRENGTH.ordinal()] = 1;
            RuleLoader.updateFoodRuleLevels(configDir, "TAG", "eternal_spice_of_nefia:foods/egg", eggLevels, false);
            Rules editedEgg = RuleLoader.loadOrCreate(configDir);
            FoodData egg = editedEgg.fixedFor(new ItemStack(Items.EGG));
            helper.assertTrue(egg.get(Nutrient.STRENGTH) == 1 && egg.get(Nutrient.CONSTITUTION) == 0
                            && egg.get(Nutrient.LEARNING) == 0,
                    "editing the default egg rule replaces its full trait set, including zeroed attributes");
            String foodsText = Files.readString(configDir.resolve(RuleLoader.FOODS_FILE), StandardCharsets.UTF_8);
            helper.assertTrue(foodsText.startsWith("# ---------------------------------------------------------------------------")
                            && foodsText.contains("# 默认食材词条表"),
                    "in-place rule edit preserves the comments at the top of foods.toml");

            int[] appleLevels = new int[Nutrient.COUNT];
            appleLevels[Nutrient.MAGIC.ordinal()] = 2;
            appleLevels[Nutrient.CHARISMA.ordinal()] = 1;
            RuleLoader.updateFoodRuleLevels(configDir, "ITEM", "minecraft:apple", appleLevels, true);
            Rules withApple = RuleLoader.loadOrCreate(configDir);
            FoodData apple = withApple.fixedFor(new ItemStack(Items.APPLE));
            helper.assertTrue(withApple.foodRules.size() == 49
                            && apple.get(Nutrient.MAGIC) == 2 && apple.get(Nutrient.CHARISMA) == 1,
                    "new item rule is appended to foods.toml and wins for the edited item only");

            // Existing schema5 config folders must receive the newly added default rules too.
            Path oldFolder = base.resolve("old-schema5-folder");
            Files.createDirectories(oldFolder);
            Files.writeString(oldFolder.resolve(RuleLoader.SETTINGS_FILE), """
                    schema = 5
                    [general]
                    food_level_cap = 15
                    min_food_inputs = 2
                    """, StandardCharsets.UTF_8);
            Files.writeString(oldFolder.resolve(RuleLoader.FOODS_FILE), """
                    [[foods]]
                    tag = 'eternal_spice_of_nefia:foods/egg'
                    levels = { strength = 2, constitution = 2, learning = 1 }
                    """, StandardCharsets.UTF_8);
            Rules folderMigrated = RuleLoader.loadOrCreate(oldFolder);
            helper.assertTrue(folderMigrated.foodRules.size() == 48
                            && folderMigrated.fixedFor(new ItemStack(Items.BONE)).get(Nutrient.CONSTITUTION) == 2
                            && folderMigrated.fixedFor(new ItemStack(Items.POPPY)).get(Nutrient.PERCEPTION) == 1,
                    "schema5 folder migration appends new bone/flower/Crockpot defaults");
            String migratedSettings = Files.readString(oldFolder.resolve(RuleLoader.SETTINGS_FILE),
                    StandardCharsets.UTF_8);
            helper.assertTrue(migratedSettings.contains("schema = 6")
                            && Files.isRegularFile(oldFolder.resolve(RuleLoader.SETTINGS_FILE + ".v5.bak"))
                            && Files.isRegularFile(oldFolder.resolve(RuleLoader.FOODS_FILE + ".v5.bak")),
                    "folder migration bumps schema and keeps v5 backups of settings/foods");
        } catch (IOException error) {
            throw new AssertionError("settings round-trip test could not use its temporary folder", error);
        } finally {
            deleteRecursively(base);
        }
        helper.succeed();
    }

    @GameTest(template = "simple")
    public static void samePriorityRulesTakeHighestPerNutrient(GameTestHelper helper) {
        EternalSpiceOfNefia.LOGGER.info("GameTest start: samePriorityRulesTakeHighestPerNutrient");
        Rules base = RuleManager.current();
        ResourceLocation apple = ResourceLocation.withDefaultNamespace("apple");
        List<FoodRule> rules = List.of(
                FoodRule.item(apple, 0, FoodData.builder().set(Nutrient.STRENGTH, 1)
                        .set(Nutrient.DEXTERITY, 2).build()),
                FoodRule.item(apple, 0, FoodData.builder().set(Nutrient.STRENGTH, 3).build())
        );
        Rules synthetic = new Rules(base.foodLevelCap, base.minFoodInputs, base.levelValues,
                base.efficiencyThresholds, base.efficiencyFactors, base.growth, rules, List.of());
        FoodData result = synthetic.fixedFor(new ItemStack(Items.APPLE));
        helper.assertTrue(result.get(Nutrient.STRENGTH) == 3, "same nutrient takes max (3), not sum (4)");
        helper.assertTrue(result.get(Nutrient.DEXTERITY) == 2, "other nutrients from other matching rules coexist");
        helper.succeed();
    }

    @GameTest(template = "simple")
    public static void dynamicSnapshotsSumAndCap(GameTestHelper helper) {
        EternalSpiceOfNefia.LOGGER.info("GameTest start: dynamicSnapshotsSumAndCap");
        ItemStack single = new ItemStack(Items.BAKED_POTATO);
        FoodStacks.stampFromSlots(single, List.of(new ItemStack(Items.CARROT)));
        FoodData one = ModComponents.get(single);
        helper.assertTrue(!one.isEmpty(), "single-input cooked dish should carry a snapshot");
        helper.assertTrue(one.get(Nutrient.PERCEPTION) == 1, "single carrot keeps Perception 1");
        helper.assertTrue(one.get(Nutrient.LEARNING) == 1, "single carrot keeps Learning 1");

        ItemStack mixed = new ItemStack(Items.BAKED_POTATO);
        FoodStacks.stampFromSlots(mixed, List.of(new ItemStack(Items.CARROT), new ItemStack(Items.BEEF)));
        FoodData both = ModComponents.get(mixed);
        helper.assertTrue(!both.isEmpty(), "mixed dish should carry a snapshot");
        helper.assertTrue(both.get(Nutrient.STRENGTH) == 3, "beef contributes Strength 3");
        helper.assertTrue(both.get(Nutrient.CONSTITUTION) == 2, "beef contributes Constitution 2");
        helper.assertTrue(both.get(Nutrient.PERCEPTION) == 1, "carrot contributes Perception 1");
        helper.assertTrue(both.get(Nutrient.LEARNING) == 1, "carrot contributes Learning 1");

        ItemStack capped = new ItemStack(Items.BAKED_POTATO);
        FoodStacks.stampFromSlots(capped, Collections.nCopies(6, new ItemStack(Items.COCOA_BEANS)));
        FoodData capData = ModComponents.get(capped);
        helper.assertTrue(capData.get(Nutrient.MAGIC) == 15, "six cocoa beans would be Magic 18, capped to the new Lv15 cap");

        ItemStack fruitDish = new ItemStack(Items.BAKED_POTATO);
        FoodStacks.stampFromSlots(fruitDish, Collections.nCopies(5, new ItemStack(Items.APPLE)));
        FoodData fruitData = ModComponents.get(fruitDish);
        helper.assertTrue(fruitData.get(Nutrient.MAGIC) == 5 && fruitData.get(Nutrient.CHARISMA) == 5,
                "different nutrients still sum independently; five nerfed apples give Magic 5 + Charisma 5");

        ItemStack copy = new ItemStack(Items.BAKED_POTATO);
        FoodStacks.stampFromSlots(copy, List.of(new ItemStack(Items.CARROT), new ItemStack(Items.BEEF)));
        helper.assertTrue(ItemStack.isSameItemSameTags(mixed, copy), "identical dish snapshots must stack");

        ItemStack fixedOutput = new ItemStack(Items.CARROT);
        FoodStacks.stampFromSlots(fixedOutput, Collections.nCopies(5, new ItemStack(Items.APPLE)));
        helper.assertFalse(ModComponents.has(fixedOutput), "registered ingredients never get dynamic data");

        ItemStack nonFood = new ItemStack(Items.SUGAR);
        FoodStacks.stampFromSlots(nonFood, List.of(new ItemStack(Items.SUGAR_CANE)));
        helper.assertFalse(ModComponents.has(nonFood), "non-food outputs never inherit food data");

        ItemStack negativeSingle = new ItemStack(Items.BAKED_POTATO);
        FoodStacks.stampFromSlots(negativeSingle, List.of(new ItemStack(Items.ROTTEN_FLESH)));
        FoodData negative = ModComponents.get(negativeSingle);
        helper.assertTrue(!negative.isEmpty() && negative.get(Nutrient.DEXTERITY) == -2
                        && negative.get(Nutrient.WILLPOWER) == 4,
                "a single valid negative-data ingredient keeps its negative and positive values");

        ItemStack negativeSum = new ItemStack(Items.BAKED_POTATO);
        FoodStacks.stampFromSlots(negativeSum,
                List.of(new ItemStack(Items.ROTTEN_FLESH), new ItemStack(Items.SPIDER_EYE)));
        FoodData sum = ModComponents.get(negativeSum);
        helper.assertTrue(sum.get(Nutrient.DEXTERITY) == -4 && sum.get(Nutrient.MAGIC) == -4
                        && sum.get(Nutrient.PERCEPTION) == 2 && sum.get(Nutrient.WILLPOWER) == 4
                        && sum.get(Nutrient.LEARNING) == -2,
                "dynamic processing sums signed levels independently per nutrient");

        ItemStack sugarDish = new ItemStack(Items.BAKED_POTATO);
        FoodStacks.stampFromSlots(sugarDish, List.of(new ItemStack(Items.SUGAR), new ItemStack(Items.CARROT)));
        FoodData sugarData = ModComponents.get(sugarDish);
        helper.assertTrue(sugarData.get(Nutrient.MAGIC) == 3 && sugarData.get(Nutrient.PERCEPTION) == 1
                        && sugarData.get(Nutrient.LEARNING) == 1,
                "sugar contributes Magic 3 as a dish ingredient");
        helper.succeed();
    }

    @GameTest(template = "simple")
    public static void roundingAndEfficiencyTable(GameTestHelper helper) {
        EternalSpiceOfNefia.LOGGER.info("GameTest start: roundingAndEfficiencyTable");
        Rules rules = RuleManager.current();
        helper.assertTrue(rules.efficiency(0) == 0.0D, "delta 0 gives nothing");
        helper.assertTrue(rules.efficiency(3) == 0.75D, "delta 3 uses 0.75");
        helper.assertTrue(rules.efficiency(8) == 1.25D, "delta 8 uses 1.25");
        helper.assertTrue(rules.efficiency(9) == 1.5D, "delta 9+ uses 1.5");
        helper.assertTrue(rules.foodPointsForLevel(2, 3) == 182, "242 * 0.75 = 181.5 -> 182");
        helper.assertTrue(rules.foodPointsForLevel(3, 3) == 299, "399.3 * 0.75 = 299.475 -> 299");
        helper.assertTrue(rules.foodPointsForLevel(2, 5) == 242, "delta 5-6 uses 1.0");
        helper.assertTrue(rules.foodPointsForLevel(2, 0) == 0, "delta 0 gives no points");
        helper.assertTrue(rules.foodPointsForLevel(-2, 5) == -242, "negative nature mirrors V(|n|)");
        helper.assertTrue(rules.foodPointsForLevel(-3, 3) == -299, "negative uses the same efficiency/rounding");
        helper.assertTrue(rules.foodPointsForLevel(-2, 0) == 0, "delta 0 cannot subtract points");

        // Datapack regex rule + network snapshot round-trip.
        Map<ResourceLocation, JsonElement> resources = Map.of(
                ResourceLocation.fromNamespaceAndPath("testpack", "data"),
                JsonParser.parseString("{\"foods\":[{\"regex\":\"^minecraft:baked_potato$\",\"levels\":{\"magic\":7}}]}"));
        RuleLoader.DataPackRules datapack = RuleLoader.parseDataPack(resources);
        helper.assertTrue(datapack.foods().size() == 1, "datapack JSON regex rule should parse");
        List<FoodRule> allRules = new ArrayList<>(rules.foodRules);
        allRules.addAll(datapack.foods());
        Rules merged = new Rules(rules.foodLevelCap, rules.minFoodInputs, rules.levelValues,
                rules.efficiencyThresholds, rules.efficiencyFactors, rules.growth, allRules, rules.blacklist);
        helper.assertTrue(merged.fixedFor(new ItemStack(Items.BAKED_POTATO)).get(Nutrient.MAGIC) == 7,
                "datapack regex rule should match the full item id");
        Rules roundTrip = RuleLoader.fromJson(RuleLoader.toJson(merged));
        helper.assertTrue(roundTrip.foodRules.size() == merged.foodRules.size(), "rule count survives sync JSON");
        helper.assertTrue(roundTrip.fixedFor(new ItemStack(Items.CARROT)).get(Nutrient.PERCEPTION) == 1,
                "round-tripped tag rules still work");
        helper.assertTrue(roundTrip.fixedFor(new ItemStack(Items.BAKED_POTATO)).get(Nutrient.MAGIC) == 7,
                "round-tripped regex rule still works");
        helper.assertTrue(roundTrip.fixedFor(new ItemStack(Items.ROTTEN_FLESH)).get(Nutrient.DEXTERITY) == -2,
                "negative levels survive the network-sync JSON round-trip");
        helper.assertTrue(roundTrip.fixedFor(new ItemStack(Items.SUGAR)).get(Nutrient.MAGIC) == 3,
                "non-food ingredient rules survive the network-sync JSON round-trip");
        helper.assertTrue(roundTrip.elinDescription && !roundTrip.showIntuitiveDescription && roundTrip.gourmetSystem,
                "display defaults survive the network-sync JSON round-trip");

        // schema 1 legacy file -> normalized legacy -> split folder, keeping backups.
        Path base = null;
        try {
            base = Path.of("nefia-legacy-v1-migration-" + System.nanoTime());
            Path legacy = base.resolve(RuleLoader.LEGACY_CONFIG_FILE_NAME);
            Path configDir = base.resolve(RuleLoader.CONFIG_DIR_NAME);
            Path v1Backup = legacy.resolveSibling(legacy.getFileName() + ".v1.bak");
            Files.createDirectories(base);
            Files.writeString(legacy, "schema = 1\n\n[[foods]]\n"
                    + "tag = 'eternal_spice_of_nefia:foods/vegetable'\nlevels = { learning = 1 }\n",
                    StandardCharsets.UTF_8);
            Rules migrated = RuleLoader.loadOrCreate(configDir);
            helper.assertTrue(migrated.foodRules.size() == 48, "migration should append the missing defaults");
            helper.assertTrue(migrated.fixedFor(new ItemStack(Items.ROTTEN_FLESH)).get(Nutrient.DEXTERITY) == -2,
                    "migration makes negative rules effective");
            helper.assertTrue(migrated.foodLevelCap == 15 && migrated.levelValues.length == 16,
                    "migrated config gets the new Lv15 default and formula-generated V values");
            helper.assertTrue(migrated.elinDescription && !migrated.showIntuitiveDescription && migrated.gourmetSystem,
                    "schema1 migration keeps the default display settings");
            String settings = Files.readString(configDir.resolve(RuleLoader.SETTINGS_FILE), StandardCharsets.UTF_8);
            helper.assertTrue(settings.contains("schema = 6") && settings.contains("food_level_cap = 15")
                            && settings.contains("gourmet_system = true"),
                    "split settings.toml is the schema6 file with Lv15 and gourmet enabled");
            helper.assertTrue(Files.isRegularFile(v1Backup), "old schema1 migration backup is retained");
            helper.assertTrue(Files.isRegularFile(legacy.resolveSibling(legacy.getFileName() + ".v4.bak")),
                    "the pre-split schema4 file is backed up");
            helper.assertTrue(!Files.exists(legacy), "legacy single file is retired after the split");
            for (String name : RuleLoader.CONFIG_FILES) {
                helper.assertTrue(Files.isRegularFile(configDir.resolve(name)), "missing split file " + name);
            }
        } catch (IOException error) {
            throw new AssertionError("config migration test could not use its temporary folder", error);
        } finally {
            deleteRecursively(base);
        }
        helper.succeed();
    }

    @GameTest(template = "simple")
    public static void schema2CropMigrationOnlyChangesOldDefaults(GameTestHelper helper) {
        EternalSpiceOfNefia.LOGGER.info("GameTest start: schema2CropMigrationOnlyChangesOldDefaults");
        Path base = null;
        try {
            base = Path.of("nefia-schema2-migration-test-" + System.nanoTime());
            Path legacy = base.resolve(RuleLoader.LEGACY_CONFIG_FILE_NAME);
            Path configDir = base.resolve(RuleLoader.CONFIG_DIR_NAME);
            Path backup = legacy.resolveSibling(legacy.getFileName() + ".v2.bak");
            Files.createDirectories(base);
            Files.writeString(legacy, """
                    schema = 2

                    [[foods]]
                    tag = 'eternal_spice_of_nefia:foods/carrot'
                    levels = { perception = 2 }

                    [[foods]]
                    tag = 'eternal_spice_of_nefia:foods/potato'
                    levels = { willpower = 3 }

                    [[foods]]
                    tag = 'eternal_spice_of_nefia:foods/apple'
                    levels = { magic = 2 }
                    """, StandardCharsets.UTF_8);
            Rules migrated = RuleLoader.loadOrCreate(configDir);
            helper.assertTrue(migrated.foodRules.size() == 48, "schema2 migration appends the newly added defaults");
            helper.assertTrue(migrated.fixedFor(new ItemStack(Items.CARROT)).get(Nutrient.PERCEPTION) == 1,
                    "an untouched old default carrot Lv2 is lowered to Lv1");
            helper.assertTrue(migrated.fixedFor(new ItemStack(Items.APPLE)).get(Nutrient.MAGIC) == 1,
                    "an untouched old default apple Lv2 is lowered to Lv1");
            helper.assertTrue(migrated.fixedFor(new ItemStack(Items.POTATO)).get(Nutrient.WILLPOWER) == 3,
                    "a user-customised potato level is preserved");
            String settings = Files.readString(configDir.resolve(RuleLoader.SETTINGS_FILE), StandardCharsets.UTF_8);
            helper.assertTrue(settings.contains("schema = 6") && settings.contains("[display]"),
                    "schema2 config becomes the split schema6 settings file with display section");
            helper.assertTrue(migrated.foodLevelCap == 15 && migrated.levelValues.length == 16,
                    "schema2 migration gets formula-driven Lv15 defaults");
            helper.assertTrue(Files.isRegularFile(backup), "schema2 migration writes a v2 backup");
            helper.assertTrue(Files.isRegularFile(legacy.resolveSibling(legacy.getFileName() + ".v4.bak")),
                    "schema2 pre-split file is backed up as v4");
        } catch (IOException error) {
            throw new AssertionError("schema2 migration test could not use its temporary folder", error);
        } finally {
            deleteRecursively(base);
        }
        helper.succeed();
    }

    @GameTest(template = "simple")
    public static void eatingUsesActualHungerDelta(GameTestHelper helper) {
        EternalSpiceOfNefia.LOGGER.info("GameTest start: eatingUsesActualHungerDelta");
        Player player = helper.makeMockSurvivalPlayer();
        long[] before = new long[Nutrient.COUNT];
        before[Nutrient.STRENGTH.ordinal()] = 10000L;      // player Lv1, food level is still Lv3
        before[Nutrient.CONSTITUTION.ordinal()] = 10000L; // player Lv1, food level is Lv2
        player.getPersistentData().putLongArray(EternalSpiceOfNefia.MOD_ID, before);
        player.getFoodData().setFoodLevel(17);            // cooked beef restores 8, but only 3 until full
        ItemStack beef = new ItemStack(Items.COOKED_BEEF);
        FoodProperties properties = beef.getFoodProperties(player);
        helper.assertTrue(properties != null, "cooked beef must have vanilla food properties");
        player.eat(helper.getLevel(), beef);
        long[] after = PlayerNutrition.getPoints(player);
        helper.assertTrue(before[Nutrient.STRENGTH.ordinal()] + 299 == after[Nutrient.STRENGTH.ordinal()],
                "Lv3 strength x 0.75 = 299, got " + after[Nutrient.STRENGTH.ordinal()]);
        helper.assertTrue(before[Nutrient.CONSTITUTION.ordinal()] + 182 == after[Nutrient.CONSTITUTION.ordinal()],
                "Lv2 constitution x 0.75 = 182, got " + after[Nutrient.CONSTITUTION.ordinal()]);
        helper.assertTrue(after[Nutrient.PERCEPTION.ordinal()] == 0, "unrelated attributes gain nothing");
        helper.assertTrue(player.getFoodData().getFoodLevel() == 20, "the bite actually restored 3 hunger");
        helper.assertTrue(GourmetProgress.getCount(player) == 1, "Player.eat records the first distinct food");

        // A brand-new player (all nurture levels 0) must still gain full dish points.
        Player newcomer = helper.makeMockSurvivalPlayer();
        newcomer.getFoodData().setFoodLevel(14); // cooked beef restores 6 until full => efficiency 1.0
        newcomer.eat(helper.getLevel(), new ItemStack(Items.COOKED_BEEF));
        long[] newcomerPoints = PlayerNutrition.getPoints(newcomer);
        helper.assertTrue(newcomerPoints[Nutrient.STRENGTH.ordinal()] == 399,
                "Lv0 player should gain V(3)=399.3 -> 399 at efficiency 1.0");
        helper.assertTrue(newcomerPoints[Nutrient.CONSTITUTION.ordinal()] == 242,
                "Lv0 player should gain V(2)=242");
        helper.assertTrue(GourmetProgress.getCount(newcomer) == 1, "a new player's first eaten food is counted once");
        helper.succeed();
    }

    @GameTest(template = "simple")
    public static void guideRecipeAndElinDisplayTables(GameTestHelper helper) {
        EternalSpiceOfNefia.LOGGER.info("GameTest start: guideRecipeAndElinDisplayTables");
        CraftingMenu guideMenu = new CraftingMenu(0, helper.makeMockSurvivalPlayer().getInventory());
        TransientCraftingContainer bookThenBread = new TransientCraftingContainer(guideMenu, 2, 2);
        bookThenBread.setItem(0, new ItemStack(Items.BOOK));
        bookThenBread.setItem(1, new ItemStack(Items.BREAD));
        TransientCraftingContainer breadThenBook = new TransientCraftingContainer(guideMenu, 2, 2);
        breadThenBook.setItem(0, new ItemStack(Items.BREAD));
        breadThenBook.setItem(1, new ItemStack(Items.BOOK));
        var first = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, bookThenBread, helper.getLevel()).orElse(null);
        var second = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, breadThenBook, helper.getLevel()).orElse(null);
        helper.assertTrue(first != null && first.getId().equals(EternalSpiceOfNefia.id("eternal_spice")),
                "book + bread should match the shapeless guide recipe");
        helper.assertTrue(second != null && second.getId().equals(EternalSpiceOfNefia.id("eternal_spice")),
                "bread + book should match the same shapeless recipe");
        helper.assertTrue(first.getResultItem(helper.getLevel().registryAccess()).is(ModItems.ETERNAL_SPICE.get()),
                "the guide recipe should output the real guide item");
        helper.assertTrue(ElinDescriptions.forLevel(Nutrient.STRENGTH, 9).equals("丝般口感"),
                "Lv9 Strength uses the Lv7+ phrase 丝般口感");
        helper.assertTrue(ElinDescriptions.forLevel(Nutrient.STRENGTH, -1).equals("清淡"),
                "negative Strength uses its negative-tier phrase");
        helper.assertTrue(ElinDescriptions.forLevel(Nutrient.CONSTITUTION, 3).equals("浓")
                        && ElinDescriptions.forLevel(Nutrient.CONSTITUTION, 4).equals("非常浓")
                        && ElinDescriptions.forLevel(Nutrient.CONSTITUTION, 7).equals("超特浓缩"),
                "Constitution maps Lv3/Lv4/Lv7+ to the provided distinct phrases");
        helper.assertTrue(ElinDescriptions.forLevel(Nutrient.LEARNING, 0).isEmpty(),
                "zero-level traits have no phrase");
        helper.succeed();
    }

    @GameTest(template = "simple")
    public static void gourmetCountsDistinctFoodsAndUnlocksTiers(GameTestHelper helper) {
        EternalSpiceOfNefia.LOGGER.info("GameTest start: gourmetCountsDistinctFoodsAndUnlocksTiers");
        Player player = helper.makeMockSurvivalPlayer();
        helper.assertTrue(GourmetProgress.getCount(player) == 0, "a new player has tasted zero foods");
        helper.assertTrue(GourmetProgress.visibleTraits(0) == 0
                        && GourmetProgress.rankKey(0).endsWith(".nobody"),
                "zero foods is the nameless tier with no visible traits");
        helper.assertTrue(GourmetProgress.recordEaten(player, new ItemStack(Items.APPLE)) == 1,
                "the first distinct food is counted");
        helper.assertTrue(GourmetProgress.recordEaten(player, new ItemStack(Items.APPLE)) == 1,
                "eating the same item ID again does not count a new food");
        int count = 1;
        for (Item item : List.of(Items.BREAD, Items.CARROT, Items.POTATO, Items.BAKED_POTATO,
                Items.COOKED_BEEF, Items.COOKED_PORKCHOP, Items.COOKED_CHICKEN, Items.COOKED_COD,
                Items.ROTTEN_FLESH, Items.COOKED_SALMON, Items.GOLDEN_APPLE, Items.SWEET_BERRIES,
                Items.MELON_SLICE, Items.COOKIE)) {
            count = GourmetProgress.recordEaten(player, new ItemStack(item));
            if (count == 5) {
                helper.assertTrue(GourmetProgress.visibleTraits(count) == 2
                                && GourmetProgress.rankKey(count).endsWith(".cook"),
                        "five distinct foods unlock two traits and the Cook title");
            } else if (count == 10) {
                helper.assertTrue(GourmetProgress.visibleTraits(count) == 3
                                && GourmetProgress.rankKey(count).endsWith(".gourmet"),
                        "ten distinct foods unlock three traits and the Gourmet title");
            }
        }
        helper.assertTrue(count == 15, "all fifteen distinct foods should be recorded");
        helper.assertTrue(GourmetProgress.visibleTraits(15) == Nutrient.COUNT
                        && GourmetProgress.intuitiveAtHunter(15)
                        && GourmetProgress.rankKey(15).endsWith(".hunter"),
                "fifteen foods unlock every trait, the intuitive overlay and the Gourmet Hunter title");
        helper.assertTrue(GourmetProgress.nextThreshold(10) == 15 && GourmetProgress.nextThreshold(15) == -1,
                "the guide-facing next threshold reaches its final stage at fifteen");

        // Cheat-command helpers and command-tree registration.
        Player cheatPlayer = helper.makeMockSurvivalPlayer();
        PlayerNutrition.setLevel(cheatPlayer, Nutrient.PERCEPTION, 7);
        helper.assertTrue(PlayerNutrition.getLevel(cheatPlayer, Nutrient.PERCEPTION) == 7,
                "setLevel sets the exact natural level for testing");
        PlayerNutrition.addLevel(cheatPlayer, Nutrient.PERCEPTION, -2);
        helper.assertTrue(PlayerNutrition.getLevel(cheatPlayer, Nutrient.PERCEPTION) == 5,
                "addLevel adjusts from the current level");
        PlayerNutrition.setLevel(cheatPlayer, Nutrient.PERCEPTION, 1000);
        helper.assertTrue(PlayerNutrition.getLevel(cheatPlayer, Nutrient.PERCEPTION) == 20,
                "cheat level is clamped to the configured player attribute maximum");
        GourmetProgress.setCount(cheatPlayer, 10);
        helper.assertTrue(GourmetProgress.getCount(cheatPlayer) == 10
                        && GourmetProgress.visibleTraits(10) == 3,
                "setCount sets the exact gourmet progress count");
        GourmetProgress.setCount(cheatPlayer, 0);
        helper.assertTrue(GourmetProgress.getCount(cheatPlayer) == 0, "gourmet count can be reset to zero");
        var spiceCommand = helper.getLevel().getServer().getCommands().getDispatcher().getRoot().getChild("spice");
        helper.assertTrue(spiceCommand != null && spiceCommand.getChild("attribute") != null
                        && spiceCommand.getChild("attribute").getChild("targets") != null
                        && spiceCommand.getChild("gourmet") != null,
                "attribute and gourmet cheat command branches are registered");
        helper.succeed();
    }

    @GameTest(template = "simple", timeoutTicks = 200)
    public static void craftingPreviewHasDataAndShiftCraftingStacks(GameTestHelper helper) {
        EternalSpiceOfNefia.LOGGER.info("GameTest start: craftingPreviewHasDataAndShiftCraftingStacks");
        // CraftingMenu casts the player to ServerPlayer when it broadcasts slot updates, so the
        // test needs a server player. Forge's FakePlayer overrides send() and owns a dummy
        // connection, which is exactly the no-network server player this test needs.
        Player player = FakePlayerFactory.getMinecraft(helper.getLevel());
        CraftingMenu menu = new CraftingMenu(0, player.getInventory(),
                ContainerLevelAccess.create(player.level(), player.blockPosition()));
        menu.getSlot(1).setByPlayer(new ItemStack(Items.WHEAT, 5));
        menu.getSlot(2).setByPlayer(new ItemStack(Items.COCOA_BEANS, 5));
        menu.getSlot(3).setByPlayer(new ItemStack(Items.WHEAT, 5));
        var gridContainer = menu.getSlot(1).container;
        menu.slotsChanged(gridContainer);

        ItemStack preview = menu.getSlot(0).getItem();
        helper.assertTrue(preview.is(Items.COOKIE), "cookie recipe should match in the 3x3 grid");
        FoodData previewData = ModComponents.get(preview);
        helper.assertTrue(!previewData.isEmpty(), "crafting result preview must already carry food data");
        helper.assertTrue(previewData.get(Nutrient.MAGIC) == 3 && previewData.get(Nutrient.CONSTITUTION) == 2,
                "wheat + cocoa beans + wheat preview should be Magic 3 + Constitution 2");

        // Simulate two shift-clicks in a row. The preview must already match the moved result,
        // so the second cookie merges into the first stack instead of being pushed to a new slot.
        for (int i = 0; i < 2; i++) {
            menu.quickMoveStack(player, 0);
            menu.slotsChanged(gridContainer);
        }

        int cookies = 0;
        int cookieStacks = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.is(Items.COOKIE)) continue;
            cookies += stack.getCount();
            cookieStacks++;
            FoodData data = ModComponents.get(stack);
            helper.assertTrue(!data.isEmpty(), "shift-crafted cookie in inventory must keep its food data");
            helper.assertTrue(data.get(Nutrient.MAGIC) == previewData.get(Nutrient.MAGIC)
                            && data.get(Nutrient.CONSTITUTION) == previewData.get(Nutrient.CONSTITUTION),
                    "shift-crafted cookie data must match the preview");
        }
        helper.assertTrue(cookies == 16, "two shift-clicks should produce 16 cookies (8 each), got " + cookies);
        helper.assertTrue(cookieStacks == 1, "the two identical cookies should merge into one stack");
        helper.succeed();
    }

    @GameTest(template = "simple", timeoutTicks = 200)
    public static void negativeFoodsLowerLevelsAndAnorexiaBlocksGains(GameTestHelper helper) {
        EternalSpiceOfNefia.LOGGER.info("GameTest start: negativeFoodsLowerLevelsAndAnorexiaBlocksGains");
        helper.assertTrue(ActionBarHints.hungerBand(14) == 0, "food 14 is not below the first hint threshold");
        helper.assertTrue(ActionBarHints.hungerBand(13) == 1 && ActionBarHints.hungerBand(12) == 1,
                "food 12-13 shows the first band");
        helper.assertTrue(ActionBarHints.hungerBand(11) == 2 && ActionBarHints.hungerBand(6) == 2,
                "food 6-11 shows the second band");
        helper.assertTrue(ActionBarHints.hungerBand(5) == 3 && ActionBarHints.hungerBand(0) == 3,
                "food 0-5 shows the third band");
        helper.assertTrue(ActionBarHints.hungerColor(1) != ActionBarHints.hungerColor(2)
                        && ActionBarHints.hungerColor(2) != ActionBarHints.hungerColor(3),
                "three hunger bands use three different colors");
        helper.assertTrue(ActionBarHints.hungerMessageKey(1).equals("message.eternal_spice_of_nefia.hunger.low14")
                        && ActionBarHints.hungerMessageKey(2).equals("message.eternal_spice_of_nefia.hunger.low12")
                        && ActionBarHints.hungerMessageKey(3).equals("message.eternal_spice_of_nefia.hunger.low6"),
                "hunger bands select the three configured action-bar messages");

        Player player = helper.makeMockSurvivalPlayer();
        long[] before = new long[Nutrient.COUNT];
        before[Nutrient.DEXTERITY.ordinal()] = 10100L;   // Lv1 -> will fall to Lv0
        before[Nutrient.PERCEPTION.ordinal()] = 30000L;  // Lv3 -> will fall to Lv2
        before[Nutrient.MAGIC.ordinal()] = 100L;         // clamped at 0
        before[Nutrient.WILLPOWER.ordinal()] = 0L;
        player.getPersistentData().putLongArray(EternalSpiceOfNefia.MOD_ID, before);
        player.getFoodData().setFoodLevel(16);           // rotten flesh restores 4 => efficiency 0.75
        ItemStack flesh = new ItemStack(Items.ROTTEN_FLESH);
        player.eat(helper.getLevel(), flesh);

        long[] after = PlayerNutrition.getPoints(player);
        helper.assertTrue(after[Nutrient.DEXTERITY.ordinal()] == 10100L - 182L,
                "rotten flesh subtracts V(2)*0.75=182 Dexterity, got " + after[Nutrient.DEXTERITY.ordinal()]);
        helper.assertTrue(after[Nutrient.PERCEPTION.ordinal()] == 30000L - 182L,
                "rotten flesh subtracts 182 Perception");
        helper.assertTrue(after[Nutrient.MAGIC.ordinal()] == 0L, "Magic points never fall below zero");
        helper.assertTrue(after[Nutrient.WILLPOWER.ordinal()] == 439L,
                "rotten flesh still grants positive Willpower V(4)*0.75=439");
        helper.assertTrue(PlayerNutrition.getLevel(player, Nutrient.DEXTERITY) == 0,
                "crossing below the threshold drops the Dexterity level");
        helper.assertTrue(PlayerNutrition.getLevel(player, Nutrient.PERCEPTION) == 2,
                "Perception drops from Lv3 to Lv2");

        MobEffectInstance anorexia = player.getEffect(ModEffects.ANOREXIA.get());
        helper.assertTrue(anorexia != null, "eating rotten flesh applies Anorexia");
        helper.assertTrue(anorexia.getDuration() == 9600, "Anorexia lasts exactly 8 minutes (9600 ticks)");

        long[] blockedBefore = after.clone();
        player.getFoodData().setFoodLevel(10);
        ItemStack beef = new ItemStack(Items.COOKED_BEEF);
        player.eat(helper.getLevel(), beef);
        long[] blockedAfter = PlayerNutrition.getPoints(player);
        for (Nutrient nutrient : Nutrient.ALL) {
            helper.assertTrue(blockedAfter[nutrient.ordinal()] == blockedBefore[nutrient.ordinal()],
                    "eating during Anorexia changes no nurture points: " + nutrient.id());
        }
        helper.assertTrue(player.getFoodData().getFoodLevel() == 18, "the blocked food still feeds normally");

        // Anorexia only blocks gains; negative natures must still apply and refresh the 8-minute timer.
        player.getFoodData().setFoodLevel(16);
        ItemStack blockedFlesh = new ItemStack(Items.ROTTEN_FLESH);
        player.eat(helper.getLevel(), blockedFlesh);
        long[] afterBlockedFlesh = PlayerNutrition.getPoints(player);
        helper.assertTrue(afterBlockedFlesh[Nutrient.DEXTERITY.ordinal()]
                        == blockedAfter[Nutrient.DEXTERITY.ordinal()] - 182L,
                "negative Dexterity still applies during Anorexia");
        helper.assertTrue(afterBlockedFlesh[Nutrient.PERCEPTION.ordinal()]
                        == blockedAfter[Nutrient.PERCEPTION.ordinal()] - 182L,
                "negative Perception still applies during Anorexia");
        helper.assertTrue(afterBlockedFlesh[Nutrient.WILLPOWER.ordinal()]
                        == blockedAfter[Nutrient.WILLPOWER.ordinal()],
                "positive Willpower is blocked during Anorexia");
        helper.assertTrue(player.getEffect(ModEffects.ANOREXIA.get()).getDuration() == 9600,
                "rotten flesh during Anorexia refreshes the full 8-minute duration");

        player.removeEffect(ModEffects.ANOREXIA.get());
        player.getFoodData().setFoodLevel(10);
        ItemStack secondBeef = new ItemStack(Items.COOKED_BEEF);
        player.eat(helper.getLevel(), secondBeef);
        long[] afterCure = PlayerNutrition.getPoints(player);
        helper.assertTrue(afterCure[Nutrient.STRENGTH.ordinal()] == 499L
                        && afterCure[Nutrient.CONSTITUTION.ordinal()] == 303L,
                "after Anorexia is removed, delta 8 returns to normal V(3)*1.25 and V(2)*1.25 gains");
        helper.succeed();
    }

    @GameTest(template = "simple", timeoutTicks = 200)
    public static void placedCakeStoresSnapshotAndAwardsWhenEaten(GameTestHelper helper) {
        EternalSpiceOfNefia.LOGGER.info("GameTest start: placedCakeStoresSnapshotAndAwardsWhenEaten");
        ServerLevel level = helper.getLevel();
        BlockPos target = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos support = target.below();
        level.setBlockAndUpdate(support, Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(target, Blocks.AIR.defaultBlockState());

        helper.assertTrue(FoodStacks.isFoodCarrier(new ItemStack(Items.CAKE)), "cake must be allowed as a food carrier");
        helper.assertFalse(FoodStacks.isFoodCarrier(new ItemStack(Items.STONE)), "ordinary blocks are not food carriers");
        FoodData cakeData = FoodData.builder().set(Nutrient.STRENGTH, 1).build();
        Player player = helper.makeMockSurvivalPlayer();
        ItemStack cake = new ItemStack(Items.CAKE);
        ModComponents.set(cake, cakeData);
        player.setItemInHand(InteractionHand.MAIN_HAND, cake);

        BlockHitResult placeHit = new BlockHitResult(Vec3.atBottomCenterOf(target), Direction.UP, support, false);
        InteractionResult placed = ((BlockItem) Items.CAKE).place(new BlockPlaceContext(
                level, player, InteractionHand.MAIN_HAND, cake, placeHit));
        helper.assertTrue(placed.consumesAction(), "cake placement should succeed");
        helper.assertTrue(level.getBlockState(target).is(Blocks.CAKE), "cake block should now be in the world");
        helper.assertTrue(PlacedFoodData.getAt(level, target).equals(cakeData),
                "successful BlockItem.place must save the stack snapshot in the placed-food sidecar");

        player.getFoodData().setFoodLevel(18); // a cake slice restores 2 -> actual delta 2, efficiency 0.5
        long[] before = PlayerNutrition.getPoints(player);
        BlockHitResult eatHit = new BlockHitResult(Vec3.atBottomCenterOf(target), Direction.UP, target, false);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        InteractionResult eaten = level.getBlockState(target).use(level, player, InteractionHand.MAIN_HAND, eatHit);
        helper.assertTrue(eaten.consumesAction(), "cake slice should be eaten through the vanilla use path");
        long[] after = PlayerNutrition.getPoints(player);
        helper.assertTrue(after[Nutrient.STRENGTH.ordinal()] - before[Nutrient.STRENGTH.ordinal()] == 55,
                "placed cake slice should award V(1)*0.5=55 Strength");
        helper.assertTrue(GourmetProgress.getCount(player) == 1,
                "direct cake-slice eating should count the cake as a distinct food for gourmet progress");
        helper.assertTrue(PlacedFoodData.getAt(level, target).equals(cakeData),
                "partially eaten cake keeps its snapshot");

        level.setBlockAndUpdate(target, Blocks.AIR.defaultBlockState());
        PlacedFoodData.remove(level, target);

        // Forge 1.20.1 has no BlockDropsEvent; the port intercepts Block.getDrops inside
        // Block.dropResources. Vanilla cake drops nothing, so exercise the real break path on a
        // crop block, which does drop an item.
        BlockPos cropRelative = new BlockPos(1, 1, 3);
        BlockPos cropPos = helper.absolutePos(cropRelative);
        level.setBlockAndUpdate(cropPos, Blocks.CARROTS.defaultBlockState());
        PlacedFoodData.put(level, cropPos, cakeData);
        BlockState cropState = level.getBlockState(cropPos);
        level.setBlockAndUpdate(cropPos, Blocks.AIR.defaultBlockState());
        Block.dropResources(cropState, level, cropPos, null, player, ItemStack.EMPTY);
        List<ItemEntity> cropDrops = helper.getEntities(EntityType.ITEM, cropRelative, 3.0D);
        ItemEntity droppedCarrot = null;
        for (ItemEntity candidate : cropDrops) {
            if (candidate.getItem().is(Items.CARROT)) {
                droppedCarrot = candidate;
                break;
            }
        }
        helper.assertTrue(droppedCarrot != null, "breaking the crop should spawn a carrot drop");
        helper.assertTrue(PlacedFoodData.getAt(level, cropPos).isEmpty(),
                "the drop hook should clear the sidecar entry after handling the break");
        // Carrot has a fixed ingredient rule, so the sidecar snapshot must not override it.
        helper.assertTrue(ModComponents.get(droppedCarrot.getItem()).isEmpty(),
                "a fixed-rule food drop must not receive a dynamic snapshot");
        for (ItemEntity candidate : cropDrops) candidate.discard();
        PlacedFoodData.remove(level, cropPos);

        // A carrier without a fixed rule does receive the sidecar snapshot (this is the path the
        // drop hook applies to compat feast/pie/plate drops).
        ItemStack dynamicCarrier = new ItemStack(Items.CAKE);
        FoodStacks.applyStoredSnapshot(dynamicCarrier, cakeData);
        helper.assertTrue(cakeData.equals(ModComponents.get(dynamicCarrier)),
                "a carrier without a fixed rule receives the stored snapshot");
        helper.succeed();
    }

    /**
     * Creative placement must store the snapshot even though BlockItem.place skips shrink(1)
     * for instabuild players. Survival placement must store it after the stack is consumed.
     */
    @GameTest(template = "simple", timeoutTicks = 200)
    public static void placementStoresSnapshotInBothGameModes(GameTestHelper helper) {
        EternalSpiceOfNefia.LOGGER.info("GameTest start: placementStoresSnapshotInBothGameModes");
        ServerLevel level = helper.getLevel();
        FoodData marker = FoodData.builder().set(Nutrient.MAGIC, 4).set(Nutrient.CHARISMA, 2).build();

        for (boolean creative : new boolean[]{true, false}) {
            BlockPos relative = new BlockPos(1, 1, creative ? 1 : 3);
            BlockPos pos = helper.absolutePos(relative);
            level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());

            Player player = creative ? helper.makeMockPlayer() : helper.makeMockSurvivalPlayer();
            helper.assertTrue(player.isCreative() == creative,
                    "mock player game mode should be " + (creative ? "creative" : "survival"));
            ItemStack cake = new ItemStack(Items.CAKE);
            ModComponents.set(cake, marker);
            player.setItemInHand(InteractionHand.MAIN_HAND, cake);

            BlockHitResult hit = new BlockHitResult(Vec3.atBottomCenterOf(pos), Direction.UP, pos.below(), false);
            InteractionResult result = ((BlockItem) Items.CAKE).place(new BlockPlaceContext(
                    level, player, InteractionHand.MAIN_HAND, cake, hit));
            helper.assertTrue(result.consumesAction(),
                    (creative ? "creative" : "survival") + " cake placement should succeed");
            helper.assertTrue(level.getBlockState(pos).is(Blocks.CAKE),
                    (creative ? "creative" : "survival") + " placement should put a cake block in the world");
            helper.assertTrue(PlacedFoodData.getAt(level, pos).equals(marker),
                    (creative ? "creative" : "survival") + " placement must save the stack snapshot");

            // A placement without a snapshot must not leave a stale entry behind.
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            ItemStack plain = new ItemStack(Items.CAKE);
            player.setItemInHand(InteractionHand.MAIN_HAND, plain);
            ((BlockItem) Items.CAKE).place(new BlockPlaceContext(
                    level, player, InteractionHand.MAIN_HAND, plain, hit));
            helper.assertTrue(PlacedFoodData.getAt(level, pos).isEmpty(),
                    "placing an unstamped cake must clear the previous sidecar entry");

            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            PlacedFoodData.remove(level, pos);
        }
        helper.succeed();
    }

    /**
     * The served/dropped item must merge with an identical stamped stack already in the
     * inventory, so repeated servings never leave a second data-less stack.
     */
    @GameTest(template = "simple", timeoutTicks = 200)
    public static void servedFoodMergesWithExistingStampedStack(GameTestHelper helper) {
        EternalSpiceOfNefia.LOGGER.info("GameTest start: servedFoodMergesWithExistingStampedStack");
        FoodData marker = FoodData.builder().set(Nutrient.DEXTERITY, 3).build();
        Player player = helper.makeMockSurvivalPlayer();

        // Cake itself is stacksTo(1); a stackable dish is what exercises the merge path.
        ItemStack existing = new ItemStack(Items.BAKED_POTATO, 3);
        ModComponents.set(existing, marker);
        helper.assertTrue(player.getInventory().add(existing),
                "the first stamped serving fits in the inventory");
        // Inventory.add consumes the passed stack instance, so re-read the stored copy.
        ItemStack stored = null;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(Items.BAKED_POTATO)) {
                stored = stack;
                break;
            }
        }
        helper.assertTrue(stored != null && marker.equals(ModComponents.get(stored)),
                "the stored serving keeps its snapshot");

        ItemStack served = new ItemStack(Items.BAKED_POTATO);
        FoodStacks.applyStoredSnapshot(served, marker);
        helper.assertTrue(ItemStack.isSameItemSameTags(stored, served),
                "a served item stamped from the same snapshot must be stackable with the existing stack");
        helper.assertTrue(player.getInventory().add(served), "the second serving fits as a merge");

        int total = 0;
        int stacks = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.is(Items.BAKED_POTATO)) continue;
            total += stack.getCount();
            stacks++;
            helper.assertTrue(marker.equals(ModComponents.get(stack)),
                    "every merged dish stack keeps the served snapshot");
        }
        helper.assertTrue(total == 4, "four servings should be present, got " + total);
        helper.assertTrue(stacks == 1, "identical servings must merge into one stack, got " + stacks);

        // A serving with different data must not merge into the stamped stack.
        ItemStack different = new ItemStack(Items.BAKED_POTATO);
        FoodStacks.applyStoredSnapshot(different, FoodData.builder().set(Nutrient.MAGIC, 1).build());
        helper.assertFalse(ItemStack.isSameItemSameTags(stored, different),
                "different snapshots must stay in separate stacks");
        helper.succeed();
    }

    /** The placed-food sidecar must survive a save/load round-trip of the level data. */
    @GameTest(template = "simple", timeoutTicks = 200)
    public static void placedFoodSidecarSurvivesSaveAndReload(GameTestHelper helper) {
        EternalSpiceOfNefia.LOGGER.info("GameTest start: placedFoodSidecarSurvivesSaveAndReload");
        ServerLevel level = helper.getLevel();
        BlockPos relative = new BlockPos(1, 1, 1);
        BlockPos pos = helper.absolutePos(relative);
        FoodData marker = FoodData.builder().set(Nutrient.LEARNING, 5).set(Nutrient.WILLPOWER, -2).build();
        level.setBlockAndUpdate(pos, Blocks.CAKE.defaultBlockState());
        PlacedFoodData.put(level, pos, marker);

        CompoundTag saved = PlacedFoodData.get(level).save(new CompoundTag());
        helper.assertTrue(!saved.getList("Entries", CompoundTag.TAG_COMPOUND).isEmpty(),
                "saving the sidecar writes the placed entry");

        PlacedFoodData reloaded = PlacedFoodData.load(saved);
        helper.assertTrue(marker.equals(reloaded.getAt(pos)),
                "a reloaded sidecar restores the exact snapshot, including negative levels");
        helper.assertTrue(reloaded.getAt(pos.east()).isEmpty(),
                "unrelated positions stay empty after reload");

        // The real save path must also keep the entry: force a write, then read the .dat file
        // back from the level's data folder the same way the game loads it.
        Path dataFile = helper.getLevel().getServer().getWorldPath(LevelResource.ROOT)
                .resolve("data").resolve("eternal_spice_of_nefia_placed_food.dat");
        CompoundTag onDisk;
        try {
            level.getDataStorage().save();
            helper.assertTrue(Files.isRegularFile(dataFile),
                    "the placed-food sidecar is written to the level data folder");
            CompoundTag wrapper = NbtIo.readCompressed(dataFile.toFile());
            onDisk = wrapper.getCompound("data");
        } catch (IOException error) {
            throw new AssertionError("the placed-food sidecar could not be written to disk", error);
        }
        helper.assertTrue(marker.equals(PlacedFoodData.load(onDisk).getAt(pos)),
                "the file on disk holds the same snapshot");

        PlacedFoodData.remove(level, pos);
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        helper.succeed();
    }

    /**
     * Progress must follow the player through death/respawn (copyOnClone) and through a
     * server-side packet-free sync attempt, which is what mock and disconnected players hit.
     */
    @GameTest(template = "simple", timeoutTicks = 200)
    public static void progressSurvivesCloneAndSyncSkipsPlayersWithoutChannel(GameTestHelper helper) {
        EternalSpiceOfNefia.LOGGER.info("GameTest start: progressSurvivesCloneAndSyncSkipsPlayersWithoutChannel");
        Player original = helper.makeMockSurvivalPlayer();
        long[] points = new long[Nutrient.COUNT];
        points[Nutrient.MAGIC.ordinal()] = 12345L;
        points[Nutrient.LEARNING.ordinal()] = 777L;
        original.getPersistentData().putLongArray(EternalSpiceOfNefia.MOD_ID, points);
        GourmetProgress.recordEaten(original, new ItemStack(Items.APPLE));
        GourmetProgress.recordEaten(original, new ItemStack(Items.BREAD));

        Player replacement = helper.makeMockSurvivalPlayer();
        PlayerNutrition.copyOnClone(original, replacement);
        GourmetProgress.copyOnClone(original, replacement);
        long[] cloned = PlayerNutrition.getPoints(replacement);
        helper.assertTrue(cloned[Nutrient.MAGIC.ordinal()] == 12345L
                        && cloned[Nutrient.LEARNING.ordinal()] == 777L,
                "nutrition points must be copied to the respawned player");
        helper.assertTrue(GourmetProgress.getCount(replacement) == 2,
                "gourmet progress must be copied to the respawned player");

        // A FakePlayer is a real ServerPlayer whose listener owns a dummy Connection without a
        // Netty channel. Sync must skip it instead of throwing inside the network pipeline.
        FakePlayer fakePlayer = FakePlayerFactory.getMinecraft(helper.getLevel());
        Network.setSyncSuppressedForTesting(false);
        helper.assertTrue(fakePlayer.connection != null
                        && fakePlayer.connection.connection.channel() == null,
                "the FakePlayer listener has no live Netty channel");
        Network.syncRules(fakePlayer);
        Network.syncProgress(fakePlayer);
        Network.syncGourmet(fakePlayer);
        Network.syncRulesToAll(helper.getLevel().getServer());
        helper.assertTrue(true, "network sync must skip players without a live channel");
        helper.succeed();
    }

    @GameTest(template = "simple", timeoutTicks = 200)
    public static void candleCakeKeepsSnapshotAfterFirstSlice(GameTestHelper helper) {
        EternalSpiceOfNefia.LOGGER.info("GameTest start: candleCakeKeepsSnapshotAfterFirstSlice");
        ServerLevel level = helper.getLevel();
        BlockPos relative = new BlockPos(1, 1, 1);
        BlockPos target = helper.absolutePos(relative);
        level.setBlockAndUpdate(target.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(target, Blocks.CANDLE_CAKE.defaultBlockState());
        FoodData cakeData = FoodData.builder().set(Nutrient.STRENGTH, 1).build();
        PlacedFoodData.put(level, target, cakeData);
        Player player = helper.makeMockSurvivalPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.getFoodData().setFoodLevel(5);
        BlockHitResult hit = new BlockHitResult(Vec3.atBottomCenterOf(target), Direction.UP, target, false);

        InteractionResult first = level.getBlockState(target).use(level, player, InteractionHand.MAIN_HAND, hit);
        helper.assertTrue(first.consumesAction(), "the first candle-cake slice should be eaten");
        helper.assertTrue(level.getBlockState(target).is(Blocks.CAKE)
                        && level.getBlockState(target).getValue(CakeBlock.BITES) == 1,
                "eating a candle cake leaves a once-bitten normal cake");
        helper.assertTrue(cakeData.equals(PlacedFoodData.getAt(level, target)),
                "dropping the candle must not clear the remaining cake's sidecar snapshot");

        long[] afterFirst = PlayerNutrition.getPoints(player);
        InteractionResult second = level.getBlockState(target).use(level, player, InteractionHand.MAIN_HAND, hit);
        helper.assertTrue(second.consumesAction(), "the remaining cake slices should still be edible");
        long[] afterSecond = PlayerNutrition.getPoints(player);
        helper.assertTrue(afterSecond[Nutrient.STRENGTH.ordinal()] > afterFirst[Nutrient.STRENGTH.ordinal()],
                "the second slice must still award the stored food data after the candle was dropped");

        for (int i = 0; i < 5; i++) {
            level.getBlockState(target).use(level, player, InteractionHand.MAIN_HAND, hit);
        }
        helper.assertTrue(level.getBlockState(target).isAir(), "the final slice removes the cake block");
        helper.assertTrue(PlacedFoodData.getAt(level, target).isEmpty(),
                "the snapshot is cleared when the last slice is eaten");

        // Breaking a candle cake (as opposed to eating it) must still release and clear the
        // snapshot: at drop time the block is already air, not a partially eaten CakeBlock.
        level.setBlockAndUpdate(target, Blocks.CANDLE_CAKE.defaultBlockState());
        PlacedFoodData.put(level, target, cakeData);
        BlockState candleState = level.getBlockState(target);
        level.setBlockAndUpdate(target, Blocks.AIR.defaultBlockState());
        Block.dropResources(candleState, level, target);
        boolean candleDropped = false;
        for (ItemEntity drop : helper.getEntities(EntityType.ITEM, relative, 3.0D)) {
            if (drop.getItem().is(Items.CANDLE)) {
                candleDropped = true;
                drop.discard();
            }
        }
        helper.assertTrue(candleDropped, "breaking a candle cake still drops its candle");
        helper.assertTrue(PlacedFoodData.getAt(level, target).isEmpty(),
                "breaking a candle cake still clears its sidecar entry");
        helper.succeed();
    }

    /**
     * Forge 1.20.1's 3-arg and 4-arg Block.dropResources overloads build their loot list
     * without going through the 7-arg overload which used to be the only hooked one.
     */
    @GameTest(template = "simple", timeoutTicks = 200)
    public static void shortDropResourceOverloadsClearSidecar(GameTestHelper helper) {
        EternalSpiceOfNefia.LOGGER.info("GameTest start: shortDropResourceOverloadsClearSidecar");
        ServerLevel level = helper.getLevel();
        FoodData marker = FoodData.builder().set(Nutrient.MAGIC, 2).build();
        for (int variant = 0; variant < 2; variant++) {
            BlockPos relative = new BlockPos(1, 1, variant == 0 ? 1 : 3);
            BlockPos pos = helper.absolutePos(relative);
            level.setBlockAndUpdate(pos, Blocks.CARROTS.defaultBlockState());
            PlacedFoodData.put(level, pos, marker);
            BlockState state = level.getBlockState(pos);
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            if (variant == 0) {
                Block.dropResources(state, level, pos);
            } else {
                Block.dropResources(state, level, pos, (net.minecraft.world.level.block.entity.BlockEntity) null);
            }
            boolean found = false;
            for (ItemEntity drop : helper.getEntities(EntityType.ITEM, relative, 3.0D)) {
                if (drop.getItem().is(Items.CARROT)) {
                    found = true;
                    drop.discard();
                }
            }
            helper.assertTrue(found, "the " + (variant == 0 ? "3-arg" : "4-arg")
                    + " dropResources overload must still drop the crop loot");
            helper.assertTrue(PlacedFoodData.getAt(level, pos).isEmpty(),
                    "the " + (variant == 0 ? "3-arg" : "4-arg")
                            + " dropResources overload must clear the sidecar entry");
        }
        helper.succeed();
    }

    @GameTest(template = "simple")
    public static void enchantmentBonusContextIsReleasedOnException(GameTestHelper helper) {
        EternalSpiceOfNefia.LOGGER.info("GameTest start: enchantmentBonusContextIsReleasedOnException");
        Player player = helper.makeMockSurvivalPlayer();
        long[] points = new long[Nutrient.COUNT];
        points[Nutrient.MAGIC.ordinal()] = 50000L;
        player.getPersistentData().putLongArray(EternalSpiceOfNefia.MOD_ID, points);
        helper.assertTrue(EnchantmentBonusContext.currentBonus() == 0,
                "there is no enchantment bonus without an active context");
        int[] inside = {-1};
        boolean thrown = false;
        try {
            EnchantmentBonusContext.run(player, () -> {
                inside[0] = EnchantmentBonusContext.currentBonus();
                throw new IllegalStateException("intentional test failure inside the context");
            });
        } catch (IllegalStateException expected) {
            thrown = true;
        }
        helper.assertTrue(thrown, "an exception inside the action must still propagate");
        helper.assertTrue(inside[0] > 0, "the owner's Magic level must boost the cost inside the context");
        helper.assertTrue(EnchantmentBonusContext.currentBonus() == 0,
                "an exception must not leave the thread-local enchantment owner/depth behind");

        int[] afterInner = {-1};
        try {
            EnchantmentBonusContext.run(player, () -> {
                try {
                    EnchantmentBonusContext.run(player, () -> {
                        throw new IllegalStateException("inner");
                    });
                } catch (IllegalStateException ignored) {
                    afterInner[0] = EnchantmentBonusContext.currentBonus();
                }
                throw new IllegalStateException("outer");
            });
        } catch (IllegalStateException expected) {
            // expected
        }
        helper.assertTrue(afterInner[0] > 0, "an inner context restores the outer context when it throws");
        helper.assertTrue(EnchantmentBonusContext.currentBonus() == 0,
                "the outer context is also released after the exception");
        helper.succeed();
    }

    @GameTest(template = "simple", timeoutTicks = 200)
    public static void enchantmentMenuComputationClearsContext(GameTestHelper helper) {
        EternalSpiceOfNefia.LOGGER.info("GameTest start: enchantmentMenuComputationClearsContext");
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        Player player = helper.makeMockSurvivalPlayer();
        long[] points = new long[Nutrient.COUNT];
        points[Nutrient.MAGIC.ordinal()] = 50000L;
        player.getPersistentData().putLongArray(EternalSpiceOfNefia.MOD_ID, points);
        net.minecraft.world.inventory.EnchantmentMenu menu = new net.minecraft.world.inventory.EnchantmentMenu(
                0, player.getInventory(), ContainerLevelAccess.create(level, pos));
        menu.getSlot(0).set(new ItemStack(Items.DIAMOND_SWORD));
        helper.assertTrue(menu.costs[0] > 0,
                "the enchantment menu computes costs inside the wrapped execute call");
        helper.assertTrue(EnchantmentBonusContext.currentBonus() == 0,
                "the menu's wrapped execute call must release the bonus context when it returns");
        helper.succeed();
    }

    @GameTest(template = "simple", timeoutTicks = 200)
    public static void indentedFoodRulesWithCommentsStayEditable(GameTestHelper helper) {
        EternalSpiceOfNefia.LOGGER.info("GameTest start: indentedFoodRulesWithCommentsStayEditable");
        Path base = null;
        try {
            base = Path.of("nefia-indented-rules-" + System.nanoTime());
            Path configDir = base.resolve(RuleLoader.CONFIG_DIR_NAME);
            RuleLoader.loadOrCreate(configDir);
            Files.writeString(configDir.resolve(RuleLoader.FOODS_FILE), """
                    # hand-formatted TOML: indented headers, indented keys and trailing comments
                    [[foods]]
                    tag = 'eternal_spice_of_nefia:foods/egg'
                    levels = { strength = 3, constitution = 2, learning = 1 }

                      [[foods]]   # indented header
                      tag = 'eternal_spice_of_nefia:foods/meat/chicken'   # tag comment
                      levels = { strength = 2, learning = 1 }   # levels comment
                    """, StandardCharsets.UTF_8);

            int[] noLevels = new int[Nutrient.COUNT];
            RuleLoader.updateFoodRuleLevels(configDir, "TAG", "eternal_spice_of_nefia:foods/egg",
                    noLevels, true);
            int[] chickenLevels = new int[Nutrient.COUNT];
            chickenLevels[Nutrient.STRENGTH.ordinal()] = 1;
            RuleLoader.updateFoodRuleLevels(configDir, "TAG", "eternal_spice_of_nefia:foods/meat/chicken",
                    chickenLevels, true);

            String edited = Files.readString(configDir.resolve(RuleLoader.FOODS_FILE), StandardCharsets.UTF_8);
            helper.assertTrue(edited.split("\\[\\[foods\\]\\]", -1).length - 1 == 2,
                    "editing indented rules must update them in place, not append duplicates");
            helper.assertTrue(edited.contains("  levels = { strength = 1 }   # levels comment"),
                    "the indentation and trailing comment of the edited levels line must be preserved");
            Rules reloaded = RuleLoader.loadOrCreate(configDir);
            FoodData egg = reloaded.fixedFor(new ItemStack(Items.EGG));
            helper.assertTrue(egg.isEmpty(), "lowering the indented egg rule to zero must take effect");
            FoodData chicken = reloaded.fixedFor(new ItemStack(Items.CHICKEN));
            helper.assertTrue(chicken.get(Nutrient.STRENGTH) == 1 && chicken.get(Nutrient.LEARNING) == 0,
                    "the indented chicken rule must be lowered rather than shadowed by the old rule");
        } catch (IOException error) {
            throw new AssertionError("indented rules test could not use its temporary folder", error);
        } finally {
            deleteRecursively(base);
        }
        helper.succeed();
    }

    @GameTest(template = "simple")
    public static void servingAverageAndRefillCountOnlyDataBearingUnits(GameTestHelper helper) {
        EternalSpiceOfNefia.LOGGER.info("GameTest start: servingAverageAndRefillCountOnlyDataBearingUnits");
        FoodData two = FoodData.builder().set(Nutrient.STRENGTH, 2).build();
        FoodData five = FoodData.builder().set(Nutrient.STRENGTH, 5).build();
        // The per-serving average is taken over the data-bearing ingredient units:
        // (2 + 5 + 5) / 3 = 4. A carrier without data never enters validFoods and must not be
        // used as a divisor; data on a non-carrier ingredient is one of those valid units.
        FoodData average = averageServingForTest(List.of(two, five, five));
        helper.assertTrue(average.get(Nutrient.STRENGTH) == 4,
                "averageServing divides by the number of data-bearing units");

        // Refilling uses the same rule: a data-bearing incoming unit is weighted by the current
        // count, while an item with no data must not dilute the stored average.
        FoodData weighted = FoodStacks.combineServing(average, 2, five);
        helper.assertTrue(weighted.get(Nutrient.STRENGTH) == 4,
                "(4 * 2 + 5) / 3 = 4.33 -> 4");
        FoodData noDataRefill = FoodStacks.combineServing(average, 2, FoodData.EMPTY);
        helper.assertTrue(noDataRefill.equals(average),
                "refilling with an item that has no data leaves the stored average unchanged");
        helper.assertTrue(FoodStacks.combineServing(average, 2, null).equals(average),
                "a null incoming snapshot does not dilute the stored average either");
        helper.assertTrue(FoodStacks.combineServing(FoodData.EMPTY, 3, five).equals(five),
                "the first data-bearing refill starts the average");
        helper.succeed();
    }

    private static FoodData averageServingForTest(List<FoodData> foods) {
        try {
            var method = FoodStacks.class.getDeclaredMethod("averageServing", List.class);
            method.setAccessible(true);
            return (FoodData) method.invoke(null, foods);
        } catch (ReflectiveOperationException error) {
            throw new AssertionError("FoodStacks.averageServing(List) changed shape", error);
        }
    }

    private static void deleteRecursively(Path path) {
        if (path == null || !Files.exists(path)) return;
        try (var walk = Files.walk(path)) {
            walk.sorted(Comparator.reverseOrder()).forEach(target -> {
                try {
                    Files.deleteIfExists(target);
                } catch (IOException ignored) {
                }
            });
        } catch (IOException ignored) {
        }
    }
}
