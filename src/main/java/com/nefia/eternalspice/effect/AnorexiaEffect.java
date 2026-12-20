package com.nefia.eternalspice.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** Marker debuff: eating handling checks its presence; it has no attribute modifiers or ticking. */
public final class AnorexiaEffect extends MobEffect {
    public AnorexiaEffect() {
        super(MobEffectCategory.HARMFUL, 0x7A5238);
    }
}
