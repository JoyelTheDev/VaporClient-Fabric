package xyz.lpvproject.vapor.system.event.impl;

import net.minecraft.network.protocol.Packet;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class PacketOutgoingEvent extends VaporEvent {
   Packet<?> packet;

   public PacketOutgoingEvent(Packet<?> packet) {
      super(EventType.PACKET_OUT);
      this.packet = packet;
   }

   public boolean isAsync() {
      return false;
   }

   public Packet<?> getPacket() {
      return this.packet;
   }

   public void setPacket(Packet<?> packet) {
      this.packet = packet;
   }
}
