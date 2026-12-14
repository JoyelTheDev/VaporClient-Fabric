package xyz.lpvproject.vapor.system.event.impl;

import io.netty.buffer.ByteBuf;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class PacketPreDecodingEvent extends VaporEvent {
   final ByteBuf buffer;
   final Class<?> clazz;

   public PacketPreDecodingEvent(ByteBuf buffer, Class<?> packet) {
      super(EventType.PACKET_PRE_IN);
      this.buffer = buffer;
      this.clazz = packet;
   }

   public boolean isAsync() {
      return false;
   }

   public ByteBuf getBuffer() {
      return this.buffer;
   }

   public Class<?> getPacketClass() {
      return this.clazz;
   }
}
