package com.nefia.eternalspice.registry;

import com.nefia.eternalspice.EternalSpiceOfNefia;
import com.nefia.eternalspice.effect.AnorexiaEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModEffects {
    public static final int ANOREXIA_DURATION_TICKS = 8 * 60 * 20;
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, EternalSpiceOfNefia.MOD_ID);
    public static final RegistryObject<MobEffect> ANOREXIA =
            MOB_EFFECTS.register("anorexia", AnorexiaEffect::new);

    private ModEffects() {
    }
}
