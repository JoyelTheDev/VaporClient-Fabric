package xyz.lpvproject.vapor.comunication.packets;

import java.io.DataOutputStream;

public interface ClientboundPacket extends Packet {
   default void write(DataOutputStream outputStream) {
      throw new UnsupportedOperationException();
   }

   void handle();
}
