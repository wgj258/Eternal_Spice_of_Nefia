package com.nefia.eternalspice.network;

import com.nefia.eternalspice.EternalSpiceOfNefia;
import com.nefia.eternalspice.config.RuleLoader;
import com.nefia.eternalspice.config.RuleManager;
import com.nefia.eternalspice.player.NutrientEffects;
import com.nefia.eternalspice.player.PlayerNutrition;
import com.nefia.eternalspice.player.GourmetProgress;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.Arrays;
import java.util.stream.Collectors;

public final class Network {
    private static volatile boolean syncSuppressedForTesting;

    private Network() {
    }

    /** GameTest helper fake players have no mod-network channel; only tests may suppress sync. */
    public static void setSyncSuppressedForTesting(boolean suppressed) {
        syncSuppressedForTesting = suppressed;
    }

    public static boolean isSyncSuppressedForTesting() {
        return syncSuppressedForTesting;
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(SyncRulesPayload.TYPE, SyncRulesPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientState.acceptRules(payload.json())));
        registrar.playToClient(SyncProgressPayload.TYPE, SyncProgressPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientState.acceptProgress(payload.values())));
        registrar.playToClient(SyncGourmetPayload.TYPE, SyncGourmetPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientState.acceptGourmet(payload.count())));
        registrar.playToServer(EditConfigPayload.TYPE, EditConfigPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> applyConfigEdit(payload, context)));
        registrar.playToServer(EditFoodRulePayload.TYPE, EditFoodRulePayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> applyFoodRuleEdit(payload, context)));
    }

    public static void syncRules(ServerPlayer player) {
        if (syncSuppressedForTesting) return;
        PacketDistributor.sendToPlayer(player,
                new SyncRulesPayload(RuleLoader.toJson(RuleManager.current())));
    }

    public static void syncRulesToAll(MinecraftServer server) {
        if (syncSuppressedForTesting) return;
        String json = RuleLoader.toJson(RuleManager.current());
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            PacketDistributor.sendToPlayer(player, new SyncRulesPayload(json));
        }
    }

    public static void syncProgress(Player player) {
        if (syncSuppressedForTesting) return;
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        String values = Arrays.stream(PlayerNutrition.getPoints(serverPlayer))
                .mapToObj(Long::toString).collect(Collectors.joining(","));
        PacketDistributor.sendToPlayer(serverPlayer, new SyncProgressPayload(values));
    }

    public static void syncGourmet(Player player) {
        if (syncSuppressedForTesting) return;
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        PacketDistributor.sendToPlayer(serverPlayer, new SyncGourmetPayload(GourmetProgress.getCount(serverPlayer)));
    }

    private static void applyConfigEdit(EditConfigPayload payload, net.neoforged.neoforge.network.handling.IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        MinecraftServer server = player.getServer();
        if (server == null || !server.isSingleplayerOwner(player.getGameProfile())) return;
        try {
            RuleLoader.updateInteractiveSettings(RuleManager.configPath(), payload.foodLevelCap(),
                    payload.elinDescription(), payload.showIntuitiveDescription(), payload.gourmetSystem());
            RuleManager.reloadFromDisk();
            NutrientEffects.refreshAll(server);
            syncRulesToAll(server);
        } catch (Exception error) {
            EternalSpiceOfNefia.LOGGER.error("Could not apply interactive config edit from the guide", error);
        }
    }

    private static void applyFoodRuleEdit(EditFoodRulePayload payload, net.neoforged.neoforge.network.handling.IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        MinecraftServer server = player.getServer();
        if (server == null || !server.isSingleplayerOwner(player.getGameProfile())) return;
        try {
            RuleLoader.updateFoodRuleLevels(RuleManager.configPath(), payload.kind(), payload.expression(),
                    payload.levelsArray(), payload.addIfMissing());
            RuleManager.reloadFromDisk();
            NutrientEffects.refreshAll(server);
            syncRulesToAll(server);
        } catch (Exception error) {
            EternalSpiceOfNefia.LOGGER.error("Could not apply interactive food rule edit from the guide", error);
        }
    }
}
