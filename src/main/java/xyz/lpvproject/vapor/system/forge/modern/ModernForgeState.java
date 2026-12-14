package xyz.lpvproject.vapor.system.forge.modern;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.login.ServerboundCustomQueryPacket;
import xyz.lpvproject.vapor.features.helper.exploit.ForgeSpoofFilter;
import xyz.lpvproject.vapor.system.forge.DiscriminatorInterface;

public enum ModernForgeState implements DiscriminatorInterface {
   SERVER_DATA_LIST,
   CLIENT_DATA_LIST,
   SERVER_REGISTRY,
   CONFIGURATION_DATA,
   ACK(99);

   final int discriminator;

   private ModernForgeState() {
      this.discriminator = this.ordinal() + 1;
   }

   private ModernForgeState(int discriminator) {
      this.discriminator = discriminator;
   }

   public boolean isHandshake(FriendlyByteBuf buffer) {
      return buffer.readVarInt() == this.discriminator;
   }

   public FriendlyByteBuf getWrappedHandshake(ByteBuf data) {
      ByteBuf wrappedData = (new FriendlyByteBuf(Unpooled.buffer())).writeVarInt(this.discriminator).writeBytes(data);
      FriendlyByteBuf buffer = (new FriendlyByteBuf(Unpooled.buffer())).writeResourceLocation(ForgeSpoofFilter.HS_MODERN).writeVarInt(wrappedData.readableBytes());
      buffer.writeBytes(wrappedData);
      return buffer;
   }

   public static void send(Connection conn, int sequence, FriendlyByteBuf buffer) {
      conn.send(new ServerboundCustomQueryPacket(sequence, buffer));
   }

   // $FF: synthetic method
   private static ModernForgeState[] $values() {
      return new ModernForgeState[]{SERVER_DATA_LIST, CLIENT_DATA_LIST, SERVER_REGISTRY, CONFIGURATION_DATA, ACK};
   }
}
