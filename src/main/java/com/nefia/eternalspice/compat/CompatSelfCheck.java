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
import com.sihenzhang.crockpot.recipe.ModRecipes;
import com.sihenzhang.crockpot.recipe.cooking.CrockPotCookingRecipe;
import com.nefia.eternalspice.config.RuleManager;
import com.nefia.eternalspice.config.Rules;
import com.nefia.eternalspice.config.FoodRule;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.container.SimpleInput;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.container.StockpotInput;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.List;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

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
            if (stack.get(DataComponents.FOOD) == null) continue;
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
                ResourceLocation.fromNamespaceAndPath(namespace, path)).orElseThrow();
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
        StockpotRecipe recipe = new StockpotRecipe(List.of(Ingredient.of(Items.CARROT)), ModSoupBases.MILK,
                new ItemStack(Items.BAKED_POTATO), 20, Ingredient.EMPTY, StockpotVisuals.DEFAULT, false);
        StockpotInput input = new StockpotInput(List.of(new ItemStack(Items.CARROT)), ModSoupBases.MILK);
        FoodData data = recipe.assemble(input, server.registryAccess()).get(ModComponents.FOOD_NATURES.get());
        int[] expected = {1, 1, 1, 2, 2, 0, 1, 1};
        if (data == null) throw new IllegalStateException("Milk stockpot output has no food data");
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
                    ResourceLocation.fromNamespaceAndPath("kaleidoscope_cookery", "candied_glow_berry_skewer")).orElseThrow();
            ItemStack assembled = new ItemStack(candied);
            assembled.set(ModComponents.FOOD_NATURES.get(), FoodData.builder().set(Nutrient.MAGIC, 3).build());
            resultField.set(pot, assembled);
            Item carrierItem = BuiltInRegistries.ITEM.getOptional(
                    ResourceLocation.fromNamespaceAndPath("kaleidoscope_cookery", "glow_berry_skewer")).orElseThrow();
            ItemStack carrier = new ItemStack(carrierItem);
            carrier.set(ModComponents.FOOD_NATURES.get(),
                    FoodData.builder().set(Nutrient.MAGIC, 1).set(Nutrient.CHARISMA, 1).build());
            Method getSyrup = StockpotBlockEntity.class.getDeclaredMethod("getSyrupResult", Level.class, ItemStack.class);
            getSyrup.setAccessible(true);
            ItemStack result = (ItemStack) getSyrup.invoke(pot, level, carrier);
            FoodData data = result.get(ModComponents.FOOD_NATURES.get());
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
                bun.set(ModComponents.FOOD_NATURES.get(), lv3);
                inputs.add(bun);
            }
            inputs.add(new ItemStack(Items.BOWL));
            ItemStack plate = new ItemStack(item("kaleidoscope_cookery", "baozi_plate"));
            FoodStacks.stampFromSlots(plate, inputs);
            FoodData plateData = plate.get(ModComponents.FOOD_NATURES.get());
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
                level.getBlockState(pos).useItemOn(ItemStack.EMPTY, level, player, InteractionHand.MAIN_HAND, hit);
            }
            ItemStack recovered = findItem(player, item("kaleidoscope_cookery", "baozi"));
            FoodData recoveredData = recovered.get(ModComponents.FOOD_NATURES.get());
            if (recovered.isEmpty() || recovered.getCount() != 5 || recoveredData == null
                    || recoveredData.get(Nutrient.STRENGTH) != 3 || recoveredData.get(Nutrient.CONSTITUTION) != 3
                    || recoveredData.get(Nutrient.LEARNING) != 3) {
                throw new IllegalStateException("Taking 5 baozi back from a Lv3 plate must return 5 Lv3 buns, not five Lv15 buns");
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

        var holders = level.getRecipeManager().getAllRecipesFor(ModRecipes.CROCK_POT_COOKING_RECIPE_TYPE.get());
        if (holders.isEmpty()) throw new IllegalStateException("Crockpot cooking recipes were not loaded");
        CrockPotCookingRecipe recipe = holders.get(0).value();
        List<ItemStack> inputs = List.of(new ItemStack(Items.CARROT), new ItemStack(Items.BEEF),
                new ItemStack(Items.SUGAR), new ItemStack(Items.APPLE));
        CrockPotCookingRecipe.Wrapper wrapper = new CrockPotCookingRecipe.Wrapper(inputs, null, 1);
        ItemStack output = recipe.assemble(wrapper, level.registryAccess());
        if (output.isEmpty()) throw new IllegalStateException("Crockpot sample recipe returned an empty dish");
        FoodData data = output.get(ModComponents.FOOD_NATURES.get());
        if (data == null || data.get(Nutrient.STRENGTH) != 3 || data.get(Nutrient.CONSTITUTION) != 2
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
            ItemInteractionResult plateResult = level.getBlockState(pos).useItemOn(ItemStack.EMPTY, level, player,
                    InteractionHand.MAIN_HAND, hit(pos));
            if (!plateResult.consumesAction()) throw new IllegalStateException("KSC plate interaction did not succeed");
            assertStored("KSC plate serving", findItem(player, item("kaleidoscope_cookery", "baozi")), marker);

            // KSC stackable block: taking the final bamboo-tube rice returns it with data and clears the sidecar.
            Block stackable = block("kaleidoscope_cookery", "bamboo_tube_rice");
            level.setBlockAndUpdate(pos, stackable.defaultBlockState());
            PlacedFoodData.put(level, pos, marker);
            resetFakePlayer(player);
            ItemInteractionResult stackResult = level.getBlockState(pos).useItemOn(ItemStack.EMPTY, level, player,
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
            ItemInteractionResult skewerResult = level.getBlockState(pos).useItemOn(ItemStack.EMPTY, level, player,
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
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOWL));
            ItemInteractionResult feastResult = level.getBlockState(pos).useItemOn(player.getMainHandItem(), level,
                    player, InteractionHand.MAIN_HAND, hit(pos));
            if (!feastResult.consumesAction()) throw new IllegalStateException("FD feast interaction did not succeed");
            assertStored("FD feast serving", findItem(player, item("farmersdelight", "stuffed_pumpkin")), marker);

            // FD pie direct bite uses the placed snapshot for the actual hunger delta.
            Block pie = block("farmersdelight", "apple_pie");
            level.setBlockAndUpdate(pos, pie.defaultBlockState());
            PlacedFoodData.put(level, pos, FoodData.builder().set(Nutrient.STRENGTH, 1).build());
            resetFakePlayer(player);
            player.getFoodData().setFoodLevel(10);
            long[] pieBefore = PlayerNutrition.getPoints(player);
            InteractionResult pieResult = level.getBlockState(pos).useWithoutItem(level, player, hit(pos));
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
            InteractionResult biteResult = level.getBlockState(pos).useWithoutItem(level, player, hit(pos));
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

    /** Non-edible KSC intermediates must carry snapshots into the next cooking step. */
    private static void checkIntermediateCarriers() {
        Item kscRice = item("kaleidoscope_cookery", "rice");
        Item rawZongziItem = item("kaleidoscope_cookery", "raw_zongzi");
        if (!FoodStacks.isFoodCarrier(new ItemStack(rawZongziItem))) {
            throw new IllegalStateException("raw_zongzi must be a tagged food carrier");
        }
        ItemStack rawZongzi = new ItemStack(rawZongziItem);
        FoodStacks.stampFromSlots(rawZongzi, List.of(new ItemStack(kscRice), new ItemStack(Items.LILY_PAD)));
        FoodData zongziData = rawZongzi.get(ModComponents.FOOD_NATURES.get());
        if (zongziData == null || zongziData.get(Nutrient.PERCEPTION) != 1) {
            throw new IllegalStateException("raw zongzi should carry rice's Perception 1 snapshot");
        }
        ItemStack cookedZongzi = new ItemStack(item("kaleidoscope_cookery", "zongzi"));
        FoodStacks.stampFromSlots(cookedZongzi, List.of(rawZongzi));
        if (!zongziData.equals(cookedZongzi.get(ModComponents.FOOD_NATURES.get()))) {
            throw new IllegalStateException("cooked zongzi should inherit the raw zongzi snapshot");
        }

        ItemStack rawBamboo = new ItemStack(item("kaleidoscope_cookery", "raw_bamboo_tube_rice"));
        FoodStacks.stampFromSlots(rawBamboo, List.of(new ItemStack(Items.BAMBOO), new ItemStack(kscRice),
                new ItemStack(Items.BEEF)));
        FoodData bambooData = rawBamboo.get(ModComponents.FOOD_NATURES.get());
        if (bambooData == null || bambooData.get(Nutrient.PERCEPTION) != 1
                || bambooData.get(Nutrient.STRENGTH) != 3 || bambooData.get(Nutrient.CONSTITUTION) != 2) {
            throw new IllegalStateException("raw bamboo-tube rice should combine rice and beef snapshots");
        }
        ItemStack cookedBamboo = new ItemStack(item("kaleidoscope_cookery", "bamboo_tube_rice"));
        FoodStacks.stampFromSlots(cookedBamboo, List.of(rawBamboo));
        if (!bambooData.equals(cookedBamboo.get(ModComponents.FOOD_NATURES.get()))) {
            throw new IllegalStateException("bamboo-tube rice should inherit the raw bamboo snapshot");
        }

        ItemStack stuffed = new ItemStack(item("kaleidoscope_cookery", "stuffed_dough_food"));
        FoodStacks.stampFromSlots(stuffed, List.of(new ItemStack(item("kaleidoscope_cookery", "raw_dough")),
                new ItemStack(Items.CARROT), new ItemStack(Items.BEEF)));
        if (stuffed.get(ModComponents.FOOD_NATURES.get()) == null) {
            throw new IllegalStateException("stuffed_dough_food must carry its multi-ingredient snapshot");
        }
        ItemStack steamed = new ItemStack(item("kaleidoscope_cookery", "baozi"));
        FoodStacks.stampFromSlots(steamed, List.of(stuffed));
        if (!stuffed.get(ModComponents.FOOD_NATURES.get()).equals(steamed.get(ModComponents.FOOD_NATURES.get()))) {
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
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(namespace, path)).orElseThrow();
    }

    private static Item item(String namespace, String path) {
        return BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath(namespace, path)).orElseThrow();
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
        FoodData actual = stack.get(ModComponents.FOOD_NATURES.get());
        if (!expected.equals(actual)) throw new IllegalStateException(label + ": snapshot was not restored");
    }

    private static void checkRecipeStamping(MinecraftServer server) {
        // Farmer's Delight cooking pot (first six slots are consumed ingredient slots).
        ItemStackHandler potHandler = new ItemStackHandler(9);
        potHandler.setStackInSlot(0, new ItemStack(Items.CARROT));
        potHandler.setStackInSlot(1, new ItemStack(Items.BEEF));
        CookingPotRecipe fdPot = new CookingPotRecipe("compat_check", null,
                NonNullList.of(Ingredient.EMPTY, Ingredient.of(Items.CARROT), Ingredient.of(Items.BEEF)),
                new ItemStack(Items.BAKED_POTATO), ItemStack.EMPTY, 0.0F, 20);
        ItemStack fdOutput = fdPot.assemble(new RecipeWrapper(potHandler), server.registryAccess());
        assertFood("Farmer's Delight cooking pot", fdOutput);

        // Kaleidoscope BaseRecipe default assemble (covers wok/stockpot/flexible variants).
        PotRecipe kscPot = new PotRecipe(20, 0, Ingredient.EMPTY,
                List.of(Ingredient.of(Items.CARROT), Ingredient.of(Items.BEEF)), new ItemStack(Items.BAKED_POTATO));
        SimpleInput kscInput = new SimpleInput(List.of(new ItemStack(Items.CARROT), new ItemStack(Items.BEEF)));
        ItemStack kscOutput = kscPot.assemble(kscInput, server.registryAccess());
        assertFood("Kaleidoscope pot", kscOutput);

        // Kaleidoscope steamer goes through vanilla SingleItemRecipe.assemble.
        SteamerRecipe steamer = new SteamerRecipe(Ingredient.of(Items.CARROT), new ItemStack(Items.BAKED_POTATO), 20);
        ItemStack steamerOutput = steamer.assemble(new SingleRecipeInput(new ItemStack(Items.CARROT)),
                server.registryAccess());
        FoodData single = steamerOutput.get(ModComponents.FOOD_NATURES.get());
        if (single == null || single.get(Nutrient.STRENGTH) != 0 || single.get(Nutrient.CONSTITUTION) != 0
                || single.get(Nutrient.PERCEPTION) != 1 || single.get(Nutrient.LEARNING) != 1) {
            throw new IllegalStateException("Kaleidoscope steamer should only inherit the single carrot's data");
        }

        // Tavern shaker is a third-party custom Recipe implementation.
        ShakerRecipe shaker = new ShakerRecipe(
                NonNullList.of(Ingredient.EMPTY, Ingredient.of(Items.CARROT), Ingredient.of(Items.BEEF)),
                new ItemStack(Items.BAKED_POTATO), Int2ObjectMaps.emptyMap());
        com.github.ysbbbbbb.kaleidoscopetavern.crafting.container.SimpleInput tavernInput =
                new com.github.ysbbbbbb.kaleidoscopetavern.crafting.container.SimpleInput(
                        List.of(new ItemStack(Items.CARROT), new ItemStack(Items.BEEF)));
        ItemStack tavernOutput = shaker.assemble(tavernInput, server.registryAccess());
        assertFood("Kaleidoscope Tavern shaker", tavernOutput);
        EternalSpiceOfNefia.LOGGER.info("[compat-check] recipe stamping passed for Farmer's Delight, Kaleidoscope Cookery and Tavern");
    }

    private static FoodData assertFood(String label, ItemStack output) {
        FoodData data = output.get(ModComponents.FOOD_NATURES.get());
        if (data == null) throw new IllegalStateException(label + ": missing dynamic food data");
        if (data.get(Nutrient.STRENGTH) != 3 || data.get(Nutrient.CONSTITUTION) != 2
                || data.get(Nutrient.PERCEPTION) != 1 || data.get(Nutrient.LEARNING) != 1) {
            throw new IllegalStateException(label + ": unexpected combined data " + data.packed());
        }
        return data;
    }
}
