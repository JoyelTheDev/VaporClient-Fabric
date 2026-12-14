package xyz.lpvproject.vapor.comunication.packets;

public interface VpsboundPacket extends Packet {
   default void read(PacketBuf buf) {
      throw new UnsupportedOperationException();
   }
}
