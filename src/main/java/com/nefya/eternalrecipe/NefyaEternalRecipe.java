package com.nefya.eternalrecipe;

import com.nefya.eternalrecipe.event.GameEvents;
import com.nefya.eternalrecipe.event.ModEvents;
import com.nefya.eternalrecipe.network.Network;
import com.nefya.eternalrecipe.registry.ModEffects;
import com.nefya.eternalrecipe.registry.ModItems;
import com.nefya.eternalrecipe.client.ClientEvents;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.common.MinecraftForge;
import org.slf4j.Logger;

@Mod(NefyaEternalRecipe.MOD_ID)
public class NefyaEternalRecipe {
    public static final String MOD_ID = "nefya_eternal_recipe";
    public static final Logger LOGGER = LogUtils.getLogger();

    public NefyaEternalRecipe() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(modEventBus);
        ModEffects.MOB_EFFECTS.register(modEventBus);
        Network.register();
        modEventBus.addListener(ModEvents::addCreativeTabItems);
        MinecraftForge.EVENT_BUS.register(GameEvents.class);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            MinecraftForge.EVENT_BUS.register(ClientEvents.class);
            modEventBus.addListener(com.nefya.eternalrecipe.client.ClientBootstrap::registerKeys);
            MinecraftForge.EVENT_BUS.register(com.nefya.eternalrecipe.client.ClientBootstrap.class);
            if (Boolean.getBoolean("nefya.uiCheck")) {
                MinecraftForge.EVENT_BUS.register(com.nefya.eternalrecipe.client.ClientUiSelfCheck.class);
            }
        }
        LOGGER.info("[{}] loaded", MOD_ID);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
