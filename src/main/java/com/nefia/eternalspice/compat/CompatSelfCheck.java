package com.nefia.eternalspice.compat;

import com.nefia.eternalspice.EternalSpiceOfNefia;
import com.nefia.eternalspice.core.FoodData;
import com.nefia.eternalspice.core.Nutrient;
import com.nefia.eternalspice.registry.ModComponents;
import com.nefia.eternalspice.network.Network;
import com.nefia.eternalspice.placed.PlacedFoodData;
import com.nefia.eternalspice.player.PlayerNutrition;
import com.nefia.eternalspice.player.GourmetProgress;
import com.nefia.eternalspice.recipe.FoodStacks;
import com.nefia.eternalspice.compat.tacz.TaczCompat;
import com.sihenzhang.crockpot.recipe.CrockPotRecipes;
import com.sihenzhang.crockpot.recipe.cooking.CrockPotCookingRecipe;
import com.nefia.eternalspice.config.RuleManager;
import com.nefia.eternalspice.config.Rules;
import com.nefia.eternalspice.config.FoodRule;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.container.StockpotContainer;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.PotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.StockpotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.StockpotVisuals;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.SteamerRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.StockpotBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModBlocks;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModSoupBases;
import com.github.ysbbbbbb.kaleidoscopetavern.crafting.recipe.ShakerRecipe;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RecipeWrapper;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.List;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Opt-in developer check used by the Gradle compatCheck run. Loading each optional target
 * class forces Mixin to apply our adapter; defaultRequire=1 makes any broken injection fail loudly.
 */
public final class CompatSelfCheck {
    private static final String[] OPTIONAL_TARGETS = {
            "vectorwing.farmersdelight.common.crafting.CookingPotRecipe",
            "vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe",
            "vectorwing.farmersdelight.common.block.FeastBlock",
            "vectorwing.farmersdelight.common.block.PieBlock",
            "com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.BaseRecipe",
            "com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.PotRecipe",
            "com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.FlexPotRecipe",
            "com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.StockpotRecipe",
            "com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.FlexStockpotRecipe",
            "com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.TeapotRecipe",
            "com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.SteamerRecipe",
            "com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.ChoppingBoardBlockEntity",
            "com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.StockpotBlockEntity",
            "com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.MillstoneBlockEntity",
            "com.github.ysbbbbbb.kaleidoscopecookery.block.decoration.PlateBlock",
            "com.github.ysbbbbbb.kaleidoscopecookery.block.decoration.StackableFoodBlock",
            "com.github.ysbbbbbb.kaleidoscopecookery.block.decoration.CandiedSkewerBlock",
            "com.github.ysbbbbbb.kaleidoscopecookery.block.food.FoodBiteBlock",
            "com.github.ysbbbbbb.kaleidoscopetavern.crafting.recipe.BarrelRecipe",
            "com.github.ysbbbbbb.kaleidoscopetavern.crafting.recipe.ShakerRecipe",
            "com.github.ysbbbbbb.kaleidoscopetavern.crafting.recipe.PressingTubRecipe"
            ,"com.tacz.guns.api.event.common.EntityHurtByGunEvent"
            ,"com.sihenzhang.crockpot.recipe.cooking.CrockPotCookingRecipe"
            ,"com.sihenzhang.crockpot.block.entity.CrockPotBlockEntity"
    };

    private CompatSelfCheck() {
    }

    public static void run(MinecraftServer server) {
        int loaded = 0;
        for (String target : OPTIONAL_TARGETS) {
            try {
                Class.forName(target, false, CompatSelfCheck.class.getClassLoader());
                loaded++;
                EternalSpiceOfNefia.LOGGER.info("[compat-check] loaded {}", target);
            } catch (ClassNotFoundException e) {
                EternalSpiceOfNefia.LOGGER.warn("[compat-check] optional target not installed: {}", target);
            } catch (Throwable t) {
                EternalSpiceOfNefia.LOGGER.error("[compat-check] FAILED loading {}", target, t);
                throw new IllegalStateException("Optional compatibility mixin failed: " + target, t);
            }
        }
        EternalSpiceOfNefia.LOGGER.info("[compat-check] all {} present optional targets loaded and transformed", loaded);
        checkOptionalVegetables();
        checkIntermediateCarriers();
        checkMilkStockpot(server);
        checkSugarSyrup(server);
        checkActualFoodBlockPlacement(server);
        checkPlacedFoodHooks(server);
        checkPlatePerServingData(server);
        checkTaczPerception(server);
        checkCrockpot(server);
        checkRecipeStamping(server);
        if (Boolean.getBoolean("nefia.auditFoods")) auditFoods();
        server.halt(false);
    }

    /** Opt-in audit used to review which edible items still rely only on generic tags or nothing. */
    private static void auditFoods() {
        Rules rules = RuleManager.current();
        int specific = 0;
        int genericOnly = 0;
        int unmatched = 0;
        for (Item item : BuiltInRegistries.ITEM) {
            ItemStack stack = new ItemStack(item);
            if (item.getFoodProperties() == null) continue;
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            FoodData data = rules.fixedFor(stack);
            if (data.isEmpty()) {
                unmatched++;
                EternalSpiceOfNefia.LOGGER.info("[food-audit] NONE {}", id);
                continue;
            }
            boolean hasSpecific = false;
            for (FoodRule rule : rules.foodRules) {
                if ((rule.expression().equals("eternal_spice_of_nefia:foods/vegetable")
                        || rule.expression().equals("eternal_spice_of_nefia:foods/fruit"))
                        && rule.kind() == FoodRule.Kind.TAG) continue;
                if (rule.matches(stack) && !rule.levels().isEmpty()) {
                    hasSpecific = true;
                    break;
                }
            }
            if (hasSpecific) {
                specific++;
            } else {
                genericOnly++;
                EternalSpiceOfNefia.LOGGER.info("[food-audit] GENERIC {}", id);
            }
        }
        EternalSpiceOfNefia.LOGGER.info("[food-audit] SUMMARY specific={} genericOnly={} unmatched={}",
                specific, genericOnly, unmatched);
    }

