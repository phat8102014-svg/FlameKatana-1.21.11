package com.firekatana;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Gói tin client gửi lên server khi nhấn G. */
public record ShieldPayload() implements CustomPacketPayload {
	public static final Type<ShieldPayload> TYPE = new Type<>(FireKatanaMod.id("shield"));
	public static final StreamCodec<RegistryFriendlyByteBuf, ShieldPayload> CODEC = StreamCodec.unit(new ShieldPayload());

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
