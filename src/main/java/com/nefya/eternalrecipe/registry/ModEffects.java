package com.nefya.eternalrecipe.registry;

import com.nefya.eternalrecipe.NefyaEternalRecipe;
import com.nefya.eternalrecipe.effect.AnorexiaEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEffects {
    public static final int ANOREXIA_DURATION_TICKS = 8 * 60 * 20;
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, NefyaEternalRecipe.MOD_ID);
    public static final DeferredHolder<MobEffect, MobEffect> ANOREXIA =
            MOB_EFFECTS.register("anorexia", AnorexiaEffect::new);

    private ModEffects() {
    }
}
