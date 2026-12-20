package com.nefya.eternalrecipe.registry;

import com.nefya.eternalrecipe.NefyaEternalRecipe;
import com.nefya.eternalrecipe.core.FoodData;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, NefyaEternalRecipe.MOD_ID);

    /** Persistent, network-synchronised food-nature snapshot carried by a finished dish stack. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<FoodData>> FOOD_NATURES =
            COMPONENTS.registerComponentType("food_natures", builder ->
                    builder.persistent(FoodData.CODEC)
                            .networkSynchronized(FoodData.STREAM_CODEC)
                            .cacheEncoding());

    private ModComponents() {
    }
}
