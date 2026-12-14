package xyz.lpvproject.vapor.comunication.packets.vpsbound;

import java.io.DataOutputStream;
import xyz.lpvproject.vapor.comunication.packets.VpsboundPacket;

public class SBUnlockCrasherPacket implements VpsboundPacket {
   public static boolean awaitingResponse = false;
   final String crasherName;
   final String serverIp;

   public SBUnlockCrasherPacket(String crasherName, String serverIp) {
      this.crasherName = crasherName;
      this.serverIp = serverIp;
   }

   public void write(DataOutputStream outputStream) throws Exception {
      outputStream.writeUTF(this.crasherName);
      outputStream.writeUTF(this.serverIp);
      awaitingResponse = true;
   }
}
