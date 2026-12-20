package com.nefia.eternalspice.network;

import com.nefia.eternalspice.EternalSpiceOfNefia;
import com.nefia.eternalspice.config.RuleLoader;
import com.nefia.eternalspice.config.RuleManager;
import com.nefia.eternalspice.player.GourmetProgress;
import com.nefia.eternalspice.player.NutrientEffects;
import com.nefia.eternalspice.player.PlayerNutrition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Arrays;
import java.util.stream.Collectors;

/** Forge 1.20.1 network transport. Payload records keep the same data as the NeoForge port. */
public final class Network {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(EternalSpiceOfNefia.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
    private static volatile boolean syncSuppressedForTesting;
    private static boolean registered;

    private Network() {
    }

    public static void setSyncSuppressedForTesting(boolean suppressed) {
        syncSuppressedForTesting = suppressed;
    }

    public static boolean isSyncSuppressedForTesting() {
        return syncSuppressedForTesting;
    }

    public static void register() {
        if (registered) return;
        registered = true;
        CHANNEL.messageBuilder(SyncRulesPayload.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((msg, buf) -> buf.writeUtf(msg.json(), 262144))
                .decoder(buf -> new SyncRulesPayload(buf.readUtf(262144)))
                .consumerMainThread((msg, ctx) -> ClientState.acceptRules(msg.json()))
                .add();
        CHANNEL.messageBuilder(SyncProgressPayload.class, 1, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((msg, buf) -> buf.writeUtf(msg.values(), 262144))
                .decoder(buf -> new SyncProgressPayload(buf.readUtf(262144)))
                .consumerMainThread((msg, ctx) -> ClientState.acceptProgress(msg.values()))
                .add();
        CHANNEL.messageBuilder(SyncGourmetPayload.class, 2, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((msg, buf) -> buf.writeVarInt(msg.count()))
                .decoder(buf -> new SyncGourmetPayload(buf.readVarInt()))
                .consumerMainThread((msg, ctx) -> ClientState.acceptGourmet(msg.count()))
                .add();
        CHANNEL.messageBuilder(EditConfigPayload.class, 3, NetworkDirection.PLAY_TO_SERVER)
                .encoder((msg, buf) -> buf.writeUtf(msg.values(), 262144))
                .decoder(buf -> new EditConfigPayload(buf.readUtf(262144)))
                .consumerMainThread((msg, ctx) -> applyConfigEdit(msg, ctx.get().getSender()))
                .add();
        CHANNEL.messageBuilder(EditFoodRulePayload.class, 4, NetworkDirection.PLAY_TO_SERVER)
                .encoder((msg, buf) -> {
                    buf.writeUtf(msg.kind(), 64);
                    buf.writeUtf(msg.expression(), 1024);
                    buf.writeUtf(msg.levels(), 1024);
                    buf.writeBoolean(msg.addIfMissing());
                })
                .decoder(buf -> new EditFoodRulePayload(buf.readUtf(64), buf.readUtf(1024),
                        buf.readUtf(1024), buf.readBoolean()))
                .consumerMainThread((msg, ctx) -> applyFoodRuleEdit(msg, ctx.get().getSender()))
                .add();
    }

    public static void sendToServer(Object payload) {
        CHANNEL.send(PacketDistributor.SERVER.noArg(), payload);
    }

    public static void syncRules(ServerPlayer player) {
        if (syncSuppressedForTesting) return;
        if (!canReceive(player)) return;
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new SyncRulesPayload(RuleLoader.toJson(RuleManager.current())));
    }

    public static void syncRulesToAll(MinecraftServer server) {
        if (syncSuppressedForTesting) return;
        String json = RuleLoader.toJson(RuleManager.current());
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (canReceive(player)) {
                CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncRulesPayload(json));
            }
        }
    }

    public static void syncProgress(Player player) {
        if (syncSuppressedForTesting) return;
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        if (!canReceive(serverPlayer)) return;
        String values = Arrays.stream(PlayerNutrition.getPoints(serverPlayer))
                .mapToObj(Long::toString).collect(Collectors.joining(","));
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer), new SyncProgressPayload(values));
    }

    public static void syncGourmet(Player player) {
        if (syncSuppressedForTesting) return;
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        if (!canReceive(serverPlayer)) return;
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer),
                new SyncGourmetPayload(GourmetProgress.getCount(serverPlayer)));
    }

    /**
     * A player without a live channel cannot receive packets. Mock players created by test
     * harnesses have a listener but no channel, so sending to them would throw inside Netty.
     */
    private static boolean canReceive(ServerPlayer player) {
        if (player.connection == null) return false;
        return player.connection.connection != null && player.connection.connection.channel() != null;
    }

    private static void applyConfigEdit(EditConfigPayload payload, ServerPlayer player) {
        if (player == null) return;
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

    private static void applyFoodRuleEdit(EditFoodRulePayload payload, ServerPlayer player) {
        if (player == null) return;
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
