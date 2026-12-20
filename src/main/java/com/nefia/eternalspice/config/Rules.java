package com.nefia.eternalspice.config;

import com.nefia.eternalspice.core.FoodData;
import com.nefia.eternalspice.core.Nutrient;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Immutable, server-authoritative balance snapshot. The same object is sent to clients
 * after joining and after a reload, so the guide can show real values.
 */
public final class Rules {
    public static final int SCHEMA_VERSION = 1;

    public final int foodLevelCap;
    public final int minFoodInputs;
    public final double[] levelValues;
    public final double[] efficiencyThresholds;
    public final double[] efficiencyFactors;
    public final Map<Nutrient, Growth> growth;
    public final List<FoodRule> foodRules;
    public final List<FoodRule> blacklist;
    public final boolean elinDescription;
    public final boolean showIntuitiveDescription;
    public final boolean gourmetSystem;

    public Rules(int foodLevelCap, int minFoodInputs, double[] levelValues,
                 double[] efficiencyThresholds, double[] efficiencyFactors,
                 Map<Nutrient, Growth> growth, List<FoodRule> foodRules, List<FoodRule> blacklist) {
        this(foodLevelCap, minFoodInputs, levelValues, efficiencyThresholds, efficiencyFactors,
                growth, foodRules, blacklist, true, false, true);
    }

    public Rules(int foodLevelCap, int minFoodInputs, double[] levelValues,
                 double[] efficiencyThresholds, double[] efficiencyFactors,
                 Map<Nutrient, Growth> growth, List<FoodRule> foodRules, List<FoodRule> blacklist,
                 boolean elinDescription, boolean showIntuitiveDescription, boolean gourmetSystem) {
        this.foodLevelCap = Math.max(0, Math.min(foodLevelCap, FoodData.MAX_LEVEL));
        this.minFoodInputs = Math.max(1, minFoodInputs);
        this.levelValues = Arrays.copyOf(levelValues, levelValues.length);
        this.efficiencyThresholds = Arrays.copyOf(efficiencyThresholds, efficiencyThresholds.length);
        this.efficiencyFactors = Arrays.copyOf(efficiencyFactors, efficiencyFactors.length);
        EnumMap<Nutrient, Growth> copiedGrowth = new EnumMap<>(Nutrient.class);
        copiedGrowth.putAll(growth);
        for (Nutrient nutrient : Nutrient.ALL) {
            copiedGrowth.putIfAbsent(nutrient, new Growth(nutrient, 20, 10000, Map.of()));
        }
        this.growth = Map.copyOf(copiedGrowth);
        this.foodRules = List.copyOf(foodRules);
        this.blacklist = List.copyOf(blacklist);
        this.elinDescription = elinDescription;
        this.showIntuitiveDescription = showIntuitiveDescription;
        this.gourmetSystem = gourmetSystem;
    }

    public Growth growth(Nutrient nutrient) {
        return growth.get(nutrient);
    }

    public double levelValue(int level) {
        if (level <= 0) return 0.0D;
        int index = Math.min(level, levelValues.length - 1);
        return index < 0 ? 0.0D : levelValues[index];
    }

    /** Selects the efficiency factor for the hunger actually restored by this bite. */
    public double efficiency(int restoredHunger) {
        if (restoredHunger <= 0) return 0.0D;
        double factor = 0.0D;
        for (int i = 0; i < Math.min(efficiencyThresholds.length, efficiencyFactors.length); i++) {
            if (restoredHunger >= efficiencyThresholds[i]) {
                factor = efficiencyFactors[i];
            } else if (efficiencyThresholds[i] > restoredHunger) {
                break;
            }
        }
        return Math.max(0.0D, factor);
    }

    /** V(level) * f(deltaH), rounded half-up to an integer per nutrient and per bite. */
    public int foodPointsForLevel(int level, int restoredHunger) {
        if (level == 0) return 0;
        double raw = levelValue(Math.abs(level)) * efficiency(restoredHunger);
        if (!(raw > 0.0D)) return 0;
        int rounded = (int) Math.floor(raw + 0.5D);
        return level < 0 ? -rounded : rounded;
    }

    /**
     * Computes the fixed table result for an item. All matching tags contribute, but for each
     * nutrient only the highest (priority, then level) wins; levels from different nutrients coexist.
     */
    public FoodData fixedFor(ItemStack stack) {
        if (stack.isEmpty()) return FoodData.EMPTY;
        for (FoodRule rule : blacklist) {
            if (rule.matches(stack)) return FoodData.EMPTY;
        }
        int[] bestLevels = new int[Nutrient.COUNT];
        int[] bestPriorities = new int[Nutrient.COUNT];
        Arrays.fill(bestPriorities, Integer.MIN_VALUE);
        for (FoodRule rule : foodRules) {
            if (!rule.matches(stack)) continue;
            for (Nutrient nutrient : Nutrient.ALL) {
                int level = rule.levels().get(nutrient);
                if (level == 0) continue;
                int index = nutrient.ordinal();
                if (rule.priority() > bestPriorities[index]
                        || (rule.priority() == bestPriorities[index] && level > bestLevels[index])) {
                    bestPriorities[index] = rule.priority();
                    bestLevels[index] = level;
                }
            }
        }
        FoodData.Builder builder = FoodData.builder();
        boolean any = false;
        for (Nutrient nutrient : Nutrient.ALL) {
            int level = Math.max(-foodLevelCap, Math.min(bestLevels[nutrient.ordinal()], foodLevelCap));
            if (level != 0) any = true;
            builder.set(nutrient, level);
        }
        return any ? builder.build() : FoodData.EMPTY;
    }

    /** Formats a configured number compactly for the guide (at most two decimal places). */
    public static String format(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.000001D) {
            return Long.toString((long) Math.rint(value));
        }
        String text = String.format(java.util.Locale.ROOT, "%.2f", value);
        while (text.endsWith("0")) text = text.substring(0, text.length() - 1);
        if (text.endsWith(".")) text = text.substring(0, text.length() - 1);
        return text;
    }
}
