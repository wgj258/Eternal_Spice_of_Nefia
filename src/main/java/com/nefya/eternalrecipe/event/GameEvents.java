package com.nefya.eternalrecipe.event;

import com.nefya.eternalrecipe.config.RuleManager;
import com.nefya.eternalrecipe.config.Rules;
import com.nefya.eternalrecipe.network.Network;
import com.nefya.eternalrecipe.placed.PlacedFoodData;
import com.nefya.eternalrecipe.player.ActionBarHints;
import com.nefya.eternalrecipe.player.GourmetProgress;
import com.nefya.eternalrecipe.player.NutrientEffects;
import com.nefya.eternalrecipe.player.PlayerNutrition;
import com.nefya.eternalrecipe.recipe.FoodStacks;
import com.nefya.eternalrecipe.compat.CompatSelfCheck;
import com.nefya.eternalrecipe.compat.tacz.TaczCompat;
import com.nefya.eternalrecipe.config.FoodRuleReloadListener;
import com.nefya.eternalrecipe.config.Growth;
import com.nefya.eternalrecipe.core.FoodData;
import com.nefya.eternalrecipe.core.Nutrient;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.fml.ModList;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import java.util.Collection;

/** NeoForge game-bus lifecycle, recipe and player synchronization hooks. */
public final class GameEvents {
    private static volatile MinecraftServer server;

    private GameEvents() {
    }

