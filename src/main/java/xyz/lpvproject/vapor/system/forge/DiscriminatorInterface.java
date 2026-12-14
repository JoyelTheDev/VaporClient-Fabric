package xyz.lpvproject.vapor.system.forge;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;

public interface DiscriminatorInterface {
   boolean isHandshake(FriendlyByteBuf var1);

   FriendlyByteBuf getWrappedHandshake(ByteBuf var1);
}
