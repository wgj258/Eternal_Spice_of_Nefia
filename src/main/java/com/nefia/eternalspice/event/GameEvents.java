package com.nefia.eternalspice.event;

import com.nefia.eternalspice.config.RuleManager;
import com.nefia.eternalspice.config.Rules;
import com.nefia.eternalspice.network.Network;
import com.nefia.eternalspice.placed.PlacedFoodData;
import com.nefia.eternalspice.player.ActionBarHints;
import com.nefia.eternalspice.player.GourmetProgress;
import com.nefia.eternalspice.player.NutrientEffects;
import com.nefia.eternalspice.player.PlayerNutrition;
import com.nefia.eternalspice.recipe.FoodStacks;
import com.nefia.eternalspice.compat.CompatSelfCheck;
import com.nefia.eternalspice.compat.tacz.TaczCompat;
import com.nefia.eternalspice.config.FoodRuleReloadListener;
import com.nefia.eternalspice.config.Growth;
import com.nefia.eternalspice.core.FoodData;
import com.nefia.eternalspice.core.Nutrient;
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
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerXpEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ModList;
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
        NefiaLog.serverRules(rules);
    }

    @SubscribeEvent
    public static void onAddReloadListener(AddReloadListenerEvent event) {
        event.addListener(new FoodRuleReloadListener());
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("spice")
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
                            "command.eternal_spice_of_nefia.reloaded",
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
            context.getSource().sendSuccess(() -> Component.translatable("command.eternal_spice_of_nefia.attribute_set",
                    targets.size(), Component.translatable(nutrient.translationKey()), level), true);
        } else {
            int delta = IntegerArgumentType.getInteger(context, "delta");
            for (ServerPlayer player : targets) PlayerNutrition.addLevel(player, nutrient, delta);
            context.getSource().sendSuccess(() -> Component.translatable("command.eternal_spice_of_nefia.attribute_add",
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
                    "command.eternal_spice_of_nefia.attribute_reset_all", targets.size()), true);
        } else {
            for (ServerPlayer player : targets) PlayerNutrition.setLevel(player, nutrient, 0);
            context.getSource().sendSuccess(() -> Component.translatable("command.eternal_spice_of_nefia.attribute_reset",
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
            context.getSource().sendSuccess(() -> Component.translatable("command.eternal_spice_of_nefia.attribute_get",
                    player.getDisplayName(), Component.translatable(nutrient.translationKey()), level), false);
        }
        return targets.size();
    }

    private static int setGourmetCount(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Collection<ServerPlayer> targets = EntityArgument.getPlayers(context, "targets");
        int count = IntegerArgumentType.getInteger(context, "count");
        for (ServerPlayer player : targets) GourmetProgress.setCount(player, count);
        context.getSource().sendSuccess(() -> Component.translatable(
                "command.eternal_spice_of_nefia.gourmet_set", targets.size(), count), true);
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
        if (Boolean.getBoolean("nefia.compatCheck")) CompatSelfCheck.run(event.getServer());
    }

    @SubscribeEvent
    public static void onCrafted(PlayerEvent.ItemCraftedEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        FoodStacks.stampFromContainer(event.getCrafting(), event.getInventory());
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        if (Network.isSyncSuppressedForTesting()) return;
        // Fired on join and after /reload: everyone online receives the freshly effective values.
        String json = com.nefia.eternalspice.config.RuleLoader.toJson(RuleManager.current());
        for (ServerPlayer player : event.getPlayers()) Network.syncRules(player);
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
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.player instanceof ServerPlayer player && !player.level().isClientSide()) {
            ActionBarHints.tick(player);
        }
    }

    /**
     * Perception: only player-owned arrow-like projectiles (arrows, crossbow bolts, thrown
     * tridents) are boosted. Fireballs, spell projectiles and other damage sources are excluded.
     */
    @SubscribeEvent
    public static void onIncomingDamage(LivingHurtEvent event) {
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
    private static final class NefiaLog {
        private static void serverRules(Rules rules) {
            com.nefia.eternalspice.EternalSpiceOfNefia.LOGGER.info(
                    "Server rules active: cap={}, V={}, efficiency={}, foodRules={}, growth={}",
                    rules.foodLevelCap, rules.levelValues.length, rules.efficiencyFactors.length,
                    rules.foodRules.size(), rules.growth.size());
        }
    }
}