    private static void checkOptionalVegetables() {
        Rules rules = RuleManager.current();
        checkLevels(rules, "kaleidoscope_cookery", "lettuce", Nutrient.LEARNING, 1, Nutrient.PERCEPTION, 1);
        checkLevels(rules, "kaleidoscope_cookery", "tomato", Nutrient.LEARNING, 3);
        checkLevels(rules, "kaleidoscope_cookery", "red_chili", Nutrient.LEARNING, 1, Nutrient.MAGIC, 1);
        checkLevels(rules, "kaleidoscope_cookery", "green_chili", Nutrient.LEARNING, 1, Nutrient.MAGIC, 1);
        checkLevels(rules, "farmersdelight", "cabbage", Nutrient.LEARNING, 1, Nutrient.PERCEPTION, 1);
        checkLevels(rules, "farmersdelight", "cabbage_leaf", Nutrient.LEARNING, 1, Nutrient.PERCEPTION, 1);
        checkLevels(rules, "farmersdelight", "onion", Nutrient.LEARNING, 1, Nutrient.STRENGTH, 1);
        checkLevels(rules, "farmersdelight", "tomato", Nutrient.LEARNING, 3);
        checkLevels(rules, "kaleidoscope_cookery", "sashimi",
                Nutrient.PERCEPTION, 3, Nutrient.DEXTERITY, 1, Nutrient.LEARNING, 1);
        checkLevels(rules, "kaleidoscope_cookery", "rice", Nutrient.PERCEPTION, 1, Nutrient.LEARNING, 0);
        checkLevels(rules, "farmersdelight", "rice", Nutrient.PERCEPTION, 1, Nutrient.LEARNING, 0);
        checkLevels(rules, "kaleidoscope_cookery", "raw_dough", Nutrient.CONSTITUTION, 1);
        checkLevels(rules, "kaleidoscope_cookery", "raw_noodles", Nutrient.CONSTITUTION, 1);
        checkLevels(rules, "kaleidoscope_cookery", "flour", Nutrient.CONSTITUTION, 1);
        checkLevels(rules, "farmersdelight", "wheat_dough", Nutrient.CONSTITUTION, 1);
        checkLevels(rules, "farmersdelight", "pumpkin_slice", Nutrient.STRENGTH, 1);
        checkLevels(rules, "kaleidoscope_cookery", "caterpillar", Nutrient.STRENGTH, 9, Nutrient.CONSTITUTION, 6);
        for (String path : List.of("grape", "green_grape", "gold_grape", "ice_grape")) {
            checkLevels(rules, "kaleidoscope_tavern", path, Nutrient.CHARISMA, 1, Nutrient.MAGIC, 1);
        }
        FoodData rice = food(rules, "kaleidoscope_cookery", "rice");
        if (rice.get(Nutrient.LEARNING) != 0) {
            throw new IllegalStateException("Kaleidoscope rice is a grain and must not inherit generic vegetable Learning");
        }
        EternalSpiceOfNefia.LOGGER.info("[compat-check] optional food tags passed: cabbage/onion/tomato/chili/grape, sashimi fish, sugar/slime and rice perception are covered");
    }

    private static FoodData food(Rules rules, String namespace, String path) {
        Item item = BuiltInRegistries.ITEM.getOptional(
                new ResourceLocation(namespace, path)).orElseThrow();
        return rules.fixedFor(new ItemStack(item));
    }

    private static void checkLevels(Rules rules, String namespace, String path, Object... nutrientLevelPairs) {
        FoodData data = food(rules, namespace, path);
        for (int i = 0; i < nutrientLevelPairs.length; i += 2) {
            Nutrient nutrient = (Nutrient) nutrientLevelPairs[i];
            int expected = (Integer) nutrientLevelPairs[i + 1];
            int actual = data.get(nutrient);
            if (actual != expected) {
                throw new IllegalStateException(namespace + ":" + path + " expected " + nutrient.id()
                        + "=" + expected + " but was " + actual);
            }
        }
    }

    /** Milk is a stockpot fluid base, not an item slot: it must count as an extra valid unit. */
    private static void checkMilkStockpot(MinecraftServer server) {
        StockpotRecipe recipe = new StockpotRecipe(new ResourceLocation(EternalSpiceOfNefia.MOD_ID, "compat_check_milk_stockpot"),
                List.of(Ingredient.of(Items.CARROT)), ModSoupBases.MILK,
                new ItemStack(Items.BAKED_POTATO), 20, Ingredient.EMPTY, StockpotVisuals.DEFAULT, false);
        StockpotContainer input = new StockpotContainer(List.of(new ItemStack(Items.CARROT)), ModSoupBases.MILK);
        FoodData data = ModComponents.get(assembleRecipe(recipe, input, server.registryAccess()));
        int[] expected = {1, 1, 1, 2, 2, 0, 1, 1};
        if (data == null || data.isEmpty()) throw new IllegalStateException("Milk stockpot output has no food data");
        for (Nutrient nutrient : Nutrient.ALL) {
            if (data.get(nutrient) != expected[nutrient.ordinal()]) {
                throw new IllegalStateException("Milk stockpot expected " + nutrient.id() + "="
                        + expected[nutrient.ordinal()] + " but got " + data.get(nutrient));
            }
        }
        EternalSpiceOfNefia.LOGGER.info("[compat-check] milk soup base inherits milk and counts as a valid ingredient");
    }

