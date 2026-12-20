package com.nefia.eternalspice.config;

import com.nefia.eternalspice.core.FoodData;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.regex.Pattern;

/** A fixed ingredient-data rule. The expression is a tag, an item ID, or a full-match regex. */
public final class FoodRule {
    public enum Kind { ITEM, TAG, REGEX }

    private final Kind kind;
    private final String expression;
    private final TagKey<Item> tag;
    private final Pattern pattern;
    private final int priority;
    private final FoodData levels;

    private FoodRule(Kind kind, String expression, TagKey<Item> tag, Pattern pattern, int priority, FoodData levels) {
        this.kind = kind;
        this.expression = expression;
        this.tag = tag;
        this.pattern = pattern;
        this.priority = priority;
        this.levels = levels;
    }

    public static FoodRule tag(ResourceLocation id, int priority, FoodData levels) {
        return new FoodRule(Kind.TAG, id.toString(), TagKey.create(Registries.ITEM, id), null, priority, levels);
    }

    public static FoodRule item(ResourceLocation id, int priority, FoodData levels) {
        return new FoodRule(Kind.ITEM, id.toString(), null, null, priority, levels);
    }

    public static FoodRule regex(String expression, int priority, FoodData levels) {
        return new FoodRule(Kind.REGEX, expression, null, Pattern.compile(expression), priority, levels);
    }

    public Kind kind() {
        return kind;
    }

    public String expression() {
        return expression;
    }

    public int priority() {
        return priority;
    }

    public FoodData levels() {
        return levels;
    }

    public boolean matches(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return switch (kind) {
            case TAG -> stack.is(tag);
            case ITEM -> expression.equals(String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem())));
            case REGEX -> {
                ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
                yield key != null && pattern.matcher(key.toString()).matches();
            }
        };
    }
}
