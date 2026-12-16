package com.github.xyroc.esv;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;

public enum ESVMode {
    PLACE_STRUCTURE_VOID(Component.translatableWithFallback("gui.esv.mode.place", "Mode: Place")),
    REMOVE_STRUCTURE_VOID(Component.translatableWithFallback("gui.esv.mode.remove", "Mode: Remove")),;

    private final Component displayName;
    ESVMode(Component displayName) {
        this.displayName = displayName;
    }

    public Component displayName() {
        return displayName;
    }

    private static ESVMode fromOrdinal(int ordinal) {
        if (ordinal < 0 || ordinal >= values().length) {
            Constants.LOG.warn("Invalid ESV mode: {}", ordinal);
            return PLACE_STRUCTURE_VOID;
        }
        return values()[ordinal];
    }

    public static final StreamCodec<ByteBuf, ESVMode> STREAM_CODEC = StreamCodec.of(
            (buf, mode) -> buf.writeInt(mode.ordinal()),
            (buf) -> fromOrdinal(buf.readInt())
    );

}