    /** Sugar syrup used to return recipe.result() raw, dropping both sugar and carrier data. */
    private static void checkSugarSyrup(MinecraftServer server) {
        ServerLevel level = server.overworld();
        if (level == null) throw new IllegalStateException("Sugar syrup check needs the overworld");
        try {
            StockpotBlockEntity pot = new StockpotBlockEntity(BlockPos.ZERO, ModBlocks.STOCKPOT.get().defaultBlockState());
            Field resultField = StockpotBlockEntity.class.getDeclaredField("result");
            resultField.setAccessible(true);
            Item candied = BuiltInRegistries.ITEM.getOptional(
                    new ResourceLocation("kaleidoscope_cookery", "candied_glow_berry_skewer")).orElseThrow();
            ItemStack assembled = new ItemStack(candied);
            ModComponents.set(assembled, FoodData.builder().set(Nutrient.MAGIC, 3).build());
            resultField.set(pot, assembled);
            Item carrierItem = BuiltInRegistries.ITEM.getOptional(
                    new ResourceLocation("kaleidoscope_cookery", "glow_berry_skewer")).orElseThrow();
            ItemStack carrier = new ItemStack(carrierItem);
            ModComponents.set(carrier,
                    FoodData.builder().set(Nutrient.MAGIC, 1).set(Nutrient.CHARISMA, 1).build());
            Method getSyrup = StockpotBlockEntity.class.getDeclaredMethod("getSyrupResult", Level.class, ItemStack.class);
            getSyrup.setAccessible(true);
            ItemStack result = (ItemStack) getSyrup.invoke(pot, level, carrier);
            FoodData data = ModComponents.get(result);
            if (data == null || data.get(Nutrient.MAGIC) != 4 || data.get(Nutrient.CHARISMA) != 1) {
                throw new IllegalStateException("Sugar syrup should combine sugar Magic 3 with carrier Magic 1 + Charisma 1");
            }
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Could not run sugar syrup compatibility check", error);
        }
        EternalSpiceOfNefia.LOGGER.info("[compat-check] sugar syrup output combines the pot's sugar data with the carrier skewer");
    }

    private static void checkTaczPerception(MinecraftServer server) {
        ServerLevel level = server.overworld();
        if (level == null) throw new IllegalStateException("TACZ check needs the overworld");
        if (!TaczCompat.isRegistered()) throw new IllegalStateException("TACZ Perception bridge was not registered");
        FakePlayer player = FakePlayerFactory.getMinecraft(level);
        Network.setSyncSuppressedForTesting(true);
        try {
            resetFakePlayer(player);
            PlayerNutrition.setLevel(player, Nutrient.PERCEPTION, 20);
            double percent = 20 * RuleManager.current().growth(Nutrient.PERCEPTION).bonus("projectile_damage_percent");
            float expected = (float) (100.0D * (1.0D + percent / 100.0D));
            float boosted = TaczCompat.applyBonus(player, 100.0F);
            if (Math.abs(boosted - expected) > 0.001F) {
                throw new IllegalStateException("TACZ perception bonus expected " + expected + " got " + boosted);
            }
            PlayerNutrition.setLevel(player, Nutrient.PERCEPTION, 0);
            if (TaczCompat.applyBonus(player, 100.0F) != 100.0F) {
                throw new IllegalStateException("TACZ perception bonus should be neutral at level 0");
            }
        } finally {
            Network.setSyncSuppressedForTesting(false);
            resetFakePlayer(player);
        }
        EternalSpiceOfNefia.LOGGER.info("[compat-check] TACZ gun-hit Perception multiplier uses the existing projectile bonus (attacker level 20 => {}%)", 20 * 1.5D);
    }