    public static MinecraftServer server() {
        return server;
    }

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        server = event.getServer();
        Rules rules = RuleManager.reloadFromDisk();
        NefyaLog.serverRules(rules);
    }

    @SubscribeEvent
    public static void onAddReloadListener(AddReloadListenerEvent event) {
        event.addListener(new FoodRuleReloadListener());
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("nefya")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("reload").executes(context -> {
                    Rules rules = RuleManager.reloadFromDisk();
                    MinecraftServer currentServer = context.getSource().getServer();
                    NutrientEffects.refreshAll(currentServer);
                    Network.syncRulesToAll(currentServer);
                    for (ServerPlayer player : currentServer.getPlayerList().getPlayers()) {
                        Network.syncProgress(player);
                        Network.syncGourmet(player);
                    }
                    context.getSource().sendSuccess(() -> Component.translatable(
                            "command.nefya_eternal_recipe.reloaded",
                            rules.foodRules.size(), rules.foodLevelCap), true);
                    return 1;
                }))
                .then(Commands.literal("attribute")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .then(Commands.literal("set")
                                        .then(Commands.argument("attribute", StringArgumentType.word())
                                                .suggests((ctx, builder) -> {
                                                    for (Nutrient nutrient : Nutrient.ALL) builder.suggest(nutrient.id());
                                                    return builder.buildFuture();
                                                })
                                                .then(Commands.argument("level", IntegerArgumentType.integer(0, 10000))
                                                        .executes(ctx -> changeAttribute(ctx, "set")))))
                                .then(Commands.literal("add")
                                        .then(Commands.argument("attribute", StringArgumentType.word())
                                                .suggests((ctx, builder) -> {
                                                    for (Nutrient nutrient : Nutrient.ALL) builder.suggest(nutrient.id());
                                                    return builder.buildFuture();
                                                })
                                                .then(Commands.argument("delta", IntegerArgumentType.integer(-10000, 10000))
                                                        .executes(ctx -> changeAttribute(ctx, "add")))))
                                .then(Commands.literal("reset")
                                        .executes(ctx -> resetAttributes(ctx, null))
                                        .then(Commands.argument("attribute", StringArgumentType.word())
                                                .suggests((ctx, builder) -> {
                                                    for (Nutrient nutrient : Nutrient.ALL) builder.suggest(nutrient.id());
                                                    return builder.buildFuture();
                                                })
                                                .executes(ctx -> resetAttributes(ctx,
                                                        Nutrient.byId(StringArgumentType.getString(ctx, "attribute")).orElse(null)))))
                                .then(Commands.literal("get")
                                        .then(Commands.argument("attribute", StringArgumentType.word())
                                                .suggests((ctx, builder) -> {
                                                    for (Nutrient nutrient : Nutrient.ALL) builder.suggest(nutrient.id());
                                                    return builder.buildFuture();
                                                })
                                                .executes(GameEvents::getAttribute)))))
                .then(Commands.literal("gourmet")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .then(Commands.literal("set")
                                        .then(Commands.argument("count", IntegerArgumentType.integer(0, 10000))
                                                .executes(GameEvents::setGourmetCount))))));
    }

    private static int changeAttribute(CommandContext<CommandSourceStack> context, String mode)
            throws CommandSyntaxException {
        Collection<ServerPlayer> targets = EntityArgument.getPlayers(context, "targets");
        Nutrient nutrient = Nutrient.byId(StringArgumentType.getString(context, "attribute")).orElse(null);
        if (nutrient == null) {
            context.getSource().sendFailure(Component.literal("Unknown attribute"));
            return 0;
        }
        if (mode.equals("set")) {
            int level = IntegerArgumentType.getInteger(context, "level");
            for (ServerPlayer player : targets) PlayerNutrition.setLevel(player, nutrient, level);
            context.getSource().sendSuccess(() -> Component.translatable("command.nefya_eternal_recipe.attribute_set",
                    targets.size(), Component.translatable(nutrient.translationKey()), level), true);
        } else {
            int delta = IntegerArgumentType.getInteger(context, "delta");
            for (ServerPlayer player : targets) PlayerNutrition.addLevel(player, nutrient, delta);
            context.getSource().sendSuccess(() -> Component.translatable("command.nefya_eternal_recipe.attribute_add",
                    targets.size(), Component.translatable(nutrient.translationKey()), delta), true);
        }
        return targets.size();
    }

    private static int resetAttributes(CommandContext<CommandSourceStack> context, Nutrient nutrient)
            throws CommandSyntaxException {
        Collection<ServerPlayer> targets = EntityArgument.getPlayers(context, "targets");
        if (nutrient == null) {
            for (ServerPlayer player : targets) {
                for (Nutrient each : Nutrient.ALL) PlayerNutrition.setLevel(player, each, 0);
            }
            context.getSource().sendSuccess(() -> Component.translatable(
                    "command.nefya_eternal_recipe.attribute_reset_all", targets.size()), true);
        } else {
            for (ServerPlayer player : targets) PlayerNutrition.setLevel(player, nutrient, 0);
            context.getSource().sendSuccess(() -> Component.translatable("command.nefya_eternal_recipe.attribute_reset",
                    targets.size(), Component.translatable(nutrient.translationKey())), true);
        }
        return targets.size();
    }

    private static int getAttribute(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Collection<ServerPlayer> targets = EntityArgument.getPlayers(context, "targets");
        Nutrient nutrient = Nutrient.byId(StringArgumentType.getString(context, "attribute")).orElse(null);
        if (nutrient == null) {
            context.getSource().sendFailure(Component.literal("Unknown attribute"));
            return 0;
        }
        for (ServerPlayer player : targets) {
            int level = PlayerNutrition.getLevel(player, nutrient);
            context.getSource().sendSuccess(() -> Component.translatable("command.nefya_eternal_recipe.attribute_get",
                    player.getDisplayName(), Component.translatable(nutrient.translationKey()), level), false);
        }
        return targets.size();
    }

    private static int setGourmetCount(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Collection<ServerPlayer> targets = EntityArgument.getPlayers(context, "targets");
        int count = IntegerArgumentType.getInteger(context, "count");
        for (ServerPlayer player : targets) GourmetProgress.setCount(player, count);
        context.getSource().sendSuccess(() -> Component.translatable(
                "command.nefya_eternal_recipe.gourmet_set", targets.size(), count), true);
        return targets.size();
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        server = null;
        ActionBarHints.clearAll();
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (ModList.get().isLoaded("tacz")) TaczCompat.registerIfPresent();
        if (Boolean.getBoolean("nefya.compatCheck")) CompatSelfCheck.run(event.getServer());
    }

    @SubscribeEvent
    public static void onCrafted(PlayerEvent.ItemCraftedEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        FoodStacks.stampFromContainer(event.getCrafting(), event.getInventory());
    }

    /** Restores the placed-food snapshot onto actual drops and clears the sidecar entry. */
    @SubscribeEvent
    public static void onBlockDrops(BlockDropsEvent event) {
        ServerLevel level = event.getLevel();
        BlockPos pos = event.getPos();
        FoodData stored = PlacedFoodData.getAt(level, pos);
        if (stored.isEmpty()) return;
        for (ItemEntity drop : event.getDrops()) {
            ItemStack stack = drop.getItem();
            if (!FoodStacks.isFoodCarrier(stack)) continue;
            FoodStacks.applyStoredSnapshot(stack, stored);
            drop.setItem(stack);
        }
        PlacedFoodData.remove(level, pos);
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        if (Network.isSyncSuppressedForTesting()) return;
        // Fired on join and after /reload: everyone online receives the freshly effective values.
        String json = com.nefya.eternalrecipe.config.RuleLoader.toJson(RuleManager.current());
        event.getRelevantPlayers().forEach(player ->
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                        new com.nefya.eternalrecipe.network.SyncRulesPayload(json)));
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ActionBarHints.forget(player.getUUID());
        NutrientEffects.refresh(player);
        Network.syncProgress(player);
        Network.syncGourmet(player);
        Network.syncRules(player);
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        PlayerNutrition.copyOnClone(event.getOriginal(), event.getEntity());
        GourmetProgress.copyOnClone(event.getOriginal(), event.getEntity());
        if (!event.getEntity().level().isClientSide()) {
            NutrientEffects.refresh(event.getEntity());
            Network.syncProgress(event.getEntity());
            Network.syncGourmet(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        NutrientEffects.refresh(event.getEntity());
        if (event.getEntity() instanceof ServerPlayer player) Network.syncProgress(player);
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ActionBarHints.forget(player.getUUID());
            NutrientEffects.refresh(player);
            Network.syncProgress(player);
            Network.syncGourmet(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        ActionBarHints.forget(event.getEntity().getUUID());
    }

    /** One subtle action-bar hunger hint per band change; never chat/title/sound. */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && !player.level().isClientSide()) {
            ActionBarHints.tick(player);
        }
    }

    /**
     * Perception: only player-owned arrow-like projectiles (arrows, crossbow bolts, thrown
     * tridents) are boosted. Fireballs, spell projectiles and other damage sources are excluded.
     */
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getDirectEntity() instanceof AbstractArrow)
                || !(event.getSource().getEntity() instanceof Player player)
                || player.level().isClientSide()) return;
        int level = PlayerNutrition.getLevel(player, Nutrient.PERCEPTION);
        if (level <= 0) return;
        Growth growth = RuleManager.current().growth(Nutrient.PERCEPTION);
        double percent = level * growth.bonus("projectile_damage_percent");
        if (percent == 0.0D) return;
        float original = event.getAmount();
        if (original > 0.0F) event.setAmount((float) (original * (1.0D + percent / 100.0D)));
    }

    /** Learning only scales XP points; it never touches food-nurture point awards. */
    @SubscribeEvent
    public static void onXpChange(PlayerXpEvent.XpChange event) {
        if (event.getEntity().level().isClientSide() || event.getAmount() <= 0) return;
        int level = PlayerNutrition.getLevel(event.getEntity(), Nutrient.LEARNING);
        if (level <= 0) return;
        Growth growth = RuleManager.current().growth(Nutrient.LEARNING);
        double multiplier = 1.0D + level * growth.bonus("xp_gain_percent") / 100.0D;
        event.setAmount((int) Math.floor(event.getAmount() * multiplier + 0.5D));
    }

    /** Willpower scales actual healing. Absorption is not a heal call and is untouched. */
    @SubscribeEvent
    public static void onHeal(LivingHealEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) return;
        int level = PlayerNutrition.getLevel(player, Nutrient.WILLPOWER);
        if (level <= 0) return;
        Growth growth = RuleManager.current().growth(Nutrient.WILLPOWER);
        double multiplier = 1.0D + level * growth.bonus("healing_received_percent") / 100.0D;
        event.setAmount((float) (event.getAmount() * multiplier));
    }

    /** Small indirection so the lifecycle class does not need to know about logger setup in tests. */
    private static final class NefyaLog {
        private static void serverRules(Rules rules) {
            com.nefya.eternalrecipe.NefyaEternalRecipe.LOGGER.info(
                    "Server rules active: cap={}, V={}, efficiency={}, foodRules={}, growth={}",
                    rules.foodLevelCap, rules.levelValues.length, rules.efficiencyFactors.length,
                    rules.foodRules.size(), rules.growth.size());
        }
    }
}
