package com.nefia.eternalspice.recipe;

import com.nefia.eternalspice.EternalSpiceOfNefia;
import com.nefia.eternalspice.config.RuleManager;
import com.nefia.eternalspice.config.Rules;
import com.nefia.eternalspice.core.FoodData;
import com.nefia.eternalspice.core.Nutrient;
import com.nefia.eternalspice.registry.ModComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.CandleCakeBlock;

import java.util.ArrayList;
import java.util.List;

/** Server-side food-data lookup and recipe-output stamping. */
public final class FoodStacks {
    /**
     * Non-edible items which still represent a food carrier: cooking intermediates and
     * placeable meals. Vanilla cake/candle-cake are recognised by block class instead.
     */
    private static final TagKey<Item> FOOD_CARRIERS =
            TagKey.create(Registries.ITEM, EternalSpiceOfNefia.id("food_carriers"));
    /** Presentation plates that are unpacked back into their individual servings. */
    private static final TagKey<Item> SERVING_PLATES =
            TagKey.create(Registries.ITEM, EternalSpiceOfNefia.id("serving_plates"));

    private FoodStacks() {
    }

    public static boolean isFoodCarrier(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        if (stack.get(DataComponents.FOOD) != null) return true;
        if (stack.is(FOOD_CARRIERS)) return true;
        if (stack.getItem() instanceof BlockItem blockItem) {
            return blockItem.getBlock() instanceof CakeBlock || blockItem.getBlock() instanceof CandleCakeBlock;
        }
        return false;
    }

    /** Fixed ingredient table wins; otherwise the stack's own current snapshot is used. */
    public static FoodData effective(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return FoodData.EMPTY;
        FoodData fixed = RuleManager.current().fixedFor(stack);
        if (!fixed.isEmpty()) return fixed;
        return stack.getOrDefault(ModComponents.FOOD_NATURES.get(), FoodData.EMPTY);
    }

    public static boolean hasFixedData(ItemStack stack) {
        return stack != null && !stack.isEmpty() && !RuleManager.current().fixedFor(stack).isEmpty();
    }

    /** Single-item cooking never raises a level; it only copies the ingredient snapshot. */
    public static void stampFromSingle(ItemStack output, ItemStack input) {
        if (output == null || output.isEmpty()) return;
        if (!isFoodCarrier(output)) {
            output.remove(ModComponents.FOOD_NATURES.get());
            return;
        }
        Rules rules = RuleManager.current();
        if (!rules.fixedFor(output).isEmpty()) {
            output.remove(ModComponents.FOOD_NATURES.get());
            return;
        }
        FoodData source = effective(input);
        if (source.isEmpty()) {
            output.remove(ModComponents.FOOD_NATURES.get());
        } else {
            FoodData copy = source.capped(rules.foodLevelCap);
            if (copy.isEmpty()) output.remove(ModComponents.FOOD_NATURES.get());
            else output.set(ModComponents.FOOD_NATURES.get(), copy);
        }
    }

    public static void stampFromRecipeInput(ItemStack output, RecipeInput input) {
        stampFromRecipeInput(output, input, input == null ? 0 : input.size());
    }

    public static void stampFromRecipeInput(ItemStack output, RecipeInput input, int maxSlots) {
        if (output == null || output.isEmpty() || input == null) return;
        int limit = Math.min(Math.max(maxSlots, 0), input.size());
        List<ItemStack> stacks = new ArrayList<>(limit);
        for (int i = 0; i < limit; i++) stacks.add(input.getItem(i));
        stampFromSlots(output, stacks);
    }

    public static void stampFromContainer(ItemStack output, Container container) {
        if (output == null || output.isEmpty() || container == null) return;
        List<ItemStack> stacks = new ArrayList<>(container.getContainerSize());
        for (int i = 0; i < container.getContainerSize(); i++) stacks.add(container.getItem(i));
        stampFromSlots(output, stacks);
    }

