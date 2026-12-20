package com.nefya.eternalrecipe.network;

import com.nefya.eternalrecipe.NefyaEternalRecipe;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SyncProgressPayload(String values) implements CustomPacketPayload {
    public static final Type<SyncProgressPayload> TYPE = new Type<>(NefyaEternalRecipe.id("sync_progress"));
    public static final StreamCodec<ByteBuf, SyncProgressPayload> STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.map(SyncProgressPayload::new, SyncProgressPayload::values);

    @Override
    public Type<SyncProgressPayload> type() {
        return TYPE;
    }
}
