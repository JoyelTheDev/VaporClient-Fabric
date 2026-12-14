package xyz.lpvproject.vapor.system.event.impl;

import com.viaversion.viaversion.api.connection.UserConnection;
import io.netty.buffer.ByteBuf;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class PacketPreTransformationIncomingEvent extends VaporEvent {
   final UserConnection userConnection;
   final ByteBuf buffer;

   public PacketPreTransformationIncomingEvent(UserConnection userConnection, ByteBuf buffer) {
      super(EventType.PACKET_IN_TRANSFORM_EVENT_PRE);
      this.userConnection = userConnection;
      this.buffer = buffer;
   }

   public boolean isAsync() {
      return false;
   }

   public UserConnection getUserConnection() {
      return this.userConnection;
   }

   public ByteBuf getBuffer() {
      return this.buffer;
   }
}