    /**
     * Each ingredient slot that actually carries food data (a fixed rule value or a dynamic
     * snapshot) counts as one valid unit; plain carriers without data and empty slots do not.
     * Levels are summed per nutrient only once at least minFoodInputs valid units exist,
     * then capped. Serving plates instead store the per-unit average over the same valid units.
     * Result data is re-read from V(n) only when the dish is eaten.
     */
    public static void stampFromSlots(ItemStack output, Iterable<ItemStack> ingredientStacks) {
        if (output == null || output.isEmpty()) return;
        // Edible dishes and explicitly tagged food carriers (intermediates/placeable meals)
        // may hold dynamic data. Bowls, tools and arbitrary non-food outputs must not.
        if (!isFoodCarrier(output)) {
            output.remove(ModComponents.FOOD_NATURES.get());
            return;
        }
        Rules rules = RuleManager.current();
        if (!rules.fixedFor(output).isEmpty()) {
            // Registered ingredients keep their immutable table forever; no dynamic data is written.
            output.remove(ModComponents.FOOD_NATURES.get());
            return;
        }

        int validUnits = 0;
        List<FoodData> validFoods = new ArrayList<>();
        FoodData.Builder summed = FoodData.builder();
        FoodData.Builder strongest = FoodData.builder();
        FoodData only = null;
        for (ItemStack stack : ingredientStacks) {
            if (stack == null || stack.isEmpty()) continue;
            FoodData data = effective(stack);
            if (data.isEmpty()) continue;
            validUnits++;
            validFoods.add(data);
            if (validUnits == 1) only = data;
            summed.add(data, 1, rules.foodLevelCap);
            for (Nutrient nutrient : Nutrient.ALL) {
                strongest.max(nutrient, data.get(nutrient));
            }
        }

        if (validUnits == 0) {
            output.remove(ModComponents.FOOD_NATURES.get());
            return;
        }
        FoodData result;
        if (output.is(SERVING_PLATES)) {
            // A plate/platter is unpacked into individual food items. Its carried data is the
            // per-serving average, never the sum of every bun/berry used to assemble the plate.
            // The divisor is the same validUnits that produced the numerator: a carrier without
            // any food data must not dilute the average, and data on a non-carrier ingredient
            // must count as one contributing unit instead of being spread over only the carriers.
            result = averageServing(validFoods);
        } else if (validUnits >= rules.minFoodInputs) result = summed.build();
        else if (validUnits == 1) result = only.capped(rules.foodLevelCap);
        else result = strongest.build();
        result = result.capped(rules.foodLevelCap);
        if (result.isEmpty()) output.remove(ModComponents.FOOD_NATURES.get());
        else output.set(ModComponents.FOOD_NATURES.get(), result);
    }

    private static FoodData averageServing(List<FoodData> foods) {
        FoodData.Builder builder = FoodData.builder();
        for (Nutrient nutrient : Nutrient.ALL) {
            long sum = 0L;
            for (FoodData food : foods) sum += food.get(nutrient);
            int average = divideRound(sum, foods.size());
            if (average != 0) builder.set(nutrient, average);
        }
        return builder.build();
    }

    private static int divideRound(long value, int divisor) {
        if (divisor <= 0 || value == 0L) return 0;
        double magnitude = Math.abs((double) value) / divisor;
        int rounded = (int) Math.floor(magnitude + 0.5D);
        return value < 0L ? -rounded : rounded;
    }

    /**
     * Weighted per-serving update when a partially eaten plate is refilled with another item.
     * The weighting uses the same rule as stamping: only an item that actually contributes food
     * data is a valid serving unit. Refilling with an item that has no data must not dilute the
     * stored per-serving average, and the very first data-bearing refill starts a fresh average.
     */
    public static FoodData combineServing(FoodData currentAverage, int currentServings, FoodData incoming) {
        FoodData current = currentAverage == null ? FoodData.EMPTY : currentAverage;
        if (incoming == null || incoming.isEmpty()) return current;
        if (current.isEmpty() || currentServings <= 0) return incoming;
        int newCount = currentServings + 1;
        FoodData.Builder builder = FoodData.builder();
        for (Nutrient nutrient : Nutrient.ALL) {
            long sum = (long) current.get(nutrient) * currentServings + incoming.get(nutrient);
            int average = divideRound(sum, newCount);
            if (average != 0) builder.set(nutrient, average);
        }
        return builder.build();
    }

    /** Applies a snapshot saved on a placed block to one of its produced/dropped items. */
    public static void applyStoredSnapshot(ItemStack output, FoodData stored) {
        if (output == null || output.isEmpty() || !isFoodCarrier(output)) return;
        Rules rules = RuleManager.current();
        if (!rules.fixedFor(output).isEmpty()) {
            output.remove(ModComponents.FOOD_NATURES.get());
            return;
        }
        if (stored == null || stored.isEmpty()) {
            output.remove(ModComponents.FOOD_NATURES.get());
            return;
        }
        FoodData capped = stored.capped(rules.foodLevelCap);
        if (capped.isEmpty()) output.remove(ModComponents.FOOD_NATURES.get());
        else output.set(ModComponents.FOOD_NATURES.get(), capped);
    }
}