    private static void checkPlatePerServingData(MinecraftServer server) {
        ServerLevel level = server.overworld();
        if (level == null) throw new IllegalStateException("Plate serving check needs the overworld");
        BlockPos pos = level.getSharedSpawnPos().above(20);
        BlockState original = level.getBlockState(pos);
        Network.setSyncSuppressedForTesting(true);
        try {
            FoodData lv3 = FoodData.builder().set(Nutrient.STRENGTH, 3)
                    .set(Nutrient.CONSTITUTION, 3).set(Nutrient.LEARNING, 3).build();
            List<ItemStack> inputs = new java.util.ArrayList<>();
            for (int i = 0; i < 5; i++) {
                ItemStack bun = new ItemStack(item("kaleidoscope_cookery", "baozi"));
                ModComponents.set(bun, lv3);
                inputs.add(bun);
            }
            inputs.add(new ItemStack(Items.BOWL));
            ItemStack plate = new ItemStack(item("kaleidoscope_cookery", "baozi_plate"));
            FoodStacks.stampFromSlots(plate, inputs);
            FoodData plateData = ModComponents.get(plate);
            if (plateData == null || plateData.get(Nutrient.STRENGTH) != 3
                    || plateData.get(Nutrient.CONSTITUTION) != 3 || plateData.get(Nutrient.LEARNING) != 3) {
                throw new IllegalStateException("5 x Lv3 buns must store a per-serving Lv3 plate snapshot, not Lv15");
            }
            Block plateBlock = block("kaleidoscope_cookery", "baozi_plate");
            level.setBlockAndUpdate(pos, plateBlock.defaultBlockState());
            PlacedFoodData.put(level, pos, plateData);
            FakePlayer player = FakePlayerFactory.getMinecraft(level);
            resetFakePlayer(player);
            BlockHitResult hit = hit(pos);
            for (int serving = 0; serving < 5; serving++) {
                // giveItemToPlayer may place the retrieved bun in the currently selected hotbar slot.
                // Select a different (empty) slot before each retrieval; otherwise the next right-click
                // would put the held bun back into the plate instead of taking another serving.
                player.getInventory().selected = (serving + 1) % 9;
                level.getBlockState(pos).use(level, player, InteractionHand.MAIN_HAND, hit);
            }
            Item bunItem = item("kaleidoscope_cookery", "baozi");
            int recoveredCount = 0;
            boolean recoveredLevelsOk = true;
            FoodData firstRecoveredData = null;
            for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
                ItemStack stack = player.getInventory().getItem(slot);
                if (!stack.is(bunItem)) continue;
                recoveredCount += stack.getCount();
                FoodData data = ModComponents.get(stack);
                if (firstRecoveredData == null) firstRecoveredData = data;
                if (data == null || data.get(Nutrient.STRENGTH) != 3
                        || data.get(Nutrient.CONSTITUTION) != 3 || data.get(Nutrient.LEARNING) != 3) {
                    recoveredLevelsOk = false;
                }
            }
            if (recoveredCount != 5 || !recoveredLevelsOk || firstRecoveredData == null) {
                FoodData rd = firstRecoveredData == null ? FoodData.EMPTY : firstRecoveredData;
                throw new IllegalStateException("Taking 5 baozi back from a Lv3 plate must return 5 Lv3 buns, got count="
                        + recoveredCount + ", strength=" + rd.get(Nutrient.STRENGTH)
                        + ", constitution=" + rd.get(Nutrient.CONSTITUTION)
                        + ", learning=" + rd.get(Nutrient.LEARNING)
                        + ", sidecar=" + PlacedFoodData.getAt(level, pos).packed());
            }
            if (!PlacedFoodData.getAt(level, pos).isEmpty()) {
                throw new IllegalStateException("Taking the final serving should clear the plate's sidecar snapshot");
            }
        } finally {
            Network.setSyncSuppressedForTesting(false);
            PlacedFoodData.remove(level, pos);
            level.setBlockAndUpdate(pos, original);
        }
        EternalSpiceOfNefia.LOGGER.info("[compat-check] KSC plate keeps per-serving data: 5 x Lv3 baozi -> plate Lv3 -> 5 x Lv3 baozi");
    }

    private static void checkCrockpot(MinecraftServer server) {
        ServerLevel level = server.overworld();
        if (level == null) throw new IllegalStateException("Crockpot check needs the overworld");
        Rules rules = RuleManager.current();
        checkLevels(rules, "crockpot", "garlic", Nutrient.LEARNING, 1, Nutrient.STRENGTH, 1);
        checkLevels(rules, "crockpot", "eggplant", Nutrient.LEARNING, 1, Nutrient.CONSTITUTION, 1);
        checkLevels(rules, "crockpot", "corn", Nutrient.LEARNING, 1, Nutrient.DEXTERITY, 1);
        checkLevels(rules, "crockpot", "asparagus", Nutrient.LEARNING, 1, Nutrient.PERCEPTION, 1);
        checkLevels(rules, "crockpot", "onion", Nutrient.LEARNING, 1, Nutrient.STRENGTH, 1);
        checkLevels(rules, "crockpot", "tomato", Nutrient.LEARNING, 3);
        checkLevels(rules, "crockpot", "pepper", Nutrient.LEARNING, 1, Nutrient.MAGIC, 1);

        var recipes = level.getRecipeManager().getAllRecipesFor(CrockPotRecipes.CROCK_POT_COOKING_RECIPE_TYPE.get());
        if (recipes.isEmpty()) throw new IllegalStateException("Crockpot cooking recipes were not loaded");
        CrockPotCookingRecipe recipe = recipes.get(0);
        List<ItemStack> inputs = List.of(new ItemStack(Items.CARROT), new ItemStack(Items.BEEF),
                new ItemStack(Items.SUGAR), new ItemStack(Items.APPLE));
        CrockPotCookingRecipe.Wrapper wrapper = new CrockPotCookingRecipe.Wrapper(inputs, null, 1);
        ItemStack output = assembleRecipe(recipe, wrapper, level.registryAccess());
        if (output.isEmpty()) throw new IllegalStateException("Crockpot sample recipe returned an empty dish");
        FoodData data = ModComponents.get(output);
        if (data == null || data.isEmpty() || data.get(Nutrient.STRENGTH) != 3 || data.get(Nutrient.CONSTITUTION) != 2
                || data.get(Nutrient.PERCEPTION) != 1 || data.get(Nutrient.LEARNING) != 1
                || data.get(Nutrient.MAGIC) != 4 || data.get(Nutrient.CHARISMA) != 1) {
            throw new IllegalStateException("Crockpot dish did not combine all four ingredient snapshots");
        }
        EternalSpiceOfNefia.LOGGER.info("[compat-check] Crockpot crops and four-slot cooking recipe snapshot passed");
    }

    private static void checkPlacedFoodHooks(MinecraftServer server) {
        ServerLevel level = server.overworld();
        if (level == null) throw new IllegalStateException("Placed-food checks need the overworld");
        FakePlayer player = FakePlayerFactory.getMinecraft(level);
        BlockPos pos = level.getSharedSpawnPos().above(20);
        BlockState original = level.getBlockState(pos);
        Network.setSyncSuppressedForTesting(true);
        try {
            FoodData marker = FoodData.builder().set(Nutrient.DEXTERITY, 2).build();

            // KSC plate: an empty hand receives one baozi with the plate's snapshot.
            Block plate = block("kaleidoscope_cookery", "baozi_plate");
            level.setBlockAndUpdate(pos, plate.defaultBlockState());
            PlacedFoodData.put(level, pos, marker);
            resetFakePlayer(player);
            InteractionResult plateResult = level.getBlockState(pos).use(level, player,
                    InteractionHand.MAIN_HAND, hit(pos));
            if (!plateResult.consumesAction()) throw new IllegalStateException("KSC plate interaction did not succeed");
            assertStored("KSC plate serving", findItem(player, item("kaleidoscope_cookery", "baozi")), marker);

            // KSC stackable block: taking the final bamboo-tube rice returns it with data and clears the sidecar.
            Block stackable = block("kaleidoscope_cookery", "bamboo_tube_rice");
            level.setBlockAndUpdate(pos, stackable.defaultBlockState());
            PlacedFoodData.put(level, pos, marker);
            resetFakePlayer(player);
            InteractionResult stackResult = level.getBlockState(pos).use(level, player,
                    InteractionHand.MAIN_HAND, hit(pos));
            if (!stackResult.consumesAction()) throw new IllegalStateException("KSC stackable interaction did not succeed");
            assertStored("KSC stackable serving", findItem(player, item("kaleidoscope_cookery", "bamboo_tube_rice")), marker);
            if (!level.getBlockState(pos).isAir() || !PlacedFoodData.getAt(level, pos).isEmpty()) {
                throw new IllegalStateException("KSC stackable last take should remove both the block and its sidecar entry");
            }

            // KSC candied skewer stack: taking one item preserves the placed snapshot.
            Block skewerBlock = block("kaleidoscope_cookery", "candied_glow_berry_skewer_upright");
            level.setBlockAndUpdate(pos, skewerBlock.defaultBlockState());
            PlacedFoodData.put(level, pos, marker);
            resetFakePlayer(player);
            InteractionResult skewerResult = level.getBlockState(pos).use(level, player,
                    InteractionHand.MAIN_HAND, hit(pos));
            if (!skewerResult.consumesAction()) throw new IllegalStateException("KSC candied-skewer interaction did not succeed");
            assertStored("KSC candied skewer serving",
                    findItem(player, item("kaleidoscope_cookery", "candied_glow_berry_skewer")), marker);
            if (!level.getBlockState(pos).isAir() || !PlacedFoodData.getAt(level, pos).isEmpty()) {
                throw new IllegalStateException("KSC candied last take should remove both the block and its sidecar entry");
            }

            // FD stuffed-pumpkin feast: a bowl serving carries the placed snapshot.
            Block feast = block("farmersdelight", "stuffed_pumpkin_block");
            level.setBlockAndUpdate(pos, feast.defaultBlockState());
            PlacedFoodData.put(level, pos, marker);
            resetFakePlayer(player);
            // An already-stamped serving in the inventory must be merged with, not duplicated
            // into a second data-less stack. Put one in a backpack slot so the bowl stays in hand.
            ItemStack existingServing = new ItemStack(item("farmersdelight", "stuffed_pumpkin"));
            ModComponents.set(existingServing, marker);
            player.getInventory().setItem(10, existingServing);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOWL));
            InteractionResult feastResult = level.getBlockState(pos).use(level,
                    player, InteractionHand.MAIN_HAND, hit(pos));
            if (!feastResult.consumesAction()) throw new IllegalStateException("FD feast interaction did not succeed");
            ItemStack mergedServing = findItem(player, item("farmersdelight", "stuffed_pumpkin"));
            assertStored("FD feast serving merged with existing stamped serving", mergedServing, marker);
            if (mergedServing.getCount() != 2) {
                throw new IllegalStateException("FD feast serving should merge with the existing stamped serving, got count="
                        + mergedServing.getCount());
            }

            // FD pie direct bite uses the placed snapshot for the actual hunger delta.
            Block pie = block("farmersdelight", "apple_pie");
            level.setBlockAndUpdate(pos, pie.defaultBlockState());
            PlacedFoodData.put(level, pos, FoodData.builder().set(Nutrient.STRENGTH, 1).build());
            resetFakePlayer(player);
            player.getFoodData().setFoodLevel(10);
            long[] pieBefore = PlayerNutrition.getPoints(player);
            InteractionResult pieResult = level.getBlockState(pos).use(level, player, InteractionHand.MAIN_HAND, hit(pos));
            if (!pieResult.consumesAction()) throw new IllegalStateException("FD pie direct bite did not succeed");
            long[] pieAfter = PlayerNutrition.getPoints(player);
            if (pieAfter[Nutrient.STRENGTH.ordinal()] <= pieBefore[Nutrient.STRENGTH.ordinal()]) {
                throw new IllegalStateException("FD pie direct bite did not award stored Strength data");
            }
            if (GourmetProgress.getCount(player) != 1) {
                throw new IllegalStateException("FD pie direct bite should count its slice item for gourmet progress");
            }

            // KSC food-bite block direct eating uses the same stored snapshot path.
            Block foodBite = block("kaleidoscope_cookery", "slime_ball_meal");
            level.setBlockAndUpdate(pos, foodBite.defaultBlockState());
            PlacedFoodData.put(level, pos, FoodData.builder().set(Nutrient.STRENGTH, 1).build());
            resetFakePlayer(player);
            player.getFoodData().setFoodLevel(10);
            long[] biteBefore = PlayerNutrition.getPoints(player);
            InteractionResult biteResult = level.getBlockState(pos).use(level, player, InteractionHand.MAIN_HAND, hit(pos));
            if (!biteResult.consumesAction()) throw new IllegalStateException("KSC food-bite direct eat did not succeed");
            long[] biteAfter = PlayerNutrition.getPoints(player);
            if (biteAfter[Nutrient.STRENGTH.ordinal()] <= biteBefore[Nutrient.STRENGTH.ordinal()]) {
                throw new IllegalStateException("KSC food-bite direct eat did not award stored Strength data");
            }
            if (GourmetProgress.getCount(player) != 1) {
                throw new IllegalStateException("KSC food-bite direct eat should count its food item for gourmet progress");
            }
        } finally {
            Network.setSyncSuppressedForTesting(false);
            PlacedFoodData.remove(level, pos);
            level.setBlockAndUpdate(pos, original);
        }
        EternalSpiceOfNefia.LOGGER.info("[compat-check] placed-food retrieval/eating hooks passed for KSC plate, stackable, skewer, food-bite and FD feast/pie");
    }

    private static void checkActualFoodBlockPlacement(MinecraftServer server) {
        ServerLevel level = server.overworld();
        if (level == null) throw new IllegalStateException("Placement check needs the overworld");
        BlockPos pos = level.getSharedSpawnPos().above(23);
        BlockPos floorPos = pos.below();
        BlockState originalPos = level.getBlockState(pos);
        BlockState originalFloor = level.getBlockState(floorPos);
        Network.setSyncSuppressedForTesting(true);
        try {
            level.setBlockAndUpdate(floorPos, Blocks.STONE.defaultBlockState());
            FoodData marker = FoodData.builder().set(Nutrient.DEXTERITY, 2).build();
            FakePlayer player = FakePlayerFactory.getMinecraft(level);
            for (String[] target : new String[][]{
                    {"farmersdelight", "stuffed_pumpkin_block"},
                    {"kaleidoscope_cookery", "baozi_plate"}}) {
                level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                PlacedFoodData.remove(level, pos);
                resetFakePlayer(player);
                ItemStack held = new ItemStack(item(target[0], target[1]));
                ModComponents.set(held, marker);
                player.setItemInHand(InteractionHand.MAIN_HAND, held);
                BlockHitResult placeHit = new BlockHitResult(Vec3.atCenterOf(floorPos), Direction.UP, floorPos, false);
                InteractionResult placedResult = held.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, placeHit));
                BlockState placedState = level.getBlockState(pos);
                FoodData stored = PlacedFoodData.getAt(level, pos);
                if (!placedResult.consumesAction() || placedState.isAir() || !marker.equals(stored)) {
                    throw new IllegalStateException("Actual placement of " + target[0] + ":" + target[1]
                            + " lost snapshot: result=" + placedResult + ", block=" + placedState
                            + ", heldCount=" + held.getCount() + ", stored=" + stored.packed());
                }
                // Exercise the actual player interaction after a real useOn placement, not just the
                // direct sidecar lookup above.
                BlockHitResult servingHit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
                if (target[1].equals("stuffed_pumpkin_block")) {
                    resetFakePlayer(player);
                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOWL));
                    InteractionResult take = placedState.use(level, player, InteractionHand.MAIN_HAND, servingHit);
                    if (!take.consumesAction()) throw new IllegalStateException("Placed stuffed pumpkin serving did not succeed");
                    ItemStack servedPumpkin = findItem(player, item("farmersdelight", "stuffed_pumpkin"));
                    assertStored("actual-useOn stuffed pumpkin serving", servedPumpkin, marker);
                    eatServedAndAssert(level, player, servedPumpkin);
                } else {
                    resetFakePlayer(player);
                    player.getInventory().selected = 1;
                    InteractionResult take = placedState.use(level, player, InteractionHand.MAIN_HAND, servingHit);
                    if (!take.consumesAction()) throw new IllegalStateException("Placed baozi plate serving did not succeed");
                    ItemStack servedBaozi = findItem(player, item("kaleidoscope_cookery", "baozi"));
                    assertStored("actual-useOn baozi plate serving", servedBaozi, marker);
                    eatServedAndAssert(level, player, servedBaozi);
                }
            }

            // Creative players do not shrink the held stack on placement. This was the reported
            // path (old creative test world): the old shrink hook never ran, so no snapshot was
            // saved even though the crafted block item itself had NBT.
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            PlacedFoodData.remove(level, pos);
            resetFakePlayer(player);
            player.getAbilities().instabuild = true;
            try {
                ItemStack creativeHeld = new ItemStack(item("farmersdelight", "stuffed_pumpkin_block"));
                ModComponents.set(creativeHeld, marker);
                player.setItemInHand(InteractionHand.MAIN_HAND, creativeHeld);
                BlockHitResult placeHit = new BlockHitResult(Vec3.atCenterOf(floorPos), Direction.UP, floorPos, false);
                InteractionResult creativePlaced = creativeHeld.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, placeHit));
                if (!creativePlaced.consumesAction() || !marker.equals(PlacedFoodData.getAt(level, pos))) {
                    throw new IllegalStateException("Creative placement lost stuffed pumpkin snapshot: result="
                            + creativePlaced + ", block=" + level.getBlockState(pos)
                            + ", heldCount=" + creativeHeld.getCount()
                            + ", stored=" + PlacedFoodData.getAt(level, pos).packed());
                }
            } finally {
                player.getAbilities().instabuild = false;
            }
            resetFakePlayer(player);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOWL));
            InteractionResult creativeTake = level.getBlockState(pos).use(level, player, InteractionHand.MAIN_HAND, hit(pos));
            if (!creativeTake.consumesAction()) throw new IllegalStateException("Creative-placed stuffed pumpkin serving failed");
            ItemStack creativeServed = findItem(player, item("farmersdelight", "stuffed_pumpkin"));
            assertStored("creative-placed stuffed pumpkin serving", creativeServed, marker);
            eatServedAndAssert(level, player, creativeServed);
        } finally {
            Network.setSyncSuppressedForTesting(false);
            PlacedFoodData.remove(level, pos);
            level.setBlockAndUpdate(pos, originalPos);
            level.setBlockAndUpdate(floorPos, originalFloor);
        }
        EternalSpiceOfNefia.LOGGER.info("[compat-check] actual BlockItem placement captured FD stuffed pumpkin and KSC baozi plate snapshots in survival and creative");
    }

    /** Eats a portion just taken from a placed block and confirms its snapshot actually awarded points. */
    private static void eatServedAndAssert(ServerLevel level, FakePlayer player, ItemStack served) {
        if (served.isEmpty()) throw new IllegalStateException("Cannot eat an empty served portion");
        player.getInventory().selected = 8;
        player.setItemInHand(InteractionHand.MAIN_HAND, served.copy());
        player.getFoodData().setFoodLevel(10);
        long[] before = PlayerNutrition.getPoints(player);
        player.getMainHandItem().finishUsingItem(level, player);
        long[] after = PlayerNutrition.getPoints(player);
        if (after[Nutrient.DEXTERITY.ordinal()] <= before[Nutrient.DEXTERITY.ordinal()]) {
            throw new IllegalStateException("Eating served " + served.getItem() + " did not award placed Dexterity data");
        }
    }

    /** Non-edible KSC intermediates must carry snapshots into the next cooking step. */
    private static void checkIntermediateCarriers() {
        Item kscRice = item("kaleidoscope_cookery", "rice");
        Item rawZongziItem = item("kaleidoscope_cookery", "raw_zongzi");
        if (!FoodStacks.isFoodCarrier(new ItemStack(rawZongziItem))) {
            throw new IllegalStateException("raw_zongzi must be a tagged food carrier");
        }
        ItemStack rawZongzi = new ItemStack(rawZongziItem);
        FoodStacks.stampFromSlots(rawZongzi, List.of(new ItemStack(kscRice), new ItemStack(Items.LILY_PAD)));
        FoodData zongziData = ModComponents.get(rawZongzi);
        if (zongziData == null || zongziData.get(Nutrient.PERCEPTION) != 1) {
            throw new IllegalStateException("raw zongzi should carry rice's Perception 1 snapshot");
        }
        ItemStack cookedZongzi = new ItemStack(item("kaleidoscope_cookery", "zongzi"));
        FoodStacks.stampFromSlots(cookedZongzi, List.of(rawZongzi));
        if (!zongziData.equals(ModComponents.get(cookedZongzi))) {
            throw new IllegalStateException("cooked zongzi should inherit the raw zongzi snapshot");
        }

        ItemStack rawBamboo = new ItemStack(item("kaleidoscope_cookery", "raw_bamboo_tube_rice"));
        FoodStacks.stampFromSlots(rawBamboo, List.of(new ItemStack(Items.BAMBOO), new ItemStack(kscRice),
                new ItemStack(Items.BEEF)));
        FoodData bambooData = ModComponents.get(rawBamboo);
        if (bambooData == null || bambooData.get(Nutrient.PERCEPTION) != 1
                || bambooData.get(Nutrient.STRENGTH) != 3 || bambooData.get(Nutrient.CONSTITUTION) != 2) {
            throw new IllegalStateException("raw bamboo-tube rice should combine rice and beef snapshots");
        }
        ItemStack cookedBamboo = new ItemStack(item("kaleidoscope_cookery", "bamboo_tube_rice"));
        FoodStacks.stampFromSlots(cookedBamboo, List.of(rawBamboo));
        if (!bambooData.equals(ModComponents.get(cookedBamboo))) {
            throw new IllegalStateException("bamboo-tube rice should inherit the raw bamboo snapshot");
        }

        ItemStack stuffed = new ItemStack(item("kaleidoscope_cookery", "stuffed_dough_food"));
        FoodStacks.stampFromSlots(stuffed, List.of(new ItemStack(item("kaleidoscope_cookery", "raw_dough")),
                new ItemStack(Items.CARROT), new ItemStack(Items.BEEF)));
        if (ModComponents.get(stuffed).isEmpty()) {
            throw new IllegalStateException("stuffed_dough_food must carry its multi-ingredient snapshot");
        }
        ItemStack steamed = new ItemStack(item("kaleidoscope_cookery", "baozi"));
        FoodStacks.stampFromSlots(steamed, List.of(stuffed));
        if (!ModComponents.get(stuffed).equals(ModComponents.get(steamed))) {
            throw new IllegalStateException("baozi should inherit the stuffed_dough_food snapshot");
        }
        if (!FoodStacks.isFoodCarrier(new ItemStack(item("kaleidoscope_cookery", "baozi_plate")))
                || !FoodStacks.isFoodCarrier(new ItemStack(item("farmersdelight", "stuffed_pumpkin_block")))) {
            throw new IllegalStateException("placeable meal items must be tagged food carriers");
        }
        EternalSpiceOfNefia.LOGGER.info("[compat-check] non-edible intermediate carriers passed for raw_zongzi, raw_bamboo_tube_rice and stuffed_dough_food");
    }

    private static void resetFakePlayer(FakePlayer player) {
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        player.getPersistentData().remove(EternalSpiceOfNefia.MOD_ID);
        GourmetProgress.clear(player);
        player.getFoodData().setFoodLevel(20);
    }

    private static BlockHitResult hit(BlockPos pos) {
        return new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
    }

    private static Block block(String namespace, String path) {
        return BuiltInRegistries.BLOCK.getOptional(new ResourceLocation(namespace, path)).orElseThrow();
    }

    private static Item item(String namespace, String path) {
        return BuiltInRegistries.ITEM.getOptional(new ResourceLocation(namespace, path)).orElseThrow();
    }

    private static ItemStack findItem(FakePlayer player, Item item) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(item)) return stack;
        }
        return ItemStack.EMPTY;
    }

    private static void assertStored(String label, ItemStack stack, FoodData expected) {
        if (stack.isEmpty()) throw new IllegalStateException(label + ": produced item is missing");
        FoodData actual = ModComponents.get(stack);
        if (!expected.equals(actual)) throw new IllegalStateException(label + ": snapshot was not restored");
    }

    private static void checkRecipeStamping(MinecraftServer server) {
        // Farmer's Delight cooking pot (first six slots are consumed ingredient slots).
        ItemStackHandler potHandler = new ItemStackHandler(9);
        potHandler.setStackInSlot(0, new ItemStack(Items.CARROT));
        potHandler.setStackInSlot(1, new ItemStack(Items.BEEF));
        CookingPotRecipe fdPot = new CookingPotRecipe(
                new ResourceLocation(EternalSpiceOfNefia.MOD_ID, "compat_check_fd_pot"), "compat_check", null,
                NonNullList.of(Ingredient.EMPTY, Ingredient.of(Items.CARROT), Ingredient.of(Items.BEEF)),
                new ItemStack(Items.BAKED_POTATO), ItemStack.EMPTY, 0.0F, 20);
        ItemStack fdOutput = assembleRecipe(fdPot, new RecipeWrapper(potHandler), server.registryAccess());
        assertFood("Farmer's Delight cooking pot", fdOutput);

        // The same path must also stamp inedible block-item dishes, e.g. stuffed pumpkin block.
        CookingPotRecipe stuffedRecipe = server.getRecipeManager().getAllRecipesFor(ModRecipeTypes.COOKING.get())
                .stream().filter(r -> r.getResultItem(server.registryAccess())
                        .is(item("farmersdelight", "stuffed_pumpkin_block"))).findFirst().orElseThrow();
        ItemStackHandler stuffedHandler = new ItemStackHandler(9);
        stuffedHandler.setStackInSlot(0, new ItemStack(Items.CARROT));
        stuffedHandler.setStackInSlot(1, new ItemStack(Items.BEEF));
        ItemStack stuffedOutput = stuffedRecipe.assemble(new RecipeWrapper(stuffedHandler), server.registryAccess());
        assertFood("Farmer's Delight actual stuffed pumpkin block recipe", stuffedOutput);

        // Kaleidoscope BaseRecipe default assemble (covers wok/stockpot/flexible variants).
        PotRecipe kscPot = new PotRecipe(new ResourceLocation(EternalSpiceOfNefia.MOD_ID, "compat_check_pot"), 20, 0,
                Ingredient.EMPTY, List.of(Ingredient.of(Items.CARROT), Ingredient.of(Items.BEEF)),
                new ItemStack(Items.BAKED_POTATO));
        SimpleContainer kscInput = new SimpleContainer(new ItemStack(Items.CARROT), new ItemStack(Items.BEEF));
        ItemStack kscOutput = assembleRecipe(kscPot, kscInput, server.registryAccess());
        assertFood("Kaleidoscope pot", kscOutput);

        // Kaleidoscope steamer goes through vanilla SingleItemRecipe.assemble.
        SteamerRecipe steamer = new SteamerRecipe(new ResourceLocation(EternalSpiceOfNefia.MOD_ID, "compat_check_steamer"),
                Ingredient.of(Items.CARROT), new ItemStack(Items.BAKED_POTATO), 20);
        ItemStack steamerOutput = assembleRecipe(steamer, new SimpleContainer(new ItemStack(Items.CARROT)),
                server.registryAccess());
        FoodData single = ModComponents.get(steamerOutput);
        if (single == null || single.isEmpty() || single.get(Nutrient.STRENGTH) != 0
                || single.get(Nutrient.CONSTITUTION) != 0
                || single.get(Nutrient.PERCEPTION) != 1 || single.get(Nutrient.LEARNING) != 1) {
            throw new IllegalStateException("Kaleidoscope steamer should only inherit the single carrot's data");
        }

        // Tavern shaker is a third-party custom Recipe implementation.
        ShakerRecipe shaker = new ShakerRecipe(
                new ResourceLocation(EternalSpiceOfNefia.MOD_ID, "compat_check_shaker"),
                NonNullList.of(Ingredient.EMPTY, Ingredient.of(Items.CARROT), Ingredient.of(Items.BEEF)),
                new ItemStack(Items.BAKED_POTATO), Int2ObjectMaps.emptyMap());
        SimpleContainer tavernInput = new SimpleContainer(new ItemStack(Items.CARROT), new ItemStack(Items.BEEF));
        ItemStack tavernOutput = assembleRecipe(shaker, tavernInput, server.registryAccess());
        assertFood("Kaleidoscope Tavern shaker", tavernOutput);
        EternalSpiceOfNefia.LOGGER.info("[compat-check] recipe stamping passed for Farmer's Delight, Kaleidoscope Cookery and Tavern");
    }

    private static FoodData assertFood(String label, ItemStack output) {
        FoodData data = ModComponents.get(output);
        if (data == null || data.isEmpty()) throw new IllegalStateException(label + ": missing dynamic food data");
        if (data.get(Nutrient.STRENGTH) != 3 || data.get(Nutrient.CONSTITUTION) != 2
                || data.get(Nutrient.PERCEPTION) != 1 || data.get(Nutrient.LEARNING) != 1) {
            throw new IllegalStateException(label + ": unexpected combined data " + data.packed());
        }
        return data;
    }

    /**
     * Calls the recipe's assemble through either its production-jar bridge name or its
     * official-mapped name, so this developer check works with raw SRG jars and deobfuscated jars.
     */
    private static ItemStack assembleRecipe(Object recipe, Container input, RegistryAccess access) {
        for (String name : new String[]{"assemble", "m_5874_"}) {
            try {
                Method method = recipe.getClass().getMethod(name, Container.class, RegistryAccess.class);
                if (Modifier.isAbstract(method.getModifiers())) continue;
                return (ItemStack) method.invoke(recipe, input, access);
            } catch (NoSuchMethodException ignored) {
                // try the other namespace's name
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Could not invoke " + name + " on " + recipe.getClass().getName(), error);
            }
        }
        throw new IllegalStateException("No assemble method found on " + recipe.getClass().getName());
    }
}
