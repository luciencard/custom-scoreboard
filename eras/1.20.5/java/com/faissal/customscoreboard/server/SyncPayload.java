package com.faissal.customscoreboard.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server -> player: the server scoreboard and what this player may do with it (JSON). */
public record SyncPayload(String json) implements CustomPacketPayload {
    public static final Type<SyncPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("customscoreboard", "sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncPayload> CODEC =
            ByteBufCodecs.stringUtf8(262144).<SyncPayload>map(SyncPayload::new, SyncPayload::json).cast();

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
