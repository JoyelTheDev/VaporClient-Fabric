package xyz.lpvproject.vapor.comunication.packets.clientbound;

import xyz.lpvproject.vapor.comunication.packets.ClientboundPacket;
import xyz.lpvproject.vapor.comunication.packets.PacketBuf;
import xyz.lpvproject.vapor.comunication.user.VaporUser;

public class CBIrcMessagePacket implements ClientboundPacket {
   VaporUser user;
   String message;

   public void read(PacketBuf buf) throws Exception {
      this.user = buf.readUser();
      this.message = buf.readUTF();
   }

   public void handle() {
   }
}
