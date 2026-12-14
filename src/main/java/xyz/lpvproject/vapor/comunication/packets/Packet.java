package xyz.lpvproject.vapor.comunication.packets;

import java.io.DataOutputStream;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.comunication.NettyClient;

public interface Packet {
   void read(PacketBuf var1) throws Exception;

   void write(DataOutputStream var1) throws Exception;

   default NettyClient getRemoteClient() {
      return this.getClient().getNettyClient();
   }

   default Client getClient() {
      return Client.INSTANCE;
   }
}
