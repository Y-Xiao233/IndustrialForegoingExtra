package net.yxiao233.industrialforegoingextra.util;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class CodecHelper {
    public static <T> StreamCodec<RegistryFriendlyByteBuf, T> fromCodec(Codec<T> codec){
        return net.minecraft.network.codec.ByteBufCodecs.fromCodecWithRegistries(codec);
    }
}
