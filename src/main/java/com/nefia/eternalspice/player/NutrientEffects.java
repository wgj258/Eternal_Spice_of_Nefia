package com.nefia.eternalspice.player;

import com.nefia.eternalspice.EternalSpiceOfNefia;
import com.nefia.eternalspice.config.Growth;
import com.nefia.eternalspice.config.Rules;
import com.nefia.eternalspice.core.Nutrient;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Applies the permanent growth as removable transient attribute modifiers.
 * No base attribute value is ever modified.
 */
public final class NutrientEffects {
    private static final ResourceLocation STRENGTH_ID = EternalSpiceOfNefia.id("food_nurture/strength");
    private static final ResourceLocation CONSTITUTION_ID = EternalSpiceOfNefia.id("food_nurture/constitution");
    private static final ResourceLocation DEXTERITY_ID = EternalSpiceOfNefia.id("food_nurture/dexterity");
    private static final ResourceLocation IRON_MANA_ID = EternalSpiceOfNefia.id("food_nurture/magic/iron_max_mana");
    private static final ResourceLocation IRON_SPELL_POWER_ID = EternalSpiceOfNefia.id("food_nurture/magic/iron_spell_power");
    private static final ResourceLocation ARS_MANA_ID = EternalSpiceOfNefia.id("food_nurture/magic/ars_max_mana");

    private NutrientEffects() {
    }

    public static void refresh(Player player) {
        Rules rules = com.nefia.eternalspice.config.RuleManager.current();
        double strength = percentBonus(rules, Nutrient.STRENGTH, "attack_damage_percent", player);
        double constitution = flatBonus(rules, Nutrient.CONSTITUTION, "armor_toughness", player);
        double dexterity = percentBonus(rules, Nutrient.DEXTERITY, "movement_speed_percent", player);

        update(player, Attributes.ATTACK_DAMAGE, STRENGTH_ID, strength, AttributeModifier.Operation.MULTIPLY_TOTAL);
        update(player, Attributes.ARMOR_TOUGHNESS, CONSTITUTION_ID, constitution, AttributeModifier.Operation.ADDITION);
        update(player, Attributes.MOVEMENT_SPEED, DEXTERITY_ID, dexterity, AttributeModifier.Operation.MULTIPLY_TOTAL);

        double maxMana = percentBonus(rules, Nutrient.MAGIC, "max_mana_percent", player);
        double spellPower = percentBonus(rules, Nutrient.MAGIC, "iron_spell_power_percent", player);
        updateOptional(player, "irons_spellbooks", "max_mana", IRON_MANA_ID, maxMana,
                AttributeModifier.Operation.MULTIPLY_TOTAL);
        updateOptional(player, "irons_spellbooks", "spell_power", IRON_SPELL_POWER_ID, spellPower,
                AttributeModifier.Operation.MULTIPLY_TOTAL);
        updateOptional(player, "ars_nouveau", "perk.max_mana", ARS_MANA_ID, maxMana,
                AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    public static void refreshAll(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) refresh(player);
    }

    private static double percentBonus(Rules rules, Nutrient nutrient, String key, Player player) {
        Growth growth = rules.growth(nutrient);
        return growth.levelFor(PlayerNutrition.getPoints(player)[nutrient.ordinal()])
                * growth.bonus(key) / 100.0D;
    }

    private static double flatBonus(Rules rules, Nutrient nutrient, String key, Player player) {
        Growth growth = rules.growth(nutrient);
        return growth.levelFor(PlayerNutrition.getPoints(player)[nutrient.ordinal()])
                * growth.bonus(key);
    }

    private static void update(Player player, Attribute attribute, ResourceLocation id,
                               double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;
        UUID uuid = UUID.nameUUIDFromBytes(id.toString().getBytes(StandardCharsets.UTF_8));
        if (instance.getModifier(uuid) != null) instance.removeModifier(uuid);
        if (Math.abs(amount) >= 1.0E-9D) instance.addTransientModifier(new AttributeModifier(uuid, id.toString(), amount, operation));
    }

    private static void updateOptional(Player player, String namespace, String path, ResourceLocation id,
                                       double amount, AttributeModifier.Operation operation) {
        ResourceLocation attrId = new ResourceLocation(namespace, path);
        Optional<Attribute> attribute = BuiltInRegistries.ATTRIBUTE.getOptional(attrId);
        if (attribute.isEmpty()) {
            // Older leftovers from a removed optional mod should not linger in the map.
            return;
        }
        AttributeInstance instance = player.getAttribute(attribute.get());
        if (instance == null) return;
        UUID uuid = UUID.nameUUIDFromBytes(id.toString().getBytes(StandardCharsets.UTF_8));
        if (instance.getModifier(uuid) != null) instance.removeModifier(uuid);
        if (Math.abs(amount) >= 1.0E-9D) instance.addTransientModifier(new AttributeModifier(uuid, id.toString(), amount, operation));
    }
}
