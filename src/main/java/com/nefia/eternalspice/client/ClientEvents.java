package com.nefia.eternalspice.client;

import com.nefia.eternalspice.config.Rules;
import com.nefia.eternalspice.core.ElinDescriptions;
import com.nefia.eternalspice.core.FoodData;
import com.nefia.eternalspice.core.Nutrient;
import com.nefia.eternalspice.network.ClientState;
import com.nefia.eternalspice.player.GourmetProgress;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;
import java.util.List;

/** Client-only food tooltip formatting: nutrient colours, Elin descriptors and gourmet insight. */
public final class ClientEvents {
    private static final int[] NUTRIENT_COLORS = {
            0xFF6B6B, // strength — red
            0xFFC857, // constitution — gold
            0x7BD88F, // dexterity — green
            0x4FD1C5, // perception — aqua
            0x74A9FF, // learning — blue
            0xD4C5A9, // willpower — sand
            0xC792EA, // magic — lavender
            0xFF8FC7  // charisma — pink
    };
    private ClientEvents() {
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        FoodData data = ClientState.effectiveFood(stack);
        if (data.isEmpty()) return;
        Rules rules = ClientState.rulesOrNull();
        if (rules == null) return;

        int totalTraits = 0;
        for (Nutrient nutrient : Nutrient.ALL) {
            if (data.get(nutrient) != 0) totalTraits++;
        }
        int limit = Nutrient.COUNT;
        boolean forceIntuitive = false;
        boolean forceElinOff = false;
        if (rules.gourmetSystem) {
            int eaten = ClientState.gourmetCount();
            limit = GourmetProgress.visibleTraits(eaten);
            forceIntuitive = GourmetProgress.intuitiveAtHunter(eaten);
        }
        Player player = Minecraft.getInstance().player;
        boolean creative = player != null && player.isCreative();
        if (creative) {
            // Creative-mode viewers always see every trait in the direct/intuitive format.
            limit = Nutrient.COUNT;
            forceIntuitive = true;
            forceElinOff = true;
        }
        boolean showElin = rules.elinDescription && !forceElinOff;
        boolean showIntuitive = forceIntuitive || rules.showIntuitiveDescription || !showElin;
        List<Nutrient> visible = new ArrayList<>(limit);
        if (limit > 0) {
            for (Nutrient nutrient : Nutrient.ALL) {
                if (data.get(nutrient) == 0) continue;
                visible.add(nutrient);
                if (visible.size() >= limit) break;
            }
        }
        int unknown = rules.gourmetSystem && !creative
                ? Math.max(0, totalTraits - visible.size()) : 0;
        if (visible.isEmpty() && unknown == 0) return;

        event.getToolTip().add(Component.translatable("tooltip.eternal_spice_of_nefia.food_header")
                .withStyle(ChatFormatting.GOLD));
        for (Nutrient nutrient : visible) {
            int level = data.get(nutrient);
            String intuitiveName = Component.translatable(nutrient.translationKey()).getString();
            String text;
            if (showElin && showIntuitive) {
                text = "Lv" + level + " " + ElinDescriptions.forLevel(nutrient, level) + "(" + intuitiveName + ")";
            } else if (showElin) {
                text = "Lv" + level + " " + ElinDescriptions.forLevel(nutrient, level);
            } else {
                text = intuitiveName + "Lv" + level;
            }
            String token = "[" + text + "]";
            if (level >= rules.foodLevelCap) {
                event.getToolTip().add(rainbow(token));
            } else {
                event.getToolTip().add(Component.literal(token)
                        .withStyle(Style.EMPTY.withColor(NUTRIENT_COLORS[nutrient.ordinal()])));
            }
        }
        if (unknown > 0) {
            event.getToolTip().add(Component.translatable("tooltip.eternal_spice_of_nefia.unknown_traits", unknown)
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    private static MutableComponent rainbow(String text) {
        MutableComponent result = Component.empty();
        long millis = System.currentTimeMillis();
        int visibleIndex = 0;
        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            if (!Character.isWhitespace(character)) {
                float hue = ((millis % 6000L) / 6000.0F + visibleIndex * 0.075F) % 1.0F;
                int rgb = 0xFF000000 | Mth.hsvToRgb(hue, 0.62F, 0.96F);
                result.append(Component.literal(String.valueOf(character))
                        .withStyle(Style.EMPTY.withColor(rgb)));
                visibleIndex++;
            } else {
                result.append(Component.literal(" "));
            }
        }
        return result;
    }
}
