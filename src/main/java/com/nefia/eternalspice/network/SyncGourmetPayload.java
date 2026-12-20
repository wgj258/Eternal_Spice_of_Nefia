package com.nefia.eternalspice.network;

import com.nefia.eternalspice.EternalSpiceOfNefia;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SyncGourmetPayload(int count) implements CustomPacketPayload {
    public static final Type<SyncGourmetPayload> TYPE = new Type<>(EternalSpiceOfNefia.id("sync_gourmet"));
    public static final StreamCodec<ByteBuf, SyncGourmetPayload> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(SyncGourmetPayload::new, SyncGourmetPayload::count);

    @Override
    public Type<SyncGourmetPayload> type() {
        return TYPE;
    }
}
