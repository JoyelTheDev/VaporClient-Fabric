package xyz.lpvproject.vapor.system.event.impl;

import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class PacketIncomingEvent extends VaporEvent {
   final Packet<?> packet;
   final Connection connection;

   public PacketIncomingEvent(Packet<?> packet, Connection connection) {
      super(EventType.PACKET_IN);
      this.packet = packet;
      this.connection = connection;
   }

   public boolean isAsync() {
      return false;
   }

   public Packet<?> getPacket() {
      return this.packet;
   }

   public Connection getConnection() {
      return this.connection;
   }
}
