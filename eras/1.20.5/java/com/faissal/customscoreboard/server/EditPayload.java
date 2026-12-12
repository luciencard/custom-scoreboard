package com.faissal.customscoreboard.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Player -> server: the edited server scoreboard (JSON). The server checks the permission. */
public record EditPayload(String json) implements CustomPacketPayload {
    public static final Type<EditPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("customscoreboard", "edit"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EditPayload> CODEC =
            ByteBufCodecs.stringUtf8(262144).<EditPayload>map(EditPayload::new, EditPayload::json).cast();

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
