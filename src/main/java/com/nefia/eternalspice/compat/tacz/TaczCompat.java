package com.nefia.eternalspice.compat.tacz;

import com.nefia.eternalspice.EternalSpiceOfNefia;
import com.nefia.eternalspice.config.Growth;
import com.nefia.eternalspice.config.RuleManager;
import com.nefia.eternalspice.core.Nutrient;
import com.nefia.eternalspice.player.PlayerNutrition;
import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Optional TACZ bridge: applies the existing Perception ranged-damage bonus to direct gun hits. */
public final class TaczCompat {
    private static boolean registered;

    private TaczCompat() {
    }

    public static void registerIfPresent() {
        if (registered) return;
        registered = true;
        MinecraftForge.EVENT_BUS.addListener(TaczCompat::onGunHurt);
        EternalSpiceOfNefia.LOGGER.info("[compat] TACZ gun-hit Perception bridge registered");
    }

    public static boolean isRegistered() {
        return registered;
    }

    public static void onGunHurt(EntityHurtByGunEvent.Pre event) {
        if (event.getLogicalSide().isClient()) return;
        LivingEntity attacker = event.getAttacker();
        float original = event.getBaseAmount();
        float boosted = applyBonus(attacker, original);
        if (boosted != original) event.setBaseAmount(boosted);
    }

    /** Kept public so the developer compat check can exercise the exact multiplier offline. */
    public static float applyBonus(LivingEntity attacker, float baseDamage) {
        if (!(attacker instanceof Player player) || baseDamage <= 0.0F) return baseDamage;
        int level = PlayerNutrition.getLevel(player, Nutrient.PERCEPTION);
        if (level <= 0) return baseDamage;
        Growth growth = RuleManager.current().growth(Nutrient.PERCEPTION);
        double percent = level * growth.bonus("projectile_damage_percent");
        if (percent == 0.0D) return baseDamage;
        return (float) (baseDamage * (1.0D + percent / 100.0D));
    }
}
