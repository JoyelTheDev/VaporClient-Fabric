package xyz.lpvproject.vapor.comunication.packets.vpsbound;

import java.io.DataOutputStream;
import xyz.lpvproject.vapor.comunication.packets.VpsboundPacket;

public class SBLogCrasherPacket implements VpsboundPacket {
   final String crasherName;
   final String serverIp;

   public SBLogCrasherPacket(String crasherName, String serverIp) {
      this.crasherName = crasherName;
      this.serverIp = serverIp;
   }

   public void write(DataOutputStream outputStream) throws Exception {
      outputStream.writeUTF(this.crasherName);
      outputStream.writeUTF(this.serverIp);
   }
}
