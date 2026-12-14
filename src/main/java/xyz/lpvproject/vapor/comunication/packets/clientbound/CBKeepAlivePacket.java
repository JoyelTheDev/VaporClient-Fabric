package xyz.lpvproject.vapor.comunication.packets.clientbound;

import xyz.lpvproject.vapor.comunication.packets.ClientboundPacket;
import xyz.lpvproject.vapor.comunication.packets.PacketBuf;

public class CBKeepAlivePacket implements ClientboundPacket {
   long ping;

   public void read(PacketBuf buf) throws Exception {
      this.ping = buf.readLong();
   }

   public void handle() {
      this.getRemoteClient().setConnectionPing(Math.abs(this.ping));
   }
}
