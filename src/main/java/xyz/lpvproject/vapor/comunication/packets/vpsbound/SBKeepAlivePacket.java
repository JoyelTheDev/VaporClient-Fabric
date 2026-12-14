package xyz.lpvproject.vapor.comunication.packets.vpsbound;

import java.io.DataOutputStream;
import xyz.lpvproject.vapor.comunication.packets.VpsboundPacket;

public class SBKeepAlivePacket implements VpsboundPacket {
   final long timestamp = System.currentTimeMillis();

   public void write(DataOutputStream outputStream) throws Exception {
      outputStream.writeLong(this.timestamp);
   }
}
