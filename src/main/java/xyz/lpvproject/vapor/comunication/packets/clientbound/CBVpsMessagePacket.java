package xyz.lpvproject.vapor.comunication.packets.clientbound;

import xyz.lpvproject.vapor.comunication.packets.ClientboundPacket;
import xyz.lpvproject.vapor.comunication.packets.PacketBuf;

public class CBVpsMessagePacket implements ClientboundPacket {
   String msg;

   public void read(PacketBuf buf) throws Exception {
      this.msg = buf.readUTF();
   }

   public void handle() {
   }
}
