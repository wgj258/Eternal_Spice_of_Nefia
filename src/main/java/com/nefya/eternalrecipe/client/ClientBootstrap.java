package com.nefya.eternalrecipe.client;

import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class ClientBootstrap {
    public static final KeyMapping OPEN_GUIDE = new KeyMapping(
            "key.nefya_eternal_recipe.open_guide",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            "key.categories.nefya_eternal_recipe");

    private ClientBootstrap() {
    }

    public static void openGuide() {
        Minecraft.getInstance().setScreen(new GuideScreen());
    }

    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_GUIDE);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        while (OPEN_GUIDE.consumeClick()) {
            if (mc.player != null && mc.screen == null) openGuide();
        }
    }
}
