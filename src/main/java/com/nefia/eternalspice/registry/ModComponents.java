package com.nefia.eternalspice.registry;

import com.nefia.eternalspice.core.FoodData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/**
 * Forge 1.20.1 storage adapter. Data components do not exist before 1.20.5, so the packed
 * food-nature snapshot is stored in the ItemStack's NBT, which is copied, saved and synced
 * automatically in exactly the same places as the former component.
 */
public final class ModComponents {
    private static final String KEY = "nefia_food_natures";

    private ModComponents() {
    }

    public static FoodData get(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.hasTag()) return FoodData.EMPTY;
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(KEY) ? new FoodData(tag.getLong(KEY)) : FoodData.EMPTY;
    }

    public static boolean has(ItemStack stack) {
        return stack != null && stack.hasTag() && stack.getTag() != null && stack.getTag().contains(KEY);
    }

    public static void set(ItemStack stack, FoodData data) {
        if (stack == null || stack.isEmpty()) return;
        if (data == null || data.isEmpty()) {
            remove(stack);
            return;
        }
        stack.getOrCreateTag().putLong(KEY, data.packed());
    }

    public static void remove(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) stack.removeTagKey(KEY);
    }
}
