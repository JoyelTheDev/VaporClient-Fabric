package xyz.lpvproject.vapor.mixin;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.PacketEncoder;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.lpvproject.vapor.features.ICrasher;

@Mixin(PacketEncoder.class)
public class MixinPacketEncoder {

    @Inject(method = "encode", at = @At("HEAD"), cancellable = true)
    private void onEncode(ChannelHandlerContext ctx, Packet<?> packet, ByteBuf byteBuf, CallbackInfo ci) {
        if (packet instanceof ICrasher.SneakyBuffer sneaky) {
            new FriendlyByteBuf(byteBuf).writeBytes(sneaky.getBuf());
            ci.cancel();
        }
    }
}
