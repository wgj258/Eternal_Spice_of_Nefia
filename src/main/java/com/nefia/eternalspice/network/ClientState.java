package com.nefia.eternalspice.network;

import com.nefia.eternalspice.config.RuleLoader;
import com.nefia.eternalspice.config.Rules;
import com.nefia.eternalspice.core.FoodData;
import com.nefia.eternalspice.core.Nutrient;
import com.nefia.eternalspice.registry.ModComponents;
import net.minecraft.world.item.ItemStack;

/**
 * Client-side copy of the server-authoritative snapshot. This class is common code so network
 * handlers do not touch rendering classes while a connection is being configured.
 */
public final class ClientState {
    private static volatile Rules rules;
    private static volatile long[] points = new long[Nutrient.COUNT];
    private static volatile int gourmetCount;

    private ClientState() {
    }

    public static void acceptRules(String json) {
        try {
            rules = RuleLoader.fromJson(json);
        } catch (RuntimeException ignored) {
            // A malformed packet is ignored; the server remains authoritative for gameplay.
        }
    }

    public static void acceptProgress(String values) {
        long[] parsed = new long[Nutrient.COUNT];
        String[] parts = values == null ? new String[0] : values.split(",", -1);
        for (int i = 0; i < Math.min(parts.length, parsed.length); i++) {
            try {
                parsed[i] = Math.max(0L, Long.parseLong(parts[i]));
            } catch (NumberFormatException ignored) {
            }
        }
        points = parsed;
    }

    public static Rules rulesOrNull() {
        return rules;
    }

    public static long[] points() {
        return points.clone();
    }

    public static void acceptGourmet(int count) {
        gourmetCount = Math.max(0, count);
    }

    public static int gourmetCount() {
        return gourmetCount;
    }

    /**
     * Client-side lookup used by tooltips: fixed table first, then the stack's own snapshot.
     * Before the server sync arrives there is no guessed fixed table.
     */
    public static FoodData effectiveFood(ItemStack stack) {
        Rules snapshot = rules;
        if (snapshot != null) {
            FoodData fixed = snapshot.fixedFor(stack);
            if (!fixed.isEmpty()) return fixed;
        }
        return stack.getOrDefault(ModComponents.FOOD_NATURES.get(), FoodData.EMPTY);
    }
}
