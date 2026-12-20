package com.nefia.eternalspice.network;

import com.nefia.eternalspice.EternalSpiceOfNefia;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SyncRulesPayload(String json) implements CustomPacketPayload {
    public static final Type<SyncRulesPayload> TYPE = new Type<>(EternalSpiceOfNefia.id("sync_rules"));
    public static final StreamCodec<ByteBuf, SyncRulesPayload> STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.map(SyncRulesPayload::new, SyncRulesPayload::json);

    @Override
    public Type<SyncRulesPayload> type() {
        return TYPE;
    }
}
