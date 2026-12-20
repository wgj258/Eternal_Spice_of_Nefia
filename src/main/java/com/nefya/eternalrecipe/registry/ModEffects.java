package com.nefya.eternalrecipe.registry;

import com.nefya.eternalrecipe.NefyaEternalRecipe;
import com.nefya.eternalrecipe.effect.AnorexiaEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModEffects {
    public static final int ANOREXIA_DURATION_TICKS = 8 * 60 * 20;
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, NefyaEternalRecipe.MOD_ID);
    public static final RegistryObject<MobEffect> ANOREXIA =
            MOB_EFFECTS.register("anorexia", AnorexiaEffect::new);

    private ModEffects() {
    }
}
