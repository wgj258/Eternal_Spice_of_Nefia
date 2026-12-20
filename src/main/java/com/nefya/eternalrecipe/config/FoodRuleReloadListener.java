package com.nefya.eternalrecipe.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.Map;

/** Reads data/<namespace>/nefya_eternal_recipe/foods/*.json without replacing vanilla reloaders. */
public final class FoodRuleReloadListener extends SimpleJsonResourceReloadListener {
    public static final String DIRECTORY = "nefya_eternal_recipe/foods";
    private static final Gson GSON = new GsonBuilder().setLenient().create();

    public FoodRuleReloadListener() {
        super(GSON, DIRECTORY);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> object, ResourceManager resourceManager,
                         ProfilerFiller profiler) {
        RuleManager.acceptDataPack(object);
    }
}
