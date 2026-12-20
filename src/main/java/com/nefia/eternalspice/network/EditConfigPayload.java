package com.nefia.eternalspice.network;

import com.nefia.eternalspice.EternalSpiceOfNefia;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Host-only guide settings edit: client sends the complete desired values, server validates and persists. */
public record EditConfigPayload(String values) implements CustomPacketPayload {
    public static final Type<EditConfigPayload> TYPE = new Type<>(EternalSpiceOfNefia.id("edit_config"));
    public static final StreamCodec<ByteBuf, EditConfigPayload> STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.map(EditConfigPayload::new, EditConfigPayload::values);

    public static EditConfigPayload of(int foodLevelCap, boolean elinDescription,
                                       boolean showIntuitiveDescription, boolean gourmetSystem) {
        return new EditConfigPayload(foodLevelCap + "," + (elinDescription ? 1 : 0) + ","
                + (showIntuitiveDescription ? 1 : 0) + "," + (gourmetSystem ? 1 : 0));
    }

    private String[] parts() {
        return values == null ? new String[0] : values.split(",", -1);
    }

    public int foodLevelCap() {
        String[] p = parts();
        try {
            return p.length > 0 ? Integer.parseInt(p[0]) : 15;
        } catch (NumberFormatException ignored) {
            return 15;
        }
    }

    public boolean elinDescription() {
        return flag(1, true);
    }

    public boolean showIntuitiveDescription() {
        return flag(2, false);
    }

    public boolean gourmetSystem() {
        return flag(3, true);
    }

    private boolean flag(int index, boolean fallback) {
        String[] p = parts();
        if (p.length <= index) return fallback;
        return p[index].equals("1") || Boolean.parseBoolean(p[index]);
    }

    @Override
    public Type<EditConfigPayload> type() {
        return TYPE;
    }
}
