package com.nefia.eternalspice.player;

import com.nefia.eternalspice.config.Growth;
import com.nefia.eternalspice.config.RuleManager;
import com.nefia.eternalspice.config.Rules;
import com.nefia.eternalspice.core.FoodData;
import com.nefia.eternalspice.core.Nutrient;
import com.nefia.eternalspice.network.Network;
import com.nefia.eternalspice.recipe.FoodStacks;
import com.nefia.eternalspice.registry.ModEffects;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/** Persistent, integer-only food-nurture progress for each player. */
public final class PlayerNutrition {
    private static final String DATA_KEY = "eternal_spice_of_nefia";

    private PlayerNutrition() {
    }

    public static long[] getPoints(Player player) {
        long[] stored = player.getPersistentData().getLongArray(DATA_KEY);
        long[] result = new long[Nutrient.COUNT];
        if (stored != null) System.arraycopy(stored, 0, result, 0, Math.min(stored.length, result.length));
        return result;
    }

    public static int getLevel(Player player, Nutrient nutrient) {
        Rules rules = RuleManager.current();
        Growth growth = rules.growth(nutrient);
        return growth.levelFor(getPoints(player)[nutrient.ordinal()]);
    }

    /** Cheat-command/testing helper: sets one nurture attribute to an exact level. */
    public static void setLevel(Player player, Nutrient nutrient, int level) {
        Growth growth = RuleManager.current().growth(nutrient);
        int clamped = Math.max(0, Math.min(level, growth.maxLevel));
        long[] points = getPoints(player);
        points[nutrient.ordinal()] = (long) clamped * growth.pointsPerLevel;
        player.getPersistentData().putLongArray(DATA_KEY, points);
        NutrientEffects.refresh(player);
        Network.syncProgress(player);
    }

    public static void addLevel(Player player, Nutrient nutrient, int delta) {
        setLevel(player, nutrient, getLevel(player, nutrient) + delta);
    }

    public static void copyOnClone(Player original, Player replacement) {
        long[] points = getPoints(original);
        replacement.getPersistentData().putLongArray(DATA_KEY, points);
    }

    /** Called once per server-side bite, after the actual hunger delta has been observed. */
    public static void award(Player player, FoodData food, int restoredHunger) {
        award(player, food, restoredHunger, true);
    }

    /**
     * @param allowGains false during Anorexia: positive natures are ignored, but negative
     *                   natures still subtract points so eating more rotten flesh is not a free meal.
     */
    public static void award(Player player, FoodData food, int restoredHunger, boolean allowGains) {
        if (food == null || food.isEmpty() || restoredHunger <= 0) return;
        Rules rules = RuleManager.current();
        long[] points = getPoints(player);
        long[] before = points.clone();
        boolean changed = false;
        for (Nutrient nutrient : Nutrient.ALL) {
            int foodLevel = food.get(nutrient);
            if (foodLevel == 0) continue;
            Growth growth = rules.growth(nutrient);
            // The point value comes from the DISH's nature level, not the player's
            // nurture level. The player's level contributes its passive bonus, never V(n).
            int gain = rules.foodPointsForLevel(foodLevel, restoredHunger);
            if (gain == 0) continue;
            if (gain > 0 && !allowGains) continue;
            long maximum = growth.pointsForMaxLevel();
            long next = Math.max(0L, Math.min(maximum, points[nutrient.ordinal()] + gain));
            if (next != points[nutrient.ordinal()]) {
                points[nutrient.ordinal()] = next;
                changed = true;
            }
        }
        if (!changed) return;
        player.getPersistentData().putLongArray(DATA_KEY, points);
        NutrientEffects.refresh(player);
        Network.syncProgress(player);
        List<Component> levelUps = new ArrayList<>();
        for (Nutrient nutrient : Nutrient.ALL) {
            Growth growth = rules.growth(nutrient);
            int oldLevel = growth.levelFor(before[nutrient.ordinal()]);
            int newLevel = growth.levelFor(points[nutrient.ordinal()]);
            if (newLevel > oldLevel) {
                levelUps.add(Component.translatable(
                        "message.eternal_spice_of_nefia.level_up",
                        Component.translatable(nutrient.translationKey()), newLevel));
            }
        }
        if (!levelUps.isEmpty() && player instanceof ServerPlayer serverPlayer) {
            MutableComponent message = Component.empty();
            for (int i = 0; i < levelUps.size(); i++) {
                if (i > 0) message.append(Component.literal(" · "));
                message.append(levelUps.get(i));
            }
            ActionBarHints.showLevelUp(serverPlayer, message);
            if (serverPlayer.connection != null) {
                serverPlayer.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 1.0F);
            }
        }
    }

    /** Called once per completed server-side eat, with the copy of the stack that was bitten. */
    public static void afterEating(Player player, ItemStack eaten, int restoredHunger) {
        afterEating(player, FoodStacks.effective(eaten), restoredHunger, eaten.is(Items.ROTTEN_FLESH));
    }

    /** Direct-eating placeable food (cake/pie/food-bite blocks) uses the same rules as an item. */
    public static void afterEating(Player player, FoodData food, int restoredHunger) {
        afterEating(player, food, restoredHunger, false);
    }

    private static void afterEating(Player player, FoodData food, int restoredHunger, boolean rottenFlesh) {
        boolean wasAnorexic = player.hasEffect(ModEffects.ANOREXIA.get());
        if (wasAnorexic) {
            ActionBarHints.showAnorexiaWarning(player);
        }
        // Anorexia blocks positive gains; negative natures still apply.
        award(player, food, restoredHunger, !wasAnorexic);
        // The triggering rotten-flesh bite still applies its own data first, then starts
        // (or refreshes) the 8-minute anorexia window.
        if (rottenFlesh) {
            player.addEffect(new MobEffectInstance(ModEffects.ANOREXIA.get(),
                    ModEffects.ANOREXIA_DURATION_TICKS, 0, false, true, true));
        }
    }
}
