package xyz.lpvproject.vapor.system.forge.legacy;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket;
import xyz.lpvproject.vapor.features.helper.exploit.ForgeSpoofFilter;
import xyz.lpvproject.vapor.system.forge.DiscriminatorInterface;

public enum LegacyForgeState implements DiscriminatorInterface {
   SERVER_HELLO,
   CLIENT_HELLO,
   MOD_LIST,
   REGISTRY_DATA,
   HANDSHAKE_ACK(-1);

   final int discriminator;

   private LegacyForgeState() {
      this.discriminator = this.ordinal();
   }

   private LegacyForgeState(int discriminator) {
      this.discriminator = discriminator;
   }

   public boolean isHandshake(FriendlyByteBuf buffer) {
      return buffer.readByte() == this.discriminator;
   }

   public FriendlyByteBuf getWrappedHandshake(ByteBuf data) {
      FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
      buffer.writeByte(this.discriminator);
      buffer.writeBytes(data);
      return buffer;
   }

   public static void send(Connection conn, FriendlyByteBuf buffer) {
      conn.send(new ServerboundCustomPayloadPacket(ForgeSpoofFilter.HS_LEGACY, buffer));
   }

   public static FriendlyByteBuf getAck(AckState state) {
      return HANDSHAKE_ACK.getWrappedHandshake((new FriendlyByteBuf(Unpooled.buffer())).writeEnum(state));
   }

   // $FF: synthetic method
   private static LegacyForgeState[] $values() {
      return new LegacyForgeState[]{SERVER_HELLO, CLIENT_HELLO, MOD_LIST, REGISTRY_DATA, HANDSHAKE_ACK};
   }
}
