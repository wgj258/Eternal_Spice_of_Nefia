package com.nefya.eternalrecipe;

import com.nefya.eternalrecipe.event.GameEvents;
import com.nefya.eternalrecipe.event.ModEvents;
import com.nefya.eternalrecipe.registry.ModComponents;
import com.nefya.eternalrecipe.registry.ModEffects;
import com.nefya.eternalrecipe.registry.ModItems;
import com.nefya.eternalrecipe.client.ClientEvents;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(NefyaEternalRecipe.MOD_ID)
public class NefyaEternalRecipe {
    public static final String MOD_ID = "nefya_eternal_recipe";
    public static final Logger LOGGER = LogUtils.getLogger();

    public NefyaEternalRecipe(IEventBus modEventBus, ModContainer modContainer) {
        ModComponents.COMPONENTS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModEffects.MOB_EFFECTS.register(modEventBus);
        modEventBus.addListener(ModEvents::registerPayloads);
        modEventBus.addListener(ModEvents::addCreativeTabItems);
        NeoForge.EVENT_BUS.register(GameEvents.class);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            NeoForge.EVENT_BUS.register(ClientEvents.class);
            modEventBus.addListener(com.nefya.eternalrecipe.client.ClientBootstrap::registerKeys);
            NeoForge.EVENT_BUS.register(com.nefya.eternalrecipe.client.ClientBootstrap.class);
            if (Boolean.getBoolean("nefya.uiCheck")) {
                NeoForge.EVENT_BUS.register(com.nefya.eternalrecipe.client.ClientUiSelfCheck.class);
            }
        }
        LOGGER.info("[{}] loaded", MOD_ID);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
