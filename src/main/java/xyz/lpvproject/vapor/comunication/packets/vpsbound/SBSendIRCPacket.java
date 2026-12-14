package xyz.lpvproject.vapor.comunication.packets.vpsbound;

import java.io.DataOutputStream;
import xyz.lpvproject.vapor.comunication.packets.VpsboundPacket;

public class SBSendIRCPacket implements VpsboundPacket {
   final String message;

   public SBSendIRCPacket(String message) {
      this.message = message;
   }

   public void write(DataOutputStream outputStream) throws Exception {
      outputStream.writeUTF(this.message);
   }
}
